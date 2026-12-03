# Day 16 (Task 1) - Safe Local Git Fundamentals Demonstration
# Runs entirely inside an isolated temporary directory without modifying
# your global Git config, real repository, remote origin, or SSH keys.

$ErrorActionPreference = "Stop"
$sandboxRoot = Join-Path ([System.IO.Path]::GetTempPath()) ("git-day16-task1-" + [System.Guid]::NewGuid().ToString("N").Substring(0, 8))

try {
    Write-Host "=== Day 16 / Task 1: Git Fundamentals (Isolated Sandbox) ==="
    New-Item -ItemType Directory -Path $sandboxRoot | Out-Null

    $remoteBare = Join-Path $sandboxRoot "remote-origin.git"
    $devARepo   = Join-Path $sandboxRoot "dev-a-repo"
    $devBRepo   = Join-Path $sandboxRoot "dev-b-repo"

    # 1. Create a local bare repository to simulate a remote origin safely
    git init --bare -b main $remoteBare | Out-Null
    Write-Host "[1] Initialized local bare remote: $remoteBare"

    # 2. Initialize a new working repository (git init + local config)
    New-Item -ItemType Directory -Path $devARepo | Out-Null
    Push-Location $devARepo
    git init -b main | Out-Null
    git config --local user.name "Training Student"
    git config --local user.email "student@example.local"

    # 3. Create .gitignore and verify ignored build files stay untracked
    @(
        "*.class",
        "out/",
        "*.log"
    ) | Set-Content -Path ".gitignore" -Encoding UTF8

    "public class HelloGit {}" | Set-Content -Path "HelloGit.java" -Encoding UTF8
    "fake-bytecode" | Set-Content -Path "HelloGit.class" -Encoding UTF8

    Write-Host "`n[2] git status (notice HelloGit.class is ignored by .gitignore):"
    git status -s

    # 4. Stage & commit (git add, git commit)
    git add .gitignore HelloGit.java
    git commit -m "Initial commit with .gitignore and HelloGit.java" | Out-Null
    Write-Host "`n[3] Committed initial snapshot:"
    git log --oneline -n 1

    # 5. Connect local bare remote & push (git remote add, git push)
    git remote add origin $remoteBare
    git push --quiet -u origin main
    if ($LASTEXITCODE -ne 0) { throw "git push failed" }
    Write-Host "`n[4] Pushed 'main' to local bare remote."
    Pop-Location

    # 6. Simulate a second developer cloning and pulling updates (git clone, git pull)
    git clone --quiet $remoteBare $devBRepo
    if ($LASTEXITCODE -ne 0) { throw "git clone failed" }
    Write-Host "[5] Cloned bare remote into dev-b-repo."

    Push-Location $devARepo
    "// Second update" | Add-Content -Path "HelloGit.java"
    git add HelloGit.java
    git commit -m "Add documentation comment" | Out-Null
    git push --quiet origin main
    if ($LASTEXITCODE -ne 0) { throw "git push (second update) failed" }
    Pop-Location

    Push-Location $devBRepo
    Write-Host "`n[6] Pulling latest commits in dev-b-repo (git pull):"
    git pull --quiet origin main
    if ($LASTEXITCODE -ne 0) { throw "git pull failed" }
    git log --oneline
    Pop-Location
}
finally {
    while ((Get-Location).Path -like "$sandboxRoot*") {
        Pop-Location
    }
    if (Test-Path $sandboxRoot) {
        Remove-Item -Path $sandboxRoot -Recurse -Force
    }
    Write-Host "`n[Cleanup] Removed temporary sandbox directory safely."
}
