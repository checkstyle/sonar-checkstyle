# Upgrading Checkstyle

This guide describes how to upgrade the bundled Checkstyle dependency in `sonar-checkstyle`.

## Updating the Dependency

1. Update `<checkstyle.version>` in [`pom.xml`](../pom.xml) to the target Checkstyle version.
1. Do not bump `<maven.sevntu.checkstyle.plugin.checkstyle.version>` in the same change. That property controls the build-time Checkstyle linter paired with `sevntu-checks` and must stay on a version compatible with `sevntu-checks` (for example `14.0.0` for `sevntu-checks` `1.44.1`, because Checkstyle `14.1+` broke `AbstractNameCheck`).
1. Do not update the `<version>` element in `pom.xml`, `CHANGELOG.md` or the compatibility table in [`README.md`](../README.md) unless you are also cutting a release. Version bumps and `README.md` compatibility rows happen during the release step in [`docs/releasing.md`](releasing.md).

## Updating Rule Counts and Tests

1. Run the unit tests and static analysis checks:

```bash
# compile, run unit tests, JaCoCo, Checkstyle, Sevntu, PMD, SpotBugs and ForbiddenAPIs
mvn clean install
```

1. If the Checkstyle release added, removed or renamed checks, `CheckstyleRulesDefinitionTest` will fail on the expected rule count assertion (`assertThat(rulesWithDuplicateTemplate).hasSize(...)`) in [`src/test/java/org/sonar/plugins/checkstyle/CheckstyleRulesDefinitionTest.java`](../src/test/java/org/sonar/plugins/checkstyle/CheckstyleRulesDefinitionTest.java). Verify the delta against the Checkstyle release notes and update the expected size.
1. If new or updated rule descriptions introduce raw Javadoc tags or HTML markup that fails `CheckstyleRulesDefinitionTest`, check `CheckstyleMetadata.sanitizePropertyDescription` in [`src/main/java/org/sonar/plugins/checkstyle/metadata/CheckstyleMetadata.java`](../src/main/java/org/sonar/plugins/checkstyle/metadata/CheckstyleMetadata.java).
1. Run the integration tests if you want to verify SonarQube rule registration and analysis end to end (requires downloading SonarQube):

```bash
# run integration tests against SonarQube via Orchestrator
mvn verify -DskipITs=false -Pintegration-tests
```

1. If `RunPluginTest` fails due to a newly added check that cannot run with default configuration in the test project, inspect `DEACTIVATED_RULES` and `DEACTIVATED_TEMPLATE_RULES` in [`src/it/java/org/checkstyle/plugins/sonar/RunPluginTest.java`](../src/it/java/org/checkstyle/plugins/sonar/RunPluginTest.java).

## Opening the Pull Request

1. Commit with Conventional Commits, referencing the upgrade issue:

```bash
# commit the Checkstyle dependency upgrade
git add pom.xml src/test/java/org/sonar/plugins/checkstyle/CheckstyleRulesDefinitionTest.java
git commit -m "feat: update checkstyle to <version> (#<issue>)"
# verify the commit passes .conform.yaml
mise run conform
```

1. Push the branch and open a pull request against `checkstyle/sonar-checkstyle:master`.
1. Once merged, follow [`docs/releasing.md`](releasing.md) to publish the matching plugin release.
