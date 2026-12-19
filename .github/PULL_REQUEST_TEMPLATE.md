# Pull Request Guidelines

Remove this section after reading and write your pull request description below.

- Issue requirement: the target issue must have the `approved` label; reference it in the pull request description (for example `Fixes #123` or `Issue: #123`).
- Local build: run `mvn clean install` before opening the pull request and ensure it passes.
- Commit messages: follow Conventional Commits, enforced by conform in CI:
  - Format: `<type>[(<scope>)]: <description> (#<issue>)` or `<type>[(<scope>)]: <description> (issue #<issue>)` (omit the issue suffix only when no issue exists)
  - Allowed types: `feat`, `fix`, `perf`, `refactor`, `revert`, `chore`, `docs`, `test`, `build`
  - Allowed scopes: `ci`, `deps`, `release`
  - Lowercase imperative description, at most 100 characters in the header, no trailing period, US English spelling, and no `Co-Authored-By` or `Signed-off-by` trailers

See [`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md) for full details. Pull requests with failing CI checks will not be merged.
