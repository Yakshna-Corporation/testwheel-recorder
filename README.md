# TestWheel Recorder CLI

[![Release](https://img.shields.io/github/v/release/Yakshna-Corporation/testwheel-recorder)](https://github.com/Yakshna-Corporation/testwheel-recorder/releases/latest)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://adoptium.net/)
[![Playwright](https://img.shields.io/badge/Playwright-1.65.2-green)](https://playwright.dev/java/)

**Free, open-source browser automation recording with Java and Playwright.**

Capture browser interactions locally and generate Playwright Java scripts and structured JSON. TestWheel Recorder CLI is designed for developers, QA engineers and automation professionals who want a lightweight starting point for web automation without a TestWheel account or server.

**[Download latest release](https://github.com/Yakshna-Corporation/testwheel-recorder/releases/latest)** | **[Explore TestWheel Enterprise](https://www.testwheel.com/?utm_source=github&utm_medium=referral&utm_campaign=recorder_cli)**

## Quick start — no Maven required

The first official release is **v1.0.0**. The commands below use that version; adjust the filename when downloading a newer release.

### 1. Install Java

Install a JDK 21 distribution, such as [Eclipse Temurin](https://adoptium.net/). Use Windows, macOS or Linux with a supported graphical Chromium environment. On Linux, consult the [Playwright installation documentation](https://playwright.dev/java/docs/intro) for system dependencies. Keep browser sandboxing enabled.

```sh
java -version
```

### 2. Download the executable JAR

Open the [v1.0.0 release page](https://github.com/Yakshna-Corporation/testwheel-recorder/releases/tag/v1.0.0) and download `testwheel-recorder-1.0.0.jar` and its `.sha256` checksum into a local directory. Open a terminal in that directory.

Verify the JAR checksum against the published value before executing it.

Windows CMD:

```cmd
certutil -hashfile testwheel-recorder-1.0.0.jar SHA256
```

Linux:

```sh
sha256sum -c testwheel-recorder-1.0.0.jar.sha256
```

macOS:

```sh
shasum -a 256 -c testwheel-recorder-1.0.0.jar.sha256
```

### 3. Verify the CLI and install Chromium

```sh
java -jar testwheel-recorder-1.0.0.jar --version
java -jar testwheel-recorder-1.0.0.jar --help
java -jar testwheel-recorder-1.0.0.jar install
```

Internet access is needed for initial browser installation and remote websites.

### 4. Record a browser session

```sh
java -jar testwheel-recorder-1.0.0.jar record --url https://example.com --output recordings/demo
```

Use a new, private output directory for each session. Interact with the browser, then press Enter in the terminal to finish, or close the original tab. Interrupting the process with Ctrl+C may lose recorded data. Use only websites you are authorized to test.

### 5. Review the generated output

The default export produces Java automation code and JSON in the output directory. Inspect both files before sharing or replaying. The Java code is a starting point for automation, not a complete assertion-based test suite.

```sh
java -jar testwheel-recorder-1.0.0.jar record --help
```

## What you can record

| Interaction | Support |
|---|---|
| Initial HTTP(S) navigation | Yes |
| Click and double-click | Yes |
| Text input | Yes; values redacted by default |
| Native single-select dropdown | Yes; values redacted by default |
| Native checkbox and radio controls | Yes |
| Keyboard input | Enter, Tab, Escape and arrow keys on supported elements |
| Locator generation | ID, name and positional CSS fallback |
| Export | Playwright Java and JSON |

The CLI does not currently record subsequent address-bar navigation, frames, shadow DOM, new tabs, uploads/downloads, multi-select, hover or drag-and-drop. Assertions, centralized test management and AI self-healing are outside its scope. Inspect generated locators and duplicate keyboard/click actions before replay.

Session limits are 10,000 steps, 100 events per fixed second, approximately 20 MiB of accepted event data and two hours. Reaching a limit can result in an incomplete recording.

## Command-line options

| Option | Purpose |
|---|---|
| `--url` | Starting HTTP(S) address; required, without embedded credentials |
| `--output` | Destination directory; defaults to `output` |
| `--format java/json/both` | Export type; defaults to both |
| `--browser chromium` | Select Chromium, the currently supported browser |
| `--capture-text` | Opt in to capturing ordinary input and dropdown values; recognized sensitive fields remain redacted |
| `--strict-privacy` | Redact input/dropdown values and restrict selectors to standard-tag positional selectors; incompatible with `--capture-text` |

Example — JSON only:

```sh
java -jar testwheel-recorder-1.0.0.jar record --url https://example.com --output recordings/json-demo --format json
```

Example — stricter privacy:

```sh
java -jar testwheel-recorder-1.0.0.jar record --url https://example.com --output recordings/private-demo --strict-privacy
```

## Privacy and security

Recording is local; a TestWheel account, database or TestWheel telemetry is not required. By default, the starting URL and entered text/dropdown values are excluded from exports. Selectors can still contain identifying information. Strict privacy mode can omit unsupported elements and does not guarantee anonymity.

Avoid real credentials and production secrets. Review generated files carefully, because untrusted pages can fabricate browser events and browser/OS/driver logs or shell arguments are not covered by export redaction. Use synthetic data for demonstrations. Do not disable Chromium sandboxing.

Report vulnerabilities privately using [SECURITY.md](SECURITY.md).

## Replay generated Java

Review the generated `RecordedTest.java` before compiling. Provide `TW_TARGET_URL` and any `TW_INPUT_<sequence>` values requested by the generated program. The following examples assume that the downloaded JAR is in the current directory and the recording is in `recordings/demo`.

Windows CMD:

```cmd
set TW_TARGET_URL=https://example.com
javac -cp testwheel-recorder-1.0.0.jar recordings/demo/RecordedTest.java
java -cp "testwheel-recorder-1.0.0.jar;recordings/demo" RecordedTest
```

Linux/macOS:

```sh
export TW_TARGET_URL=https://example.com
javac -cp testwheel-recorder-1.0.0.jar recordings/demo/RecordedTest.java
java -cp "testwheel-recorder-1.0.0.jar:recordings/demo" RecordedTest
```

For recordings with redacted values, configure the additional environment variables indicated by the generated source. Use secure local secret handling rather than entering real passwords in shell history. JSON exports use schema version 1; initial navigation and redacted value actions require values to be supplied during replay. These examples are illustrative; successful replay depends on the recorded page, locators and input data.

## From free recording to AI-powered enterprise testing

TestWheel Recorder CLI is a lightweight, standalone tool for capturing browser interactions. When your requirements expand to team-wide automation, test maintenance, execution management and reporting, explore **TestWheel Enterprise**, our commercial AI-powered test automation platform.

| Capability | Open-source Recorder CLI | TestWheel Enterprise |
|---|---|---|
| Web automation | Local browser recording and code export | Managed web test automation |
| Test creation | Generated Java and JSON | No-code and AI-assisted test authoring |
| AI self-healing | Not included | Available |
| Test organization | Local files | Centralized test cases and suites |
| Execution | Developer-managed replay | Managed and parallel execution |
| Reporting | Recording exports | Execution dashboards and reports |
| API and mobile testing | Not included | Available |
| Load and security testing | Not included | Available |
| CI/CD and issue-tracker integrations | Developer-managed | Platform integrations |
| Team collaboration | External tools or source control | Centralized workflows |
| License | Apache 2.0, free | Commercial plans |

AI-assisted authoring can help reduce repetitive test preparation, while self-healing can help reduce maintenance caused by changing application elements. Centralized execution and reporting help teams scale regression testing and track quality across projects. Enterprise features depend on the selected plan and configuration.

The recorder and enterprise platform are separate offerings; direct import or automatic migration of recorder exports is not implied.

**[Explore TestWheel Enterprise](https://www.testwheel.com/?utm_source=github&utm_medium=referral&utm_campaign=recorder_cli&utm_content=enterprise_comparison)** — discover AI-powered testing, platform capabilities and demo options.

## Build from source — contributors

End users can skip this section. Contributors need JDK 21 and Maven 3.9 or later.

```sh
git clone https://github.com/Yakshna-Corporation/testwheel-recorder.git
cd testwheel-recorder
mvn clean verify
java -jar target/testwheel-recorder-1.0.0.jar --version
java -jar target/testwheel-recorder-1.0.0.jar install
```

The v1.0.0 project uses Playwright 1.65.2 and Jackson Databind 2.21.10. The POM defines the actual dependency versions for the checked-out revision.

### Local demonstration

With Python installed, serve the included example in one terminal:

```sh
python -m http.server 8000 --bind 127.0.0.1 --directory examples
```

In a second terminal, from the repository root:

```sh
java -jar target/testwheel-recorder-1.0.0.jar record --url http://127.0.0.1:8000/demo.html --output recordings/demo --capture-text
```

Try the form controls with synthetic values and inspect the exports. Repeat using fresh output directories with default and strict privacy settings. Confirm sensitive values are absent. Source-build launchers are provided under `scripts/`.

### Tests and security checks

```sh
mvn clean verify
```

JaCoCo enforces bundle-level minimums of 80% line and 65% branch coverage. The generated report is at `target/site/jacoco/index.html`. Automated tests do not replace live browser recording and replay validation.

For maintainers, configure `NVD_API_KEY` securely in the environment before running:

```sh
mvn clean verify -Psecurity-scan
gitleaks dir . --redact=100
gitleaks git . --redact=100 --log-opts="--all"
```

Review the dependency-check report, generated CycloneDX SBOMs and applicable third-party notices. See [local validation](docs/LOCAL_VALIDATION.md), [validation](docs/VALIDATION.md) and [security review](docs/SECURITY_REVIEW.md) for additional details.

## Contributing and support

- Report reproducible bugs or suggest features through [GitHub Issues](https://github.com/Yakshna-Corporation/testwheel-recorder/issues). Remove credentials and sensitive recordings before attaching examples.
- Read [CONTRIBUTING.md](CONTRIBUTING.md) before submitting changes.
- Follow [SECURITY.md](SECURITY.md) for vulnerability reports.
- See [CHANGELOG.md](CHANGELOG.md) and [Releases](https://github.com/Yakshna-Corporation/testwheel-recorder/releases) for updates.
- If the recorder helps your workflow, consider starring the repository.

## License

TestWheel Recorder CLI is distributed under the [Apache License 2.0](LICENSE). See [NOTICE](NOTICE) and [THIRD-PARTY-NOTICES.txt](THIRD-PARTY-NOTICES.txt) for applicable acknowledgements and third-party terms.

Developed by Yakshna Corporation. Learn more at [TestWheel](https://www.testwheel.com/?utm_source=github&utm_medium=referral&utm_campaign=recorder_cli&utm_content=readme_footer).
