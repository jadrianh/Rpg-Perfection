[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$script:Repository = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$script:GitHubRepository = 'jadrianh/Rpg-Perfection'
$script:GitHubApi = 'https://api.github.com/repos/jadrianh/Rpg-Perfection'
$script:GitHubHeaders = $null
$script:GitHubToken = $null
$script:TemporaryDirectory = Join-Path ([System.IO.Path]::GetTempPath()) ('rpg-perfection-deploy-' + [guid]::NewGuid().ToString('N'))
$script:RemoteIncomingDirectory = $null
$script:RemoteTarget = $null
$script:SshKeyPath = $null
$script:LocationPushed = $false

function Invoke-Git {
    param([string[]]$Arguments)

    $output = & git -C $script:Repository @Arguments 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw "git $($Arguments -join ' ') failed: $($output -join "`n")"
    }

    return ($output -join "`n").Trim()
}

function Invoke-Checked {
    param(
        [Parameter(Mandatory = $true)][string]$FilePath,
        [Parameter(Mandatory = $true)][string[]]$Arguments,
        [Parameter(Mandatory = $true)][string]$Description
    )

    & $FilePath @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$Description failed with exit code $LASTEXITCODE."
    }
}

function Invoke-GitHubApi {
    param(
        [Parameter(Mandatory = $true)][string]$Method,
        [Parameter(Mandatory = $true)][AllowEmptyString()][string]$Path,
        [object]$Body
    )

    $parameters = @{
        Uri     = if ($Path) { "$script:GitHubApi/$Path" } else { $script:GitHubApi }
        Method  = $Method
        Headers = $script:GitHubHeaders
    }
    if ($null -ne $Body) {
        $parameters.ContentType = 'application/json; charset=utf-8'
        $parameters.Body = ConvertTo-Json -InputObject $Body -Depth 100
    }

    return Invoke-RestMethod @parameters
}

function Get-RepositoryVersion {
    $properties = Get-Content -LiteralPath (Join-Path $script:Repository 'gradle.properties') -Raw
    $match = [regex]::Match($properties, '(?m)^mod_version=(.+?)\s*$')
    if (-not $match.Success) {
        throw 'gradle.properties does not define mod_version.'
    }

    $version = $match.Groups[1].Value.Trim()
    if ($version -notmatch '^\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?$') {
        throw "mod_version '$version' is not a valid release version."
    }

    return $version
}

function New-ReleaseNotes {
    param([object]$Metadata)

    if (-not ($Metadata.changelog -is [string]) -or [string]::IsNullOrWhiteSpace($Metadata.changelog)) {
        throw 'version.json must include a non-empty changelog.'
    }
    if (-not ($Metadata.release_notes -is [pscustomobject])) {
        throw 'version.json must include release_notes as an object.'
    }
    if (-not ($Metadata.release_notes.summary -is [string]) -or [string]::IsNullOrWhiteSpace($Metadata.release_notes.summary)) {
        throw 'release_notes.summary must contain a non-empty summary.'
    }

    $sections = @(
        @{ Title = ('A' + [char]0x00F1 + 'adido'); Key = 'added' },
        @{ Title = 'Cambiado'; Key = 'changed' },
        @{ Title = 'Corregido'; Key = 'fixed' },
        @{ Title = 'Eliminado'; Key = 'removed' },
        @{ Title = ('Compatibilidad y migraci' + [char]0x00F3 + 'n'); Key = 'compatibility' }
    )

    $lines = [System.Collections.Generic.List[string]]::new()
    $lines.Add('## Resumen')
    $lines.Add($Metadata.release_notes.summary.Trim())

    foreach ($section in $sections) {
        $entries = $Metadata.release_notes.($section.Key)
        if ($null -eq $entries -or $entries -isnot [array]) {
            throw "release_notes.$($section.Key) must be a list of non-empty strings."
        }
        foreach ($entry in $entries) {
            if ($entry -isnot [string] -or [string]::IsNullOrWhiteSpace($entry)) {
                throw "release_notes.$($section.Key) must be a list of non-empty strings."
            }
        }

        $lines.Add('')
        $lines.Add("## $($section.Title)")
        if ($entries.Count -eq 0) {
            $lines.Add('- Sin cambios documentados.')
        }
        else {
            foreach ($entry in $entries) {
                $lines.Add("- $($entry.Trim())")
            }
        }
    }

    return ($lines -join "`n") + "`n"
}

function Read-RequiredInput {
    param([Parameter(Mandatory = $true)][string]$Prompt)

    $value = (Read-Host $Prompt).Trim()
    if ([string]::IsNullOrWhiteSpace($value)) {
        throw "$Prompt cannot be empty."
    }

    return $value
}

function Invoke-Remote {
    param([Parameter(Mandatory = $true)][string]$Command)

    Invoke-Checked -FilePath 'ssh' -Arguments @(
        '-i', $script:SshKeyPath,
        '-o', 'BatchMode=yes',
        '-o', 'IdentitiesOnly=yes',
        '-o', 'StrictHostKeyChecking=yes',
        '-o', 'ConnectTimeout=15',
        $script:RemoteTarget,
        $Command
    ) -Description 'SSH command'
}

function Test-RemoteTag {
    param(
        [Parameter(Mandatory = $true)][string]$Tag,
        [Parameter(Mandatory = $true)][string]$Commit
    )

    $remoteTag = Invoke-Git -Arguments @('ls-remote', '--tags', 'origin', "refs/tags/$Tag")
    if ([string]::IsNullOrWhiteSpace($remoteTag)) {
        return
    }

    Invoke-Git -Arguments @('fetch', '--no-tags', 'origin', "refs/tags/$Tag") | Out-Null
    $taggedCommit = Invoke-Git -Arguments @('rev-parse', 'FETCH_HEAD^{commit}')
    if ($taggedCommit -ne $Commit) {
        throw "$Tag already exists for a different commit. Increment mod_version before deploying."
    }

    Write-Host "Retry of the same commit and version is allowed."
}

function Publish-GitHubRelease {
    param(
        [Parameter(Mandatory = $true)][string]$Tag,
        [Parameter(Mandatory = $true)][string]$Commit,
        [Parameter(Mandatory = $true)][string]$NotesPath,
        [Parameter(Mandatory = $true)][string]$JarPath
    )

    $release = $null
    try {
        $release = Invoke-GitHubApi -Method Get -Path "releases/tags/$Tag"
    }
    catch {
        $statusCode = 0
        if ($_.Exception.Response) {
            $statusCode = [int]$_.Exception.Response.StatusCode
        }
        if ($statusCode -ne 404) {
            throw
        }
    }

    $notes = Get-Content -LiteralPath $NotesPath -Raw -Encoding UTF8
    if ($null -eq $release) {
        $release = Invoke-GitHubApi -Method Post -Path 'releases' -Body @{
            tag_name         = $Tag
            target_commitish = $Commit
            name             = "RPG Perfection $Tag"
            body             = $notes
            draft            = $false
            prerelease       = $false
            make_latest      = 'true'
        }
    }
    else {
        $release = Invoke-GitHubApi -Method Patch -Path "releases/$($release.id)" -Body @{
            name        = "RPG Perfection $Tag"
            body        = $notes
            draft       = $false
            prerelease  = $false
            make_latest = 'true'
        }
    }

    $jarName = [System.IO.Path]::GetFileName($JarPath)
    foreach ($asset in $release.assets) {
        if ($asset.name -eq $jarName) {
            Invoke-GitHubApi -Method Delete -Path "releases/assets/$($asset.id)" | Out-Null
        }
    }

    $uploadUrl = $release.upload_url -replace '\{\?name,label\}$', ''
    $uploadUrl += '?name=' + [uri]::EscapeDataString($jarName)
    Invoke-RestMethod -Uri $uploadUrl -Method Post -Headers @{
        Authorization = "Bearer $script:GitHubToken"
        Accept        = 'application/vnd.github+json'
    } -ContentType 'application/java-archive' -InFile $JarPath | Out-Null

    Write-Host "Published GitHub release $Tag."
}

function Sync-VersionMetadata {
    param([Parameter(Mandatory = $true)][string]$Version)

    $propertiesFile = Invoke-GitHubApi -Method Get -Path 'contents/gradle.properties?ref=main'
    $propertiesText = [System.Text.Encoding]::UTF8.GetString(
        [Convert]::FromBase64String(($propertiesFile.content -replace '\s', ''))
    )
    $remoteVersionMatch = [regex]::Match($propertiesText, '(?m)^mod_version=(.+?)\s*$')
    if (-not $remoteVersionMatch.Success) {
        throw 'Remote main gradle.properties does not define mod_version.'
    }

    $remoteVersion = $remoteVersionMatch.Groups[1].Value.Trim()
    if ($remoteVersion -ne $Version) {
        Write-Host "main advanced to version $remoteVersion; leaving version.json unchanged."
        return
    }

    $versionFile = Invoke-GitHubApi -Method Get -Path 'contents/version.json?ref=main'
    $metadataText = [System.Text.Encoding]::UTF8.GetString(
        [Convert]::FromBase64String(($versionFile.content -replace '\s', ''))
    )
    $metadata = $metadataText | ConvertFrom-Json
    $metadata.latest = $Version
    $metadata.download_url = "https://github.com/$script:GitHubRepository/releases/tag/v$Version"
    $updatedJson = (ConvertTo-Json -InputObject $metadata -Depth 100) + "`n"
    $encodedContent = [Convert]::ToBase64String([System.Text.Encoding]::UTF8.GetBytes($updatedJson))

    if ($updatedJson.Trim() -eq $metadataText.Trim()) {
        Write-Host 'version.json is already synchronized.'
        return
    }

    $commitMessage = "Update version.json to $Version [skip ci]"
    $body = @{
        message = $commitMessage
        content = $encodedContent
        sha     = $versionFile.sha
        branch  = 'main'
        author  = @{
            name  = 'github-actions[bot]'
            email = '41898282+github-actions[bot]@users.noreply.github.com'
        }
        committer = @{
            name  = 'github-actions[bot]'
            email = '41898282+github-actions[bot]@users.noreply.github.com'
        }
    }

    Invoke-GitHubApi -Method Put -Path 'contents/version.json' -Body $body | Out-Null
    Write-Host 'Synchronized version.json on main (with [skip ci] to prevent a duplicate deploy run).'
}

try {
    if (-not (Test-Path -LiteralPath (Join-Path $script:Repository 'gradlew.bat'))) {
        throw 'Run this script from the repository scripts directory.'
    }
    Push-Location $script:Repository
    $script:LocationPushed = $true
    foreach ($tool in @('git', 'python', 'ssh', 'scp')) {
        if (-not (Get-Command $tool -ErrorAction SilentlyContinue)) {
            throw "Required command '$tool' was not found in PATH."
        }
    }

    $branch = Invoke-Git -Arguments @('branch', '--show-current')
    if ($branch -ne 'main') {
        throw "The deploy workflow only publishes main; current branch is '$branch'. Merge and push the release commit to main first."
    }
    if (-not [string]::IsNullOrWhiteSpace((Invoke-Git -Arguments @('status', '--porcelain', '--untracked-files=normal')))) {
        throw 'The working tree must be clean before deployment.'
    }

    Write-Host 'Fetching origin/main...'
    Invoke-Git -Arguments @('fetch', 'origin', 'main') | Out-Null
    $headCommit = Invoke-Git -Arguments @('rev-parse', 'HEAD')
    $remoteMain = Invoke-Git -Arguments @('rev-parse', 'origin/main')
    if ($headCommit -ne $remoteMain) {
        throw 'HEAD must exactly match origin/main. Push/merge the release commit to main before deployment.'
    }
    $originUrl = Invoke-Git -Arguments @('remote', 'get-url', 'origin')
    if ($originUrl -notmatch 'github\.com[:/]jadrianh/Rpg-Perfection(?:\.git)?$') {
        throw "origin does not point to $script:GitHubRepository."
    }

    $version = Get-RepositoryVersion
    $tag = "v$version"
    $metadata = Get-Content -LiteralPath (Join-Path $script:Repository 'version.json') -Raw -Encoding UTF8 | ConvertFrom-Json
    $releaseNotes = New-ReleaseNotes -Metadata $metadata

    Write-Host "Deployment target: $tag at $($headCommit.Substring(0, 12)) on main."
    $hostName = Read-RequiredInput -Prompt 'VPS hostname or IP (SSH port 22)'
    if ($hostName -match '^[0-9.]+$') {
        $parsedAddress = $null
        if (-not [Net.IPAddress]::TryParse($hostName, [ref]$parsedAddress) -or
            $parsedAddress.AddressFamily -ne [Net.Sockets.AddressFamily]::InterNetwork) {
            throw 'VPS host must be a valid hostname or IPv4 address, without a port.'
        }
    }
    elseif ($hostName -notmatch '^(?=.{1,253}$)(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)(?:\.(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?))*$') {
        throw 'VPS host must be a hostname or IP only, without a port.'
    }
    $vpsUser = Read-RequiredInput -Prompt 'VPS SSH username'
    if ($vpsUser -notmatch '^[a-z_][a-z0-9_-]*\$?$') {
        throw 'VPS SSH username contains unsupported characters.'
    }
    $keyInput = Read-RequiredInput -Prompt 'Path to the unencrypted SSH private key file'
    $script:SshKeyPath = (Resolve-Path -LiteralPath $keyInput).Path
    $tokenSecure = Read-Host 'GitHub token with repository contents/releases write access' -AsSecureString
    $tokenPointer = [IntPtr]::Zero
    try {
        $tokenPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($tokenSecure)
        $script:GitHubToken = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($tokenPointer)
    }
    finally {
        if ($tokenPointer -ne [IntPtr]::Zero) {
            [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($tokenPointer)
        }
        if ($tokenSecure) {
            $tokenSecure.Dispose()
        }
    }
    if ([string]::IsNullOrWhiteSpace($script:GitHubToken)) {
        throw 'GitHub token cannot be empty.'
    }

    $script:RemoteTarget = "$vpsUser@$hostName"
    $script:GitHubHeaders = @{
        Authorization          = "Bearer $script:GitHubToken"
        Accept                 = 'application/vnd.github+json'
        'X-GitHub-Api-Version' = '2022-11-28'
    }

    Write-Host 'Checking GitHub write access and release state...'
    $repository = Invoke-GitHubApi -Method Get -Path ''
    if (-not $repository.permissions.push) {
        throw 'The GitHub token does not have push/write permission for this repository.'
    }
    Test-RemoteTag -Tag $tag -Commit $headCommit

    Write-Host 'Checking SSH authentication and deployment permissions...'
    Invoke-Remote -Command 'sudo -n true && sudo -n test -d /opt/minecraft/server && test -w /tmp'

    $confirmation = Read-Host "Deploy $tag to the VPS and restart minecraft.service? Type DEPLOY to continue"
    if ($confirmation -cne 'DEPLOY') {
        throw 'Deployment cancelled.'
    }

    Write-Host 'Validating assets...'
    Invoke-Checked -FilePath 'python' -Arguments @((Join-Path $script:Repository 'scripts\validate_assets.py')) -Description 'Asset validation'

    Write-Host 'Building release...'
    Invoke-Checked -FilePath (Join-Path $script:Repository 'gradlew.bat') -Arguments @('build') -Description 'Gradle build'

    $jarDirectory = Join-Path $script:Repository 'build\libs'
    $jars = @(Get-ChildItem -LiteralPath $jarDirectory -Filter 'rpg-perfection-*.jar' -File |
        Where-Object { $_.Name -notmatch '(-sources|-dev)\.jar$' })
    $expectedJarName = "rpg-perfection-$version.jar"
    if ($jars.Count -ne 1 -or $jars[0].Name -ne $expectedJarName) {
        $found = if ($jars.Count -eq 0) { 'none' } else { ($jars.Name -join ', ') }
        throw "Expected $expectedJarName; found: $found."
    }

    New-Item -ItemType Directory -Path $script:TemporaryDirectory | Out-Null
    $artifactPath = Join-Path $script:TemporaryDirectory $expectedJarName
    $notesPath = Join-Path $script:TemporaryDirectory 'release-notes.md'
    Copy-Item -LiteralPath $jars[0].FullName -Destination $artifactPath
    [System.IO.File]::WriteAllText($notesPath, $releaseNotes, (New-Object System.Text.UTF8Encoding($false)))

    $runId = [guid]::NewGuid().ToString('N')
    $script:RemoteIncomingDirectory = "/tmp/rpg-perfection-manual-$runId"
    $remoteScriptPath = Join-Path $script:TemporaryDirectory 'deploy-remote.sh'
    $remoteScript = @'
set -eu
INCOMING_DIR="$1"
JAR_FILENAME="$2"
MODS_DIR="/opt/minecraft/server/mods"
BACKUP_DIR="/opt/minecraft/server/.deploy-backups/rpg-perfection"
incoming="${INCOMING_DIR}/${JAR_FILENAME}"
staged="${MODS_DIR}/${JAR_FILENAME}.staged"
deploy_complete=0

sudo test -s "$incoming"
sudo install -d -o minecraft -g minecraft -m 0755 "$MODS_DIR"
sudo install -d -o root -g root -m 0700 "$BACKUP_DIR"
sudo find "$BACKUP_DIR" -maxdepth 1 -type f -name 'rpg-perfection-*.jar' -delete

for old_jar in "$MODS_DIR"/rpg-perfection-*.jar; do
  if [ -f "$old_jar" ]; then
    sudo cp -p "$old_jar" "$BACKUP_DIR/"
  fi
done

sudo install -o minecraft -g minecraft -m 0644 "$incoming" "$staged"

rollback() {
  if [ "$deploy_complete" -eq 0 ]; then
    echo "El deploy fallo; restaurando el JAR anterior." >&2
    sudo rm -f "$staged"
    sudo find "$MODS_DIR" -maxdepth 1 -type f -name 'rpg-perfection-*.jar' -delete || true
    if ! sudo find "$BACKUP_DIR" -maxdepth 1 -type f -name 'rpg-perfection-*.jar' -exec mv {} "$MODS_DIR"/ \;; then
      echo "No se pudo restaurar el backup del mod." >&2
    fi
    sudo chown minecraft:minecraft "$MODS_DIR"/rpg-perfection-*.jar 2>/dev/null || true
    if ! sudo systemctl start minecraft.service; then
      echo "No se pudo iniciar minecraft.service durante el rollback." >&2
    fi
    sudo rm -rf "$INCOMING_DIR"
  fi
}

trap rollback EXIT
sudo systemctl stop minecraft.service
sudo find "$MODS_DIR" -maxdepth 1 -type f -name 'rpg-perfection-*.jar' -delete
sudo mv "$staged" "$MODS_DIR/$JAR_FILENAME"
sudo chown minecraft:minecraft "$MODS_DIR/$JAR_FILENAME"
sudo systemctl start minecraft.service

attempt=0
until sudo systemctl is-active --quiet minecraft.service; do
  attempt=$((attempt + 1))
  if [ "$attempt" -ge 12 ]; then
    echo "minecraft.service no quedo activo despues de 60 segundos." >&2
    exit 1
  fi
  sleep 5
done

sudo rm -rf "$INCOMING_DIR"
deploy_complete=1
trap - EXIT
'@
    $remoteScript = $remoteScript -replace "`r`n", "`n"
    [System.IO.File]::WriteAllText($remoteScriptPath, $remoteScript, (New-Object System.Text.UTF8Encoding($false)))

    Write-Host 'Preparing remote staging directory...'
    Invoke-Remote -Command "umask 077 && mkdir -m 700 -- '$script:RemoteIncomingDirectory'"
    $script:RemoteTarget = "$vpsUser@$hostName"
    Invoke-Checked -FilePath 'scp' -Arguments @(
        '-i', $script:SshKeyPath,
        '-o', 'BatchMode=yes',
        '-o', 'IdentitiesOnly=yes',
        '-o', 'StrictHostKeyChecking=yes',
        $artifactPath,
        $remoteScriptPath,
        "${script:RemoteTarget}:$script:RemoteIncomingDirectory/"
    ) -Description 'SCP upload'

    Write-Host 'Installing mod and checking minecraft.service (rollback enabled)...'
    Invoke-Remote -Command "bash '$script:RemoteIncomingDirectory/deploy-remote.sh' '$script:RemoteIncomingDirectory' '$expectedJarName'"
    $script:RemoteIncomingDirectory = $null
    Write-Host 'VPS deployment succeeded.'

    Write-Host 'Publishing GitHub release...'
    Publish-GitHubRelease -Tag $tag -Commit $headCommit -NotesPath $notesPath -JarPath $artifactPath

    Write-Host 'Synchronizing version.json on main...'
    Sync-VersionMetadata -Version $version
    Write-Host "Deployment $tag completed successfully."
}
finally {
    if ($script:RemoteIncomingDirectory -and $script:RemoteTarget -and $script:SshKeyPath) {
        try {
            Invoke-Remote -Command "sudo rm -rf '$script:RemoteIncomingDirectory'"
        }
        catch {
            Write-Warning 'Could not clean the temporary remote staging directory.'
        }
    }
    if (Test-Path -LiteralPath $script:TemporaryDirectory) {
        Remove-Item -LiteralPath $script:TemporaryDirectory -Recurse -Force
    }
    $script:GitHubToken = $null
    $script:GitHubHeaders = $null
    if ($script:LocationPushed) {
        Pop-Location
    }
}
