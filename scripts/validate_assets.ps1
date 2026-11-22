# Validador PowerShell de Assets y Data para Minecraft 26.3
$ErrorActionPreference = "Stop"
$root = Resolve-Path "rpg-perfection\src\main\resources"
$jsonFiles = Get-ChildItem -Path $root -Recurse -Filter "*.json"
$errors = [System.Collections.Generic.List[string]]::new()

Write-Output "Iniciando validación de $($jsonFiles.Count) archivos JSON..."
foreach ($file in $jsonFiles) {
    try {
        $content = Get-Content $file.FullName -Raw | ConvertFrom-Json
        if ($file.FullName -like "*loot_table*") {
            if ($content.pools) {
                foreach ($pool in $content.pools) {
                    if ($pool.rolls -is [System.Management.Automation.PSCustomObject]) {
                        if (-not $pool.rolls.type) {
                            $errors.Add("[LootTable Safe Mode] $($file.FullName) 'rolls' carece de 'type'")
                        }
                    }
                    if ($pool.entries) {
                        foreach ($entry in $pool.entries) {
                            if ($entry.functions) {
                                foreach ($func in $entry.functions) {
                                    if ($func.count -is [System.Management.Automation.PSCustomObject]) {
                                        if (-not $func.count.type) {
                                            $errors.Add("[LootTable Safe Mode] $($file.FullName) func count carece de 'type'")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } catch {
        $errors.Add("Error de sintaxis JSON en $($file.FullName): $_")
    }
}

if ($errors.Count -gt 0) {
    Write-Error "FAILED: $($errors.Count) errores encontrados:"
    foreach ($err in $errors) {
        Write-Host " - $err" -ForegroundColor Red
    }
    exit 1
} else {
    Write-Output "SUCCESS: Todos los $($jsonFiles.Count) archivos JSON y Loot Tables son válidos para Minecraft 26.3."
    exit 0
}
