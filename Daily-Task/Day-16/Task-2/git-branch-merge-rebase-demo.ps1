# Day 16 (Task 2) - Safe Local Branching, Merge, Rebase & Conflict Resolution Demo
# Runs entirely inside an isolated temporary directory without modifying
# your global Git config, real repository, remote origin, or SSH keys.

$ErrorActionPreference = "Stop"
$sandboxRoot = Join-Path ([System.IO.Path]::GetTempPath()) ("git-day16-task2-" + [System.Guid]::NewGuid().ToString("N").Substring(0, 8))

try {
    Write-Host "=== Day 16 / Task 2: Branching, Merge, Rebase & Conflicts ==="
    New-Item -ItemType Directory -Path $sandboxRoot | Out-Null
    Push-Location $sandboxRoot

    git init -b main | Out-Null
    git config --local user.name "Training Student"
    git config --local user.email "student@example.local"

    "tier=STANDARD`nprice=1000" | Set-Content -Path "config.txt" -Encoding UTF8
    git add config.txt
    git commit -m "Base config on main" | Out-Null

    # 1. Create & switch to feature branch cleanly, then fast-forward merge
    git switch -c feature/logging | Out-Null
    "log_level=INFO" | Set-Content -Path "logging.txt" -Encoding UTF8
    git add logging.txt
    git commit -m "Add logging config" | Out-Null

    git switch main | Out-Null
    git merge feature/logging | Out-Null
    Write-Host "[1] Fast-forward merged feature/logging into main:"
    git log --oneline

    # 2. Demonstrate Rebase on a clean non-conflicting branch
    git switch -c feature/metrics | Out-Null
    "metrics_enabled=true" | Set-Content -Path "metrics.txt" -Encoding UTF8
    git add metrics.txt
    git commit -m "Enable metrics" | Out-Null

    git switch main | Out-Null
    "health_check=true" | Set-Content -Path "health.txt" -Encoding UTF8
    git add health.txt
    git commit -m "Add health check on main" | Out-Null

    git switch feature/metrics | Out-Null
    git rebase main | Out-Null
    Write-Host "`n[2] Rebased feature/metrics onto latest main (linear history):"
    git log --oneline

    git switch main | Out-Null
    git merge feature/metrics | Out-Null

    # 3. Reproduce a Merge Conflict and resolve it deterministically
    git switch -c feature/vip-price | Out-Null
    "tier=STANDARD`nprice=2500" | Set-Content -Path "config.txt" -Encoding UTF8
    git add config.txt
    git commit -m "Update price to 2500 on feature/vip-price" | Out-Null

    git switch main | Out-Null
    "tier=STANDARD`nprice=1500" | Set-Content -Path "config.txt" -Encoding UTF8
    git add config.txt
    git commit -m "Update price to 1500 on main" | Out-Null

    Write-Host "`n[3] Triggering intentional merge conflict on config.txt:"
    $mergeOutput = git merge feature/vip-price 2>&1
    $mergeOutput | ForEach-Object { Write-Host "  $_" }

    Write-Host "`n[4] Conflict markers inside config.txt:"
    Get-Content "config.txt" | ForEach-Object { Write-Host "  $_" }

    # Resolve conflict by choosing agreed price=2000, staging, and committing
    "tier=STANDARD`nprice=2000" | Set-Content -Path "config.txt" -Encoding UTF8
    git add config.txt
    git commit -m "Resolve price merge conflict (set agreed price=2000)" | Out-Null

    Write-Host "`n[5] Resolved merge commit history:"
    git log --oneline --graph -n 6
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
