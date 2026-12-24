# Working on FreebyZone

## Branches

`main` always works. New work happens in a short branch and comes back through a pull request.

1. Update `main`: `git switch main`, then `git pull`.
2. Create a branch: `git switch -c feature/short-description`.
3. Commit in small steps and push the branch.
4. Open a pull request to `main` and wait for the checks to turn green.
5. Merge it with **Create a merge commit**, then delete the branch.

| Branch name | Use it for |
|---|---|
| `feature/…` | Something new |
| `fix/…` | A bug |
| `docs/…` | Only documentation |
| `chore/…` | Tools, builds and settings |

## Commits

`<type>: <short description>`, for example `feat: let shops add more items to a live offer`.

Types: `feat`, `fix`, `test`, `docs`, `refactor`, `build`, `ci`, `chore`.

Each commit does one thing and compiles by itself.

## Versions

Tags look like `v0.6.0` and are created on `main` after a merge.

- New feature: raise the middle number.
- Bug fix: raise the last number.
- The first number becomes 1 when real customers use FreebyZone.

## Checks

GitHub checks the parts that a push changes. You can run the same checks yourself first.

| Changed | Command |
|---|---|
| A Java service | `./mvnw -f services/<name>/pom.xml verify` |
| Website | `npm run lint`, `npm run typecheck` and `npm test` in `frontend/web` |
| Deployment files | See the [deployment guide](docs/deployment/deployment-guide.md) |

## Rules

- Passwords, keys and `.env` files never go into Git.
- Settings come from environment variables, `plans.yml` or `terraform.tfvars`, never from code.
- The backend checks every rule again, even when the website already did.
- Each service reads and changes only its own database.
- When files are added, moved or removed, update [the file structure](docs/file-structure.md).
