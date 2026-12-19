# Contribution Guidelines

This guide sets the expectations for reporting issues and submitting pull requests to the Checkstyle SonarQube Plugin.

## Contents

- [Getting Started](#getting-started)
- [Opening an Issue](#opening-an-issue)
- [Submitting Pull Requests](#submitting-pull-requests)
- [Commit Messages](#commit-messages)
- [Code Review](#code-review)
- [Reporting Security Issues](#reporting-security-issues)
- [Asking Questions](#asking-questions)
- [Releasing](#releasing)

## Getting Started

Building and testing the plugin requires JDK 21 and Maven. Run the unit tests and validations locally with:

```bash
mvn clean install
```

Run the integration tests with:

```bash
mvn verify -DskipITs=false -Pintegration-tests
```

Linter versions (actionlint, conform, rumdl, shellcheck) are managed with [mise](https://mise.jdx.dev). Run `mise trust` and `mise install` once, then run all linters or validate commits locally:

```bash
mise run check
mise run conform
```

Select an open issue with the `approved` label from the [issues page](https://github.com/checkstyle/sonar-checkstyle/issues). Comment on the issue to let others know you are working on it. If you change your mind, remove or update your comment. If an older comment has no linked pull request or recent activity, you may comment and take over the issue.

### Testing and Validation Notes

- `mvn clean install` enforces Checkstyle, Sevntu, PMD, SpotBugs, ForbiddenAPIs and per-class JaCoCo line and branch coverage thresholds defined in [`pom.xml`](../pom.xml) (100% by default for new classes).
- Build the plugin JAR quickly without tests or static checks:

```bash
mvn clean package -Pno-validations
```

- Check for flaky order-dependent tests with NonDex (also run in CI):

```bash
mvn clean nondex:nondex -Dcheckstyle.ant.skip=true
```

- Test the packaged plugin against a local SonarQube instance by copying the JAR from `target/` into `test-resources/tmp/extensions/plugins/` and starting [`test-resources/docker-compose.yml`](../test-resources/docker-compose.yml):

```bash
docker compose -f test-resources/docker-compose.yml up
```

## Opening an Issue

Before filing an issue here, verify that the problem belongs to this plugin and not to Checkstyle itself. Core Checkstyle bugs belong in the [Checkstyle issue tracker](https://checkstyle.org/report_issue.html).

When opening a plugin issue:

- Confirm the behavior on the latest plugin release from [GitHub Releases](https://github.com/checkstyle/sonar-checkstyle/releases).
- Search existing issues to avoid duplicates.
- Fill out the issue template with your SonarQube version, plugin version, reproduction steps and relevant logs or stack traces.
- Format code, XML configurations and logs in fenced code blocks.

## Submitting Pull Requests

- Target an issue with the `approved` label and reference it in the pull request description (for example `Fixes #123` or `Issue: #123`).
- Follow the pull request template in [`.github/PULL_REQUEST_TEMPLATE.md`](PULL_REQUEST_TEMPLATE.md).
- Run `mvn clean install` locally and ensure all checks pass.
- Keep pull requests small and focused on one issue so reviews stay straightforward.
- Follow the [Commit Messages](#commit-messages) rules; CI enforces them with conform.

## Commit Messages

Every commit must follow [Conventional Commits](https://www.conventionalcommits.org/), enforced in CI using [`.conform.yaml`](../.conform.yaml):

```text
<type>[(<scope>)]: <description> (#<issue>)
```

You can also write `(issue #<issue>)` at the end of the subject. Omit the issue reference only when no issue exists (such as dependency updates or minor documentation fixes).

- Allowed types: `feat`, `fix`, `perf`, `refactor`, `revert`, `chore`, `docs`, `test`, `build`
- Allowed scopes: `ci`, `deps`, `release` (use as scopes, never as types, for example `chore(ci): add conform workflow`)
- Header rules: lowercase imperative description, at most 100 characters, no trailing period, US English spelling
- Breaking changes: `BREAKING CHANGE: <what breaks>` footer line instead of `!` after the type
- Footers and bodies: no prose bodies or attribution trailers (`Co-Authored-By`, `Signed-off-by`)

Examples:

```text
fix: omit unset filter properties from exported Checkstyle XML (#639)
feat: upgrade Checkstyle dependency to 14.5.0 (issue #628)
chore(deps): update guava to 33.7.1-jre
```

## Code Review

All changes require review via GitHub pull requests.

- Reply to every review comment with a follow-up question or confirmation once addressed.
- Keep reviews constructive and respectful.
- If a review has been waiting for more than a week, ping the maintainers on the pull request.

## Reporting Security Issues

Do not open a public issue for a security vulnerability. Report it privately through [GitHub Security Advisories](https://github.com/checkstyle/sonar-checkstyle/security/advisories/new).

## Asking Questions

Use [Checkstyle Discussions](https://github.com/checkstyle/checkstyle/discussions) or the [Checkstyle Discord](https://discord.com/invite/FsUsYC2ura) for usage and configuration questions. Reserve GitHub issues for bug reports and feature requests.

## Releasing

See [`docs/upgrading-checkstyle.md`](../docs/upgrading-checkstyle.md) for upgrading the bundled Checkstyle dependency and [`docs/releasing.md`](../docs/releasing.md) for cutting GitHub releases and submitting SonarQube Marketplace updates.
