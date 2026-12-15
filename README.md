# TestWheel Recorder CLI

A free local browser automation recorder from [TestWheel](https://testwheel.com), powered by Java and Playwright. Record basic interactions and export Playwright Java and structured JSON. No account, server, database or TestWheel telemetry is required.

**Release status:** 1.0.0 pre-release candidate, pending security, browser and licensing validation.

## Requirements

JDK 21+, Maven 3.9+, and Windows, macOS or Linux with a supported graphical Chromium environment. Playwright 1.65.2; Jackson Databind 2.21.10 (proposed pins, verify resolution and scan). Internet is needed for dependency/browser installation and remote target websites.

## Build and run

```sh
mvn clean verify
java -jar target/testwheel-recorder-1.0.0.jar --version
java -jar target/testwheel-recorder-1.0.0.jar install
java -jar target/testwheel-recorder-1.0.0.jar record --url https://example.com --output recordings/demo
```

Use a fresh private output directory. Press Enter to finish or close the original tab. Ctrl+C can lose data. On Linux follow [Playwright installation](https://playwright.dev/java/docs/intro) for OS dependencies. Sandbox must work; do not disable it. Windows launcher: `scripts\testwheel-recorder.cmd`; Linux/macOS: `sh scripts/testwheel-recorder.sh`.

## Options

| Option | Behavior |
|---|---|
| `--url` | Required HTTP(S) URL, no embedded credentials; not exported |
| `--output` | Directory, default output |
| `--format java/json/both` | Export format, default both |
| `--browser chromium` | Only Chromium supported |
| `--capture-text` | Opt in to ordinary text and dropdown values; known sensitive fields still omitted |
| `--strict-privacy` | Redact inputs/dropdowns and use standard-tag positional selectors only; cannot combine with capture-text |

Default mode omits URL, text and dropdown values. Normal selectors may disclose identifiers. Strict mode may skip unsupported elements and does not guarantee anonymity. Review generated files before sharing or replay. Browser events from a hostile website can be fabricated even with validation. Do not record production secrets. Browser/OS/driver logging and command-line arguments are outside export redaction. Use only authorized websites.

## Supported actions

Initial navigation, click/double-click, text fill, single dropdown selection, native checkbox/radio, Enter/Tab/Escape/arrow keys on supported elements. Basic ID/name selectors and positional CSS fallback. Unsupported: later address-bar navigation, frames, shadow DOM, new tabs, uploads/downloads, multi-select, hover, drag/drop, assertions and test management. Review duplicate keyboard/click steps and unstable positional locators. Limits: 10,000 steps, 100 events per fixed second, estimated 20 MiB cumulative accepted event data and two hours. Limits may cause partial recordings.

## Demo validation (Windows CMD)

Terminal 1:

```cmd
python -m http.server 8000 --bind 127.0.0.1 --directory examples
```

Terminal 2:

```cmd
java -jar target/testwheel-recorder-1.0.0.jar record --url http://127.0.0.1:8000/demo.html --output recordings/demo --capture-text
```

Enter synthetic values, select country, check/uncheck terms, select radio, click and double-click. Press Enter to export. Inspect both files. Password must not appear. Repeat in a fresh directory without capture flag and with `--strict-privacy`.

## Replay generated Java

Review the code before compiling. All recordings require `TW_TARGET_URL`; redacted inputs/dropdowns require `TW_INPUT_<sequence>` as indicated in generated Java. Example dummy values in Windows CMD (adjust sequence to your recording):

```cmd
set TW_TARGET_URL=http://127.0.0.1:8000/demo.html
set TW_INPUT_3=DummyPassword
javac -cp target/testwheel-recorder-1.0.0.jar recordings/demo/RecordedTest.java
java -cp "target/testwheel-recorder-1.0.0.jar;recordings/demo" RecordedTest
```

Linux/macOS use `export` and colon instead of semicolon in classpath. Use a secure local mechanism for genuine credentials; do not store them in shell history. JSON schemaVersion 1: NAVIGATE has null value, sensitive=true; use TW_TARGET_URL. Other redacted value actions use TW_INPUT_<sequence>. Examples are synthetic, not proof of live replay.

## Tests and coverage

```cmd
mvn clean test
mvn verify
start target\site\jacoco\index.html
```

JUnit/Mockito tests cover action mapping, event schema and redaction, selector validation, session consolidation and limits, CLI argument and export paths, browser lifecycle mocks, installers, filesystem protection and exporters. JaCoCo enforces an initial bundle-level 80% line and 65% branch minimum; these are configured targets, not measured results. No production class exclusions. Live browser recording and replay remain separate manual checks. See `docs/LOCAL_VALIDATION.md` and `docs/VALIDATION.md`.

## Security and publication

Set `NVD_API_KEY` in your environment (never commit it) and run:

```cmd
mvn clean verify -Psecurity-scan
mvn dependency:tree -Dverbose -DoutputFile=target/dependency-tree.txt
gitleaks dir . --redact
gitleaks git . --redact
```

Review `target/dependency-check-report.html`, `target/bom.json`, `target/bom.xml`, the dependency tree and JaCoCo report. OWASP fails on CVSS >=7 or scan errors. Separately review embedded browser/driver/Node dependencies and third-party licenses. Configure GitHub secret scanning, branch/tag protection, Dependabot, CodeQL, NVD_API_KEY and required reviewers for `public-release`. Release workflow is manual and requires an existing approved tag. See [security policy](SECURITY.md) and [security review](docs/SECURITY_REVIEW.md).

## License and contribution

Apache 2.0 is proposed, subject to company approval and third-party notice verification before distribution. See [CONTRIBUTING.md](CONTRIBUTING.md). For advanced automation visit [TestWheel](https://testwheel.com).
