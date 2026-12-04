# Assignment 3 — Git Fundamentals and Collaboration

## Deliverables
- **Project Source:** [`student-record-app/`](student-record-app/) (Java/Maven Student Record Application)
- **Local Repository Archive (with full `.git` history):** [`student-record-app.zip`](student-record-app.zip)
- **GitHub Repository:** `https://github.com/varshacc2005/event-management-ticketing-platform.git`

---

## 1. Initialize Git Repository & Add README
Initialized a Git repository for the Student Record Application with `main` as the default branch, added [`student-record-app/README.md`](student-record-app/README.md), [`student-record-app/pom.xml`](student-record-app/pom.xml), [`student-record-app/.gitignore`](student-record-app/.gitignore), and the initial Java source files (`Student.java`, `App.java`).

```text
> git init -b main
Initialized empty Git repository in .../assignment/assignment3/student-record-app/.git/

> git add .
> git commit -m "Initial commit: add student record app, README, and Java/Maven .gitignore"
[main (root-commit) 147babb] Initial commit: add student record app, README, and Java/Maven .gitignore
 5 files changed, 171 insertions(+)
```

---

## 2. Feature Branch, Commit, and Merge
Created `feature/search-student`, implemented `StudentService.java` (`findById` and `searchByName`) and integrated it into `App.java`, verified compilation and execution with `javac` / `java`, committed the changes, and merged into `main` using `--no-ff`.

```text
> git checkout -b feature/search-student
Switched to a new branch 'feature/search-student'

> git add .
> git commit -m "feat: add student search by ID and name"
[feature/search-student a8ff7db] feat: add student search by ID and name
 2 files changed, 31 insertions(+)

> git checkout main
> git merge --no-ff feature/search-student -m "Merge branch 'feature/search-student' into main"
Merge made by the 'ort' strategy.
 src/main/java/com/student/App.java                 |  8 ++++++++
 .../java/com/student/service/StudentService.java   | 23 ++++++++++++++++++++++
 2 files changed, 31 insertions(+)
```

---

## 3. Deliberate Merge Conflict & Resolution
To create a deliberate merge conflict, two branches were created from `main` and both modified `APP_TITLE` on line 11 of `src/main/java/com/student/App.java`:
- `branch-gpa-update` (`a338775`): updated `APP_TITLE` to `"=== Student Record Management System v1.1 (GPA Scale: 10.0) ==="`
- `branch-honor-roll` (`e6d95ce`): updated `APP_TITLE` to `"=== Student Record Management System v1.1 (Honor Roll Enabled) ==="`

Merging `branch-gpa-update` into `main` succeeded (`f275aa0`), and then merging `branch-honor-roll` triggered the conflict:

```text
> git merge branch-honor-roll
Auto-merging src/main/java/com/student/App.java
CONFLICT (content): Merge conflict in src/main/java/com/student/App.java
Automatic merge failed; fix conflicts and then commit the result.

> git status
Unmerged paths:
  (use "git add <file>..." to mark resolution)
	both modified:   src/main/java/com/student/App.java
```

Conflict markers in `App.java`:
```java
<<<<<<< HEAD
    private static final String APP_TITLE = "=== Student Record Management System v1.1 (GPA Scale: 10.0) ===";
=======
    private static final String APP_TITLE = "=== Student Record Management System v1.1 (Honor Roll Enabled) ===";
>>>>>>> branch-honor-roll
```

### How It Was Resolved
1. Opened `src/main/java/com/student/App.java` and removed the `<<<<<<<`, `=======`, and `>>>>>>>` markers.
2. Combined both changes into a single unified title:
   ```java
   private static final String APP_TITLE = "=== Student Record Management System v1.1 (GPA Scale: 10.0 | Honor Roll Enabled) ===";
   ```
3. Recompiled and ran `App` with `javac` / `java` to verify there were no syntax or runtime errors.
4. Staged the resolved file and completed the merge commit:
   ```text
   > git add src/main/java/com/student/App.java
   > git commit -m "Resolve merge conflict between branch-gpa-update and branch-honor-roll"
   [main 2f4b466] Resolve merge conflict between branch-gpa-update and branch-honor-roll
   ```

---

## 4. Java/Maven `.gitignore`
Configured [`student-record-app/.gitignore`](student-record-app/.gitignore) to exclude:
- Compiled bytecode (`*.class`)
- Maven build output and release artifacts (`target/`, `pom.xml.tag`, `release.properties`, etc.)
- Packaged archives (`*.jar`, `*.war`, `*.ear`, `*.zip`, `*.tar.gz`)
- Log files (`*.log`, `hs_err_pid*`)
- IDE metadata (`.idea/`, `*.iml`, `.classpath`, `.project`, `.settings/`, `.vscode/`)
- OS files (`.DS_Store`, `Thumbs.db`, `desktop.ini`)

Compiling into `target/classes` verified that `git status` cleanly ignored the `target/` directory.

---

## 5. Remote Repository, Push, and Pull
Connected `student-record-app` to a bare remote repository (`remote-repo.git`), pushed `main` and all feature branches, simulated a collaborator commit in a separate clone, pushed from the collaborator clone, and pulled the update back into `student-record-app`.

```text
> git remote add origin ../remote-repo.git
> git remote -v
origin	../remote-repo.git (fetch)
origin	../remote-repo.git (push)

> git push -u origin main
branch 'main' set up to track 'origin/main'.
To ../remote-repo.git
 * [new branch]      main -> main

> git push origin --all
To ../remote-repo.git
 * [new branch]      branch-gpa-update -> branch-gpa-update
 * [new branch]      branch-honor-roll -> branch-honor-roll
 * [new branch]      feature/search-student -> feature/search-student
```

After pushing commit `e9c24ef` from the collaborator clone, running `git pull origin main` in `student-record-app`:
```text
> git pull origin main
From ../remote-repo
 * branch            main       -> FETCH_HEAD
   2f4b466..e9c24ef  main       -> origin/main
Updating 2f4b466..e9c24ef
Fast-forward
 README.md | 3 +++
 1 file changed, 3 insertions(+)
```

---

## Commit History (`git log --graph --oneline --all --decorate`)
```text
* e9c24ef (HEAD -> main, origin/main) docs: update README from collaborator clone
*   2f4b466 Resolve merge conflict between branch-gpa-update and branch-honor-roll
|\  
| * e6d95ce (origin/branch-honor-roll, branch-honor-roll) Update title with Honor Roll info on branch-honor-roll
* |   f275aa0 Merge branch 'branch-gpa-update' into main
|\ \  
| |/  
|/|   
| * a338775 (origin/branch-gpa-update, branch-gpa-update) Update title with GPA scale info on branch-gpa-update
|/  
*   1fef77e Merge branch 'feature/search-student' into main
|\  
| * a8ff7db (origin/feature/search-student, feature/search-student) feat: add student search by ID and name
|/  
* 147babb Initial commit: add student record app, README, and Java/Maven .gitignore
```
