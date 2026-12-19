# Sonar Checkstyle

[![License](https://img.shields.io/github/license/checkstyle/sonar-checkstyle?style=for-the-badge)](LICENSE.txt)
[![Verify](https://img.shields.io/github/actions/workflow/status/checkstyle/sonar-checkstyle/sonar-checkstyle-workflows.yml?branch=master&style=for-the-badge&label=Verify)](https://github.com/checkstyle/sonar-checkstyle/actions/workflows/sonar-checkstyle-workflows.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/checkstyle/sonar-checkstyle/codeql-analysis.yml?branch=master&style=for-the-badge&label=CodeQL)](https://github.com/checkstyle/sonar-checkstyle/actions/workflows/codeql-analysis.yml)
[![SonarCloud](https://img.shields.io/sonar/quality_gate/checkstyle_sonar-checkstyle?server=https%3A%2F%2Fsonarcloud.io&style=for-the-badge&label=SonarCloud)](https://sonarcloud.io/dashboard?id=checkstyle_sonar-checkstyle)
[![GitHub Release](https://img.shields.io/github/v/release/checkstyle/sonar-checkstyle?style=for-the-badge&label=GitHub%20Release)](https://github.com/checkstyle/sonar-checkstyle/releases)
[![SonarQube Marketplace](https://img.shields.io/badge/dynamic/regex?url=https%3A%2F%2Fraw.githubusercontent.com%2FSonarSource%2Fsonar-update-center-properties%2Fmaster%2Fcheckstyle.properties&search=%5EpublicVersions%3D(%3F%3A.*%2C)%3F(%5B%5E%5Cs%2C%5D%2B)&replace=%241&flags=m&style=for-the-badge&label=SonarQube%20Marketplace)](https://github.com/SonarSource/sonar-update-center-properties/blob/master/checkstyle.properties)

This plugin provides [Checkstyle](https://checkstyle.org/) coding rules for [SonarQube](https://www.sonarsource.com/products/sonarqube/).

---

## Installation

1. Install the plugin via the SonarQube Marketplace, or download the JAR from [GitHub Releases](https://github.com/checkstyle/sonar-checkstyle/releases) and follow the [SonarQube plugin installation documentation](https://docs.sonarsource.com/sonarqube/latest/instance-administration/marketplace/).
2. Configure instances from template rules in the `Checkstyle` repository.
3. Add rules or instances from the `Checkstyle` repository to your Quality Profile.

## Compatibility

SonarSource maintains an additional [plugin version matrix](https://docs.sonarsource.com/sonarqube/latest/instance-administration/plugin-version-matrix/).

| Checkstyle Plugin | Sonar min | Sonar max | Checkstyle | JDK |
| --- | --- | --- | --- | --- |
| 14.5.0 | 25.2 | 26.4+ | 14.5.0 | 21 |
| 14.3.0 | 25.2 | 26.4+ | 14.3.0 | 21 |
| 13.8.0 | 25.2 | 26.4+ | 13.8.0 | 21 |
| 13.7.0 | 25.2 | 26.4+ | 13.7.0 | 21 |
| 13.4.1 | 25.2 | 26.4+ | 13.4.1 | 21 |

<details>
<summary>Older versions (10.x and earlier)</summary>

| Checkstyle Plugin | Sonar min | Sonar max | Checkstyle | JDK |
| --- | --- | --- | --- | --- |
| 10.26.1 | 9.9 | 10.7+ | 10.26.1 | 11 |
| 10.23.0 | 9.9 | 10.7+ | 10.23.0 | 11 |
| 10.21.4 | 9.9 | 10.7+ | 10.21.4 | 11 |
| 10.21.1 | 9.9 | 10.7+ | 10.21.1 | 11 |
| 10.20.2 | 9.9 | 10.7+ | 10.20.2 | 11 |
| 10.20.1 | 9.9 | 10.7+ | 10.20.1 | 11 |
| 10.19.0 | 9.9 | 10.7+ | 10.19.0 | 11 |
| 10.17.0 | 9.9 | 10.0+ | 10.17.0 | 11 |
| 10.16.0 | 9.9 | 10.0+ | 10.16.0 | 11 |
| 10.15.0 | 9.9 | 10.0+ | 10.15.0 | 11 |
| 10.14.2 | 9.9 | 10.0+ | 10.14.2 | 11 |
| 10.14.1 | 9.9 | 10.0+ | 10.14.1 | 11 |
| 10.12.5 | 9.0 | 10.0+ | 10.12.5 | 11 |
| 10.12.3 | 9.0 | 10.0+ | 10.12.3 | 11 |
| 10.12.1 | 9.0 | 10.0+ | 10.12.1 | 11 |
| 10.12.0 | 9.0 | 10.0+ | 10.12.0 | 11 |
| 10.11.0 | 9.0 | 10.0+ | 10.11.0 | 11 |
| 10.9.3 | 9.0 | 10.0+ | 10.9.3 | 11 |
| 10.8.1 | 9.0 | 9.0+ | 10.8.1 | 11 |
| 10.8.0 | 9.0 | 9.0+ | 10.8.0 | 11 |
| 10.7.0 | 9.0 | 9.0+ | 10.7.0 | 11 |
| 10.6.0 | 9.0 | 9.0+ | 10.6.0 | 11 |
| 10.5 | 9.0 | 9.0+ | 10.5 | 11 |
| 10.4 | 9.0 | 9.0+ | 10.4 | 11 |
| 10.3.4 | 9.0 | 9.0+ | 10.3.4 | 11 |
| 10.3.3 | 9.0 | 9.0+ | 10.3.3 | 11 |
| 10.3.2 | 9.0 | 9.0+ | 10.3.2 | 11 |
| 10.3.1 | 9.0 | 9.0+ | 10.3.1 | 11 |
| 10.3 | 9.0 | 9.0+ | 10.3 | 11 |
| 10.2 | 9.0 | 9.0+ | 10.2 | 11 |
| 10.1 | 9.0 | 9.0+ | 10.1 | 11 |
| 10.0 | 9.0 | 9.0+ | 10.0 | 11 |
| 9.3 | 8.9 | 8.9+ | 9.3 | 1.8 |
| 9.2.1 | 8.9 | 8.9+ | 9.2.1 | 1.8 |
| 9.2 | 8.9 | 8.9+ | 9.2 | 1.8 |
| 9.1 | 8.9 | 8.9+ | 9.1 | 1.8 |
| 9.0.1 | 8.9 | 8.9+ | 9.0.1 | 1.8 |
| 8.45.1 | 7.9 | 7.9+ | 8.45.1 | 1.8 |
| 8.42 | 7.9 | 7.9+ | 8.42 | 1.8 |
| 8.41.1 | 7.9 | 7.9+ | 8.41.1 | 1.8 |
| 8.40 | 7.9 | 7.9+ | 8.40 | 1.8 |
| 8.39 | 7.9 | 7.9+ | 8.39 | 1.8 |
| 8.38 | 7.9 | 7.9+ | 8.38 | 1.8 |
| 8.37 | 7.9 | 7.9+ | 8.37 | 1.8 |
| 8.35 | 7.9 | 7.9+ | 8.35 | 1.8 |
| 4.34 | 7.9 | 7.9+ | 8.34 | 1.8 |
| 4.33 | 7.9 | 7.9+ | 8.33 | 1.8 |
| 4.32 | 7.9 | 7.9+ | 8.32 | 1.8 |
| 4.31 | 7.9 | 7.9+ | 8.31 | 1.8 |
| 4.30 | 7.9 | 7.9+ | 8.30 | 1.8 |
| 4.29 | 7.9 | 7.9+ | 8.29 | 1.8 |
| 4.28 | 7.9 | 7.9+ | 8.28 | 11 |
| 4.27 | 6.7 | 7.7+ | 8.27 | 1.8 |
| 4.26 | 6.7 | 7.7+ | 8.26 | 1.8 |
| 4.25 | 6.7 | 7.7+ | 8.25 | 1.8 |
| 4.24 | 6.7 | 7.7+ | 8.24 | 1.8 |
| 4.23 | 6.7 | 7.7+ | 8.23 | 1.8 |
| 4.22 | 6.7 | 7.7+ | 8.22 | 1.8 |
| 4.21 | 6.7 | 7.7+ | 8.21 | 1.8 |
| 4.20 | 6.7 | 7.7+ | 8.20 | 1.8 |
| 4.19 | 6.7 | 7.7+ | 8.19 | 1.8 |
| 4.18 | 6.7 | 7.7+ | 8.18 | 1.8 |
| 4.17 | 6.7 | 7.5 | 8.17 | 1.8 |
| 4.16 | 5.6.6 | 7.2 | 8.16 | 1.8 |
| 4.15 | 5.6.6 | 7.2 | 8.15 | 1.8 |
| 4.14 | 5.6.6 | 7.2 | 8.14 | 1.8 |
| 4.13 | 5.6.6 | 7.2 | 8.13 | 1.8 |
| 4.12 | 5.6.6 | 7.2 | 8.12 | 1.8 |
| 4.11 | 5.6.6 | 7.2 | 8.11 | 1.8 |
| 4.10.1 | 5.6.6 | 7.2 | 8.10.1 | 1.8 |
| 4.10 | 5.6.6 | 7.2 | 8.10 | 1.8 |
| 4.9 | 5.6.6 | 7.2 | 8.9 | 1.8 |
| 4.8 | 5.6.6 | 7.2 | 8.8 | 1.8 |
| 4.7 | 5.6.6 | 7.2 | 8.7 | 1.8 |
| 4.6 | 5.6.6 | 7.2 | 8.6 | 1.8 |
| 4.5 | 5.6.6 | 7.2 | 8.5 | 1.8 |
| 4.4 | 5.6.6 | 7.2 | 8.4 | 1.8 |
| 4.3 | 5.6.6 | 7.2 | 8.3 | 1.8 |
| 4.2 | 5.6.6 | 7.2 | 8.2 | 1.8 |
| 4.1 | 5.6.6 | 7.2 | 8.1 | 1.8 |
| 4.0 | 5.6.6 | 7.2 | 8.0 | 1.8 |
| 3.8 | 5.6.6 | 7.2 | 7.8.2 | 1.8 |
| 3.7 | 5.6.6 | 7.2 | 7.7 | 1.8 |
| 3.6.1 | 5.6.6 | 7.2 | 7.6.1 | 1.8 |
| 3.6 | 5.6.4 | 7.2 | 7.6 | 1.8 |
| 3.5.1 | 5.6.4 | 7.2 | 7.5.1 | 1.8 |
| 3.5 | 5.6.4 | 7.2 | 7.5 | 1.8 |
| 3.4 | 5.6.4 | 7.2 | 7.4 | 1.8 |
| 3.3 | 5.6.4 | 7.2 | 7.3 | 1.8 |
| 3.2 | 5.6.4 | 7.2 | 7.2 | 1.8 |
| 3.1.2 | 5.6.4 | 7.2 | 7.1.2 | 1.8 |
| 3.1.1 | 5.6.4 | 7.2 | 7.1.1 | 1.8 |
| 3.1 | 5.6.4 | -- | 7.1 | 1.8 |
| 2.4 | 4.5.2 | -- | 6.12.1 | 1.7 |
| 2.3 | 4.5.1 | -- | 6.4.1 | 1.7 |
| 2.2 | 4.5.1 | -- | 6.1 | 1.6 |
| 2.1.1 | 3.6 | -- | 5.6 | 1.6 |
| 2 | 3.6 | -- | 5.6 | 1.6 |

</details>

---

## Development

Building and testing the plugin requires JDK 21 and Maven. Linter versions (actionlint, conform, rumdl, shellcheck) are managed with [mise](https://mise.jdx.dev): run `mise trust` and `mise install` once, then use `mise run check` and `mise run conform`.

```bash
mvn clean install
```

Run the integration tests:

```bash
mvn verify -DskipITs=false -Pintegration-tests
```

Run all linters:

```bash
mise run check
```

## Contributing

See [`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md) for build steps, pull request guidelines and commit conventions, [`docs/upgrading-checkstyle.md`](docs/upgrading-checkstyle.md) for Checkstyle upgrades and [`docs/releasing.md`](docs/releasing.md) for the release process.

## Feedback and Support

- Plugin bugs and feature requests: [GitHub Issues](https://github.com/checkstyle/sonar-checkstyle/issues)
- Core Checkstyle bugs: [Checkstyle issue reporting](https://checkstyle.org/report_issue.html)
- Usage and configuration questions: [Checkstyle Discussions](https://github.com/checkstyle/checkstyle/discussions) or [Checkstyle Discord](https://discord.com/invite/FsUsYC2ura)

## Licensing

This project is licensed under the [GNU LGPL v3.0](LICENSE.txt).
