# MineSweeper -  Java Swing
[![Java CI](https://github.com/PavelApis/MineSweeper/actions/workflows/build.yml/badge.svg)](https://github.com/PavelApis/MineSweeper/actions/workflows/build.yml "Java CI")
[![version](https://img.shields.io/github/v/release/PavelApis/MineSweeper)](https://github.com/PavelApis/MineSweeper/releases)
[![codecov](https://codecov.io/gh/PavelApis/MineSweeper/branch/master/graph/badge.svg)](https://codecov.io/gh/PavelApis/MineSweeper)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=io.github.pavelapis%3Aminesweeper&metric=coverage)](https://sonarcloud.io/summary/new_code?id=io.github.pavelapis%3Aminesweeper)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=io.github.pavelapis%3Aminesweeper&metric=code_smells)](https://sonarcloud.io/summary/new_code?id=io.github.pavelapis%3Aminesweeper)
[![Lines of Code](https://sonarcloud.io/api/project_badges/measure?project=io.github.pavelapis%3Aminesweeper&metric=ncloc)](https://sonarcloud.io/summary/new_code?id=io.github.pavelapis%3Aminesweeper)

**MineSweeper**  is a Java written platform independent clone of well known office game made in Swing framework.

### How to Run

Download the archive for your platform from [GitHub Releases](https://github.com/PavelApis/MineSweeper/releases) and extract it. The archives include a Java runtime.

- **Windows x64** — open `MineSweeper/MineSweeper.exe`.
- **Ubuntu x64** — run `./MineSweeper/bin/MineSweeper`.
- **macOS** — choose `macos-arm64` for Apple Silicon or `macos-x64` for Intel and open `MineSweeper.app`. Apple Gatekeeper may prompt you because these builds are distributed without notarization. [Apple Support](https://support.apple.com/en-us/102445)

To build from source, install JDK 17 and Maven, run `mvn verify`, then launch the resulting `target/minesweeper-1.0-SNAPSHOT.jar` with `java -jar`.

### Publishing a Release

1. Open [Actions → Release MineSweeper](https://github.com/PavelApis/MineSweeper/actions/workflows/release.yml).
2. Click **Run workflow**, select `master`, and choose `patch` (default), `minor`, or `major`.
3. Click **Run workflow** again. The workflow calculates the next version from the release tags and the Maven version, then builds and verifies all four packages. Once they pass, it tags the selected commit and publishes the archives under **Releases**.

With no release tags, `patch` increments `1.0-SNAPSHOT` to `1.0.1`. The workflow applies the new Maven version in the release build and records it as a Git tag.

If the publish job fails after creating the tag, use **Re-run failed jobs** on the same run to retry publishing that version.

To download the latest release archives into a local `releases/` directory, run this command with GitHub CLI from the repository root.

```sh
gh release download --pattern 'MineSweeper-*' --dir releases
```

### Help
If you have any questions you can email me beentogreen@gmail.com.
## Author
You can follow my GitHub Profile to stay updated about my latest projects: [![GitHub Follow](https://img.shields.io/badge/Connect-PavelApis-blue.svg?logo=Github&longCache=true&style=social&label=Follow)](https://github.com/PavelApis)

### Issues
[![GitHub Issues](https://img.shields.io/github/issues/PavelApis/MineSweeper.svg?style=flat&label=Issues&maxAge=2592000)](https://github.com/PavelApis/MineSweeper/issues)

### License
[![MIT](https://img.shields.io/badge/License-MIT-brightgreen)](https://github.com/PavelApis/MineSweeper/blob/master/LICENSE.txt)

