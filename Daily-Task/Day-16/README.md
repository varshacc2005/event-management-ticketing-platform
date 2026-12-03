# Day 16: Version Control — Git Fundamentals, Branching, Merging & Rebasing

## Objective
Demonstrate practical Git workflows safely inside isolated temporary repositories without modifying the user's real Git configuration, remote repository, or SSH keys.

## Concepts Covered
- **Git Fundamentals (`Task-1`):**
  - `git init`, `git clone`, `git add`, `git commit`, `git push`, `git pull`, and `.gitignore` filtering.
  - SSH authentication workflow (documented in [`USAGE.md`](USAGE.md) as a safe reference guide without altering existing keys).
- **Branching, Merging & Rebasing (`Task-2`):**
  - Creating and switching branches (`git switch -c` / `git checkout -b`).
  - Fast-forward `git merge`.
  - Linear history replay with `git rebase`.
  - Reproducing and resolving a merge conflict (`<<<<<<<`, `=======`, `>>>>>>>`) via manual edit, `git add`, and `git commit`.

## Files Included
- [`Task-1/git-fundamentals-demo.ps1`](Task-1/git-fundamentals-demo.ps1) — Runs `init`, `.gitignore`, `add`, `commit`, local bare remote `push`, `clone`, and `pull` inside `$env:TEMP`.
- [`Task-2/git-branch-merge-rebase-demo.ps1`](Task-2/git-branch-merge-rebase-demo.ps1) — Runs branching, fast-forward merge, `rebase`, and merge-conflict resolution inside `$env:TEMP`.
- [`USAGE.md`](USAGE.md) — Step-by-step execution guide and SSH setup reference.

## Safety Guarantee
Both scripts create a fresh UUID-named temporary folder in `%TEMP%`, apply `--local` Git author settings only inside that temp folder, use a local bare directory as the simulated remote, and delete the temporary folder in `finally`. Your repository, `.git/config`, global `~/.gitconfig`, and `~/.ssh` keys are never touched.

## Expected Output
- **Task 1** shows ignored `.class` files via `.gitignore`, initial commit hash, push to bare remote, clone to a second folder, and `git pull` synchronization.
- **Task 2** shows fast-forward merge, linear rebased commit history, `CONFLICT (content): Merge conflict in config.txt`, conflict markers, and the resolved merge graph.

## Execution Instructions
See [`USAGE.md`](USAGE.md).
