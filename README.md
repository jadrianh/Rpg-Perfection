# rpg perfection

## Manual deployment (Windows)

To run the same validation, build, VPS installation with rollback, GitHub release, and version metadata sync as `.github/workflows/deploy.yml`, use PowerShell from the repository:

```powershell
.\scripts\deploy.ps1
```

The script requires Git, Python, Java 25, Gradle's wrapper, and OpenSSH (`ssh` and `scp`). It prompts for the VPS hostname/IP, SSH username, path to a private-key file, and a GitHub token with repository contents/releases write access. If the private key is encrypted, load it into `ssh-agent` before running the script. The VPS SSH user must have passwordless `sudo` for the deployment commands. SSH uses port 22 and strict host-key checking, so the VPS host key must already be trusted in your `known_hosts`.

The release commit must already be pushed to `main`, and the local `main` checkout must be clean and match `origin/main`. The script asks for explicit confirmation before restarting `minecraft.service`. Its version metadata commit includes `[skip ci]` to prevent the manual deploy from starting a duplicate GitHub Actions run.

## License

This template is available under the CC0 license.
