# TestWheel Recorder CLI

[![Release](https://img.shields.io/github/v/release/Yakshna-Corporation/testwheel-recorder)](https://github.com/Yakshna-Corporation/testwheel-recorder/releases/latest)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://adoptium.net/)
[![Playwright](https://img.shields.io/badge/Playwright-1.65.2-green)](https://playwright.dev/java/)

**Free, open-source browser automation recording with Java and Playwright.**

Capture browser interactions locally and generate Playwright Java scripts and structured JSON. TestWheel Recorder CLI is designed for developers, QA engineers and automation professionals who want a lightweight starting point for web automation without a TestWheel account or server.

**[Download latest release](https://github.com/Yakshna-Corporation/testwheel-recorder/releases/latest)** | **[Explore TestWheel Enterprise](https://www.testwheel.com/?utm_source=github&utm_medium=referral&utm_campaign=recorder_cli)**

## Quick start — no Maven required

The first official release is **v1.0.0**. These examples use that version and the included `examples/demo.html` fixture. For newer releases, use the corresponding JAR and demo version.

### 1. Install Java and download the recorder

Install [JDK 21](https://adoptium.net/) (not just a JRE, because replay compilation requires `javac`). Verify that both commands are available:

```sh
java -version
javac -version
```

Download `testwheel-recorder-1.0.0.jar` and its `.sha256` file from the [v1.0.0 release](https://github.com/Yakshna-Corporation/testwheel-recorder/releases/tag/v1.0.0). Keep them in a dedicated local directory, for example `D:\\TestWheelRecorder` on Windows or `~/testwheel-recorder` on Linux/macOS. Open a terminal in that directory.

Verify the downloaded JAR before running it:

**Windows CMD**

```cmd
certutil -hashfile testwheel-recorder-1.0.0.jar SHA256
type testwheel-recorder-1.0.0.jar.sha256
```

Compare the two hashes (letter case does not matter).

**Linux**

```sh
sha256sum -c testwheel-recorder-1.0.0.jar.sha256
```

**macOS**

```sh
shasum -a 256 -c testwheel-recorder-1.0.0.jar.sha256
```

### 2. Install Chromium

```sh
java -jar testwheel-recorder-1.0.0.jar --version
java -jar testwheel-recorder-1.0.0.jar --help
java -jar testwheel-recorder-1.0.0.jar install
```

The install command prepares the Playwright browser required for recording and replay. Internet access is needed for the initial installation. A graphical desktop is required for interactive recording. On Linux, follow the [Playwright installation guide](https://playwright.dev/java/docs/intro) for OS dependencies. Keep Chromium sandboxing enabled.

### 3. Set up the included demo page

The repository includes a local HTML fixture with text fields, a password field, a country dropdown, checkbox, radio buttons and click/double-click buttons. It does not require a backend, database or TestWheel account.

Download [demo.html from the v1.0.0 source](https://raw.githubusercontent.com/Yakshna-Corporation/testwheel-recorder/v1.0.0/examples/demo.html) (save the raw file, not the GitHub page) into an `examples` folder beside the JAR. Alternatively, extract the source ZIP from the release and copy its `examples/demo.html`.

Your directory should look like:

```text
TestWheelRecorder/
  testwheel-recorder-1.0.0.jar
  testwheel-recorder-1.0.0.jar.sha256
  examples/
    demo.html
```

Install Python 3 if needed. Open **Terminal 1** in `TestWheelRecorder` and start the local server:

```sh
python -m http.server 8000 --bind 127.0.0.1 --directory examples
```

On systems where Python 3 is named `python3`, substitute `python3` for `python`. Keep this terminal running throughout recording and replay. Open `http://127.0.0.1:8000/demo.html` in a browser to verify the page loads.

### 4. Record a complete demo session

Open **Terminal 2** in the same directory:

```sh
java -jar testwheel-recorder-1.0.0.jar record --url http://127.0.0.1:8000/demo.html --output recordings/demo --format both --capture-text
```

The recorder opens Chromium. Perform these sample actions using synthetic data:

| Step | Browser interaction | Sample value |
|---|---|---|
| 1 | Enter Name | Demo User |
| 2 | Enter Password | DummyPassword |
| 3 | Select Country | USA (value `us`) |
| 4 | Check Terms | Checked |
| 5 | Select Premium | Premium radio button |
| 6 | Click Submit | Page displays `Submitted` |
| 7 | Double-click Double click | Page displays `Double clicked` |

Return to Terminal 2 and press **Enter** to finish recording, or close the original tab. Ctrl+C may lose recorded data. The recorder may emit more than one event per interaction; actual sequence numbers depend on what was recorded.

`--capture-text` is used only for this synthetic example so ordinary values can be replayed conveniently. Recognized sensitive fields such as the password remain redacted. Omit the flag for normal privacy-preserving recording.

### 5. Locate and save the exports

`--output recordings/demo` is relative to the current working directory. The default format is `both`, so the recorder writes Java and JSON exports there. Use the terminal output and directory listing to identify the generated JSON filename.

```text
TestWheelRecorder/
  testwheel-recorder-1.0.0.jar
  examples/demo.html
  recordings/
    demo/
      RecordedTest.java
      (generated JSON export)
```

Windows CMD: `dir recordings\\demo`

Linux/macOS: `ls -l recordings/demo`

Open the Java and JSON files in a text editor. Confirm that the ordinary sample name and country are present when capture is enabled and the password is absent. Inspect selectors and steps before execution. Keep exports private; do not commit sensitive recordings to source control.

Use a fresh destination for each new session. The recorder does not require a separate save command: finish the recording normally to export.

Continue to [Compile, execute and rerun the generated Java](#compile-execute-and-rerun-the-generated-java) to replay this exact demo.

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

## Compile, execute and rerun the generated Java

The generated `RecordedTest.java` is a standalone Playwright Java program, not a compiled class or a JUnit test suite. The released recorder JAR supplies the Playwright dependencies on the classpath, so a Maven project is not required for this example.

### 1. Review the generated source and supply runtime data

Keep the demo HTTP server running. Open `recordings/demo/RecordedTest.java` and identify the required environment variables.

| Variable | Purpose |
|---|---|
| `TW_TARGET_URL` | Initial URL; required even with `--capture-text` |
| `TW_INPUT_<sequence>` | Value for a redacted input or dropdown action; use the exact variable name from the generated Java |

For the demo, use `http://127.0.0.1:8000/demo.html` as the target URL. For the redacted password use a synthetic value such as `DummyPassword`.

**Example only:** if the generated source requests `TW_INPUT_3`, set that variable. If it requests `TW_INPUT_5` instead, use `TW_INPUT_5`. Never assume that every recording has the same sequence numbers. Without `--capture-text`, supply ordinary text and dropdown values as well, using the generated variable names (for example `Demo User` and `us`).

### 2. Compile the generated Java program

From Terminal 2 in the directory containing the released JAR:

```sh
javac -cp testwheel-recorder-1.0.0.jar recordings/demo/RecordedTest.java
```

This creates `RecordedTest.class` beside the Java file (assuming the generated source retains its default class and package layout). Compilation must be repeated whenever you modify the Java source or generate a replacement.

### 3. Execute the recorded scenario

**Windows CMD**

```cmd
set "TW_TARGET_URL=http://127.0.0.1:8000/demo.html"
set "TW_INPUT_3=DummyPassword"
java -cp "testwheel-recorder-1.0.0.jar;recordings/demo" RecordedTest
```

**Linux/macOS**

```sh
export TW_TARGET_URL=http://127.0.0.1:8000/demo.html
export TW_INPUT_3=DummyPassword
java -cp "testwheel-recorder-1.0.0.jar:recordings/demo" RecordedTest
```

Adjust the example `TW_INPUT_3` to the actual variable in your generated source before running. Set every other required input variable in the same terminal. On Windows the classpath separator is `;`; on Linux/macOS it is `:`.

The program should replay the captured actions against the running demo page if its recorded selectors and supplied data are valid. The fixture updates the result text on Submit and Double click. These are manual expected outcomes, not assertions automatically added by the recorder.

### 4. Rerun an existing recording

To replay the same scenario again, leave the server running, keep the required environment variables set, and execute the same `java -cp` command from step 3. There is no need to record or compile again unless the Java source changes.

To test different data, change the corresponding runtime variables for redacted values. Values captured directly in Java with `--capture-text` must be edited in the generated source (or recorded again), then recompiled. Review the generated code before changing the target URL; locators must match the target page.

To record a new scenario, choose a new output directory, for example:

```sh
java -jar testwheel-recorder-1.0.0.jar record --url http://127.0.0.1:8000/demo.html --output recordings/demo-run-2 --format both
```

### 5. Add assertions when needed

The CLI captures actions, not expected results. Developers can extend generated Playwright Java code with assertions or integrate it into their own JUnit/Maven project. For example, after the Submit action, using the generated page variable (here assumed to be `page`):

```java
com.microsoft.playwright.assertions.PlaywrightAssertions
    .assertThat(page.locator("#result")).hasText("Submitted");
```

Insert this before the next action changes the result. This is an optional manual enhancement, not generated behavior.

## Understand and use the JSON export

JSON is a structured representation of recorded browser actions for inspection, analysis or integration with your own automation tooling. It is not Java source or a compiled test.

### Export JSON independently

```sh
java -jar testwheel-recorder-1.0.0.jar record --url http://127.0.0.1:8000/demo.html --output recordings/json-demo --format json
```

For Java only, use `--format java` with a different output directory. For both, use `--format both`.

### Understand recorded data

The v1.0.0 JSON export uses schema version 1. Inspect the actual generated file to see its complete structure and action names. The initial `NAVIGATE` action has a null value and `sensitive=true`; use `TW_TARGET_URL` when replaying the generated Java. Other redacted value actions require runtime data associated with their sequence numbers (`TW_INPUT_<sequence>` in Java). Ordinary captured values may be present if `--capture-text` was enabled.

The following is a conceptual mapping for the included demo, not a literal JSON schema or a guaranteed event sequence:

| Recorded interaction | Locator example | Data needed for replay |
|---|---|---|
| Initial navigation | None | Demo URL supplied separately |
| Name entry | `#name` | Captured name or runtime value |
| Password entry | `#password` | Redacted; supply synthetic password |
| Country selection | `#country` | Option value `us` or `in` |
| Terms checkbox | `#terms` | Recorded checkbox action |
| Premium radio | `#premium` | Recorded radio action |
| Submit / double-click | `#submit` / `#double` | Corresponding recorded action |

Actual selectors depend on recording mode and locator generation.

### Inspect JSON locally

Open the generated JSON in your preferred editor, or use Python 3 to pretty-print it:

```sh
python -m json.tool recordings/json-demo/<actual-json-filename>
```

Replace `<actual-json-filename>` with the actual file name (do not type the angle brackets). A successful parse confirms valid JSON syntax, not that every action can be replayed.

### Can I execute or rerun the JSON directly?

The documented v1.0.0 CLI provides recording and export, not a built-in JSON playback command. To rerun a recording, export both formats and execute the generated Java using the instructions above.

If you want to consume JSON in your own application, implement a reader for the actual versioned schema, validate each action and selector, supply missing values securely, and map supported actions to the relevant Playwright APIs. Reject unknown actions and untrusted target URLs rather than executing arbitrary code. This is a custom integration, not an included JSON runner or a supported direct import into TestWheel Enterprise.

## Troubleshooting

| Problem | What to check |
|---|---|
| `java` or `javac` not recognized | Install JDK 21 and configure PATH; reopen the terminal. |
| Cannot access JAR | Run from the download directory or supply its full path. |
| Chromium executable missing | Run the recorder `install` command with the same user account. |
| Demo URL unavailable | Keep Terminal 1 running and check port 8000 and `examples/demo.html`. |
| No output files | Finish normally with Enter; inspect the terminal and chosen output directory. |
| Class not found / missing Playwright classes | Compile first and include both the JAR and output directory on the runtime classpath. |
| Missing runtime value | Set the exact `TW_TARGET_URL` or `TW_INPUT_<sequence>` requested in generated Java. |
| Replay times out | Inspect the actual page state, recorded selectors and input values; positional selectors may be unstable. |
| JSON cannot be run using `java -jar` | JSON is data, not an executable. Replay the generated Java instead. |

Stop the local Python server with Ctrl+C when finished. Remove synthetic environment variables if desired (`set "TW_INPUT_3="` in CMD or `unset TW_INPUT_3` on Linux/macOS; adjust to your actual variables).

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
