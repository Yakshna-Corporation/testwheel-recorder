# Validation and release checklist

- Run `mvn clean verify` on Java 21 and inspect `target/site/jacoco/index.html`. Coverage is not claimed to be 100%; the configured thresholds are 80% lines and 65% branches.
- Run the JAR help, version, and browser installation commands.
- Launch the local fixture using `python -m http.server 8000 --bind 127.0.0.1 --directory examples`, then record `http://127.0.0.1:8000/demo.html`.
- Exercise text (default redaction and opt-in), password masking, click, double click, check/uncheck, radio, select and keyboard. Test close-tab and Enter termination, navigation, Unicode, duplicate IDs and output collision.
- Set TW_TARGET_URL and required TW_INPUT variables; confirm exported Java compiles and replays against the fixture; inspect JSON and check no real passwords appear.
- Repeat on supported Windows/macOS/Linux desktop environments. CI currently runs build/unit tests and version smoke tests, not a real browser GUI recording.
- Obtain explicit management and IP/legal approval; confirm license, copyright holder and third-party notices before making public.
- Run dependency/SBOM, secret and source review; inspect the shaded JAR contents. Do not publish original ZIP or Git history. Enable GitHub secret scanning and dependency alerts where available.
- Create a new private repo first, commit only this project's reviewed source, verify workflows, then change visibility after approval. Create approved tag `v1.0.0`, configure protected public-release environment and manually dispatch Release after checks pass. Add repository website `https://testwheel.com` and relevant topics.

Validation results from the preparation environment are recorded in `LOCAL_VALIDATION.md`.
