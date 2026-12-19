# Releasing

The plugin version mirrors the bundled Checkstyle version. GitHub releases are automated with [release-please](https://github.com/googleapis/release-please) and published to the SonarQube Marketplace through [SonarSource/sonar-update-center-properties](https://github.com/SonarSource/sonar-update-center-properties).

## Prerequisites

- The target Checkstyle upgrade (for example `<checkstyle.version>14.5.0</checkstyle.version>` in `pom.xml`) is merged into `master`.
- Write access to `checkstyle/sonar-checkstyle` and a local fork of `SonarSource/sonar-update-center-properties` with a `base` remote pointing to upstream.

## Preparing the Release

1. Sync `master` and create a `release/<version>` branch:

```bash
# sync local master with upstream and create the release prep branch
git fetch base --prune
git checkout master
git merge --ff-only base/master
git checkout -b release/<version>
```

1. Add a `<version>` row at the top of the compatibility table in [`README.md`](../README.md). Keep `Sonar min` aligned with `sonar.api-version` in `pom.xml` (`11.1.0.2693` maps to SonarQube `25.2`).
1. Run `mise run check` to verify Markdown linting passes.
1. Commit with a `Release-As: <version>` footer so `release-please` targets `<version>` instead of a patch bump, validate with `conform`, and push:

```bash
# commit the compatibility update with a Release-As footer
git add README.md
git commit -m "chore: release <version>" -m "Release-As: <version>"
# verify the commit passes .conform.yaml
mise run conform
# push the branch to your fork
git push -u origin release/<version>
```

1. Open a pull request against `checkstyle/sonar-checkstyle:master`:
   - Title: `chore: release <version>`
   - Body (include `Release-As: <version>` so it is preserved even if squash-merged):

```text
add `<version>` to the compatibility matrix and trigger the `<version>` release PR via release-please.

Release-As: <version>
```

1. Merge the pull request once `Verify` and `CodeQL` pass. Merging runs `.github/workflows/release.yml`, which opens or updates a `release-please` PR titled `chore(release): release <version>` updating `.release-please-manifest.json`, `CHANGELOG.md`, `pom.xml` and the integration/test fixture POMs.

## Publishing the GitHub Release

> [!NOTE]
> `release-please` runs with the default `GITHUB_TOKEN`, so its PR may not trigger `pull_request` workflows automatically.
> Close and reopen the PR (or push an update) if required checks do not start.

1. Review the `chore(release): release <version>` pull request opened by `release-please` and verify `CHANGELOG.md` and version bumps.
1. Wait for all checks (`Verify`, `CodeQL`, `Dependency Review` and `SonarCloud`) to pass, then merge the PR.
1. Confirm the `Release` workflow finishes both `Release Please` and `Build and Upload`.
1. Verify the published tag `checkstyle-sonar-plugin-<version>` and uploaded `checkstyle-sonar-plugin-<version>.jar` asset at <https://github.com/checkstyle/sonar-checkstyle/releases>.

## Updating the SonarQube Marketplace

1. In your local fork of `SonarSource/sonar-update-center-properties`, sync `master` and open a `checkstyle/<version>` branch:

```bash
# sync master with upstream and open the Marketplace update branch
git fetch base --prune
git checkout master
git merge --ff-only base/master
git checkout -b checkstyle/<version>
```

1. Look up the latest SonarQube Server (`sqs`) and SonarQube Community Build (`sqcb`) versions at the top of `update-center-source.properties` (for example `2026.6` and `26.12`).
1. Edit `checkstyle.properties`:
   - Append the previous release to `archivedVersions` and set `publicVersions=<version>`.
   - Cap the archived release's `sqs` and `sqcb` ranges to the current SonarQube releases using trailing wildcards (`[2025.2,<latest-sqs>.*]` and `[25.2,<latest-sqcb>.*]`). Never leave `LATEST` on an archived version.
   - Add a new `<version>` block at the top with `[2025.2,LATEST]` / `[25.2,LATEST]` (or updated minimums if `sonar.api-version` changed), the release date (`YYYY-MM-DD`), `changelogUrl` and `downloadUrl`.

Example diff pattern (publishing `14.5.0` and archiving `14.3.0` when `sqs` is `2026.6` and `sqcb` is `26.12`):

```properties
archivedVersions=...,13.7.0,14.3.0
publicVersions=14.5.0

14.5.0.description=Upgrade to Checkstyle 14.5.0
14.5.0.sqs=[2025.2,LATEST]
14.5.0.sqcb=[25.2,LATEST]
14.5.0.date=2026-12-19
14.5.0.changelogUrl=https://github.com/checkstyle/sonar-checkstyle/releases/tag/checkstyle-sonar-plugin-14.5.0
14.5.0.downloadUrl=https://github.com/checkstyle/sonar-checkstyle/releases/download/checkstyle-sonar-plugin-14.5.0/checkstyle-sonar-plugin-14.5.0.jar

14.3.0.description=Upgrade to Checkstyle 14.3.0
14.3.0.sqs=[2025.2,2026.6.*]
14.3.0.sqcb=[25.2,26.12.*]
```

1. Validate the metadata locally with the command from `.github/workflows/build.yml` in `SonarSource/sonar-update-center-properties` (update the plugin version if `build.yml` has moved on):

```bash
# validate update-center-source.properties and checkstyle.properties without writing output files
mvn org.sonarsource.update-center:sonar-update-center-mojo:1.38.0.4919:generate-metadata \
  -DinputFile=update-center-source.properties \
  -DvalidateOnly=true \
  -DoutputDir=/tmp
```

1. Commit and push the branch:

```bash
# commit and push the Marketplace metadata update
git add checkstyle.properties
git commit -m "checkstyle: update to <version>"
git push -u origin checkstyle/<version>
```

1. Open a pull request against `SonarSource/sonar-update-center-properties:master`:
   - Title: `checkstyle: update to <version>`
   - Body (SonarSource reviewers verify the SonarCloud quality gate):

```text
sonarcloud project: https://sonarcloud.io/dashboard?id=checkstyle_sonar-checkstyle
```

1. Wait for Gitar review and StepSecurity checks to pass.

## Updating the Tracking Issue

Comment on the Checkstyle upgrade issue in `checkstyle/sonar-checkstyle` with links to both the GitHub Release and the SonarQube Marketplace PR:

```text
released `<version>`: https://github.com/checkstyle/sonar-checkstyle/releases/tag/checkstyle-sonar-plugin-<version>

marketplace update PR: https://github.com/SonarSource/sonar-update-center-properties/pull/<pr-number>
```

## Reference Examples

- Release preparation PR: [#643](https://github.com/checkstyle/sonar-checkstyle/pull/643)
- `release-please` PR: [#642](https://github.com/checkstyle/sonar-checkstyle/pull/642)
- Published GitHub Release: [checkstyle-sonar-plugin-14.5.0](https://github.com/checkstyle/sonar-checkstyle/releases/tag/checkstyle-sonar-plugin-14.5.0)
- SonarQube Marketplace PR: [SonarSource/sonar-update-center-properties#996](https://github.com/SonarSource/sonar-update-center-properties/pull/996)
- Tracking issue comment: [#628](https://github.com/checkstyle/sonar-checkstyle/issues/628#issuecomment-7867720522)
