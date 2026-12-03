# Day 16 — Usage Guide (Safe Local Git Demonstrations)

## Run Task 1 (Git Fundamentals Sandbox)
From the repository root (PowerShell):

```powershell
powershell -ExecutionPolicy Bypass -File Daily-Task/Day-16/Task-1/git-fundamentals-demo.ps1
```

## Run Task 2 (Branching, Merge, Rebase & Conflict Resolution Sandbox)
```powershell
powershell -ExecutionPolicy Bypass -File Daily-Task/Day-16/Task-2/git-branch-merge-rebase-demo.ps1
```

---

## Reference: SSH Key Setup for GitHub (Read-Only Guide)
> **Note:** Do not overwrite existing keys if `~/.ssh/id_ed25519` already exists. Check first with `Get-ChildItem ~/.ssh`.

1. **Generate a new Ed25519 SSH key (only if you do not already have one):**
   ```powershell
   ssh-keygen -t ed25519 -C "your_email@example.com"
   ```
2. **Start the SSH agent and add your key:**
   ```powershell
   Get-Service ssh-agent | Set-Service -StartupType Automatic
   Start-Service ssh-agent
   ssh-add "$env:USERPROFILE\.ssh\id_ed25519"
   ```
3. **Copy your public key (`id_ed25519.pub`) and add it under GitHub -> Settings -> SSH and GPG keys:**
   ```powershell
   Get-Content "$env:USERPROFILE\.ssh\id_ed25519.pub"
   ```
4. **Verify connection:**
   ```powershell
   ssh -T git@github.com
   ```

## Essential Git Commands Quick Reference
- `git init` — Initialize a new local repository
- `git clone <url>` — Clone an existing repository
- `git add <file>` / `git add .` — Stage changes
- `git commit -m "message"` — Record staged snapshot
- `git push -u origin <branch>` — Push local branch to remote
- `git pull origin <branch>` — Fetch and integrate remote commits
- `git switch -c <branch>` — Create and switch to a new branch
- `git merge <branch>` — Combine branch histories
- `git rebase <branch>` — Replay current branch commits onto target branch
