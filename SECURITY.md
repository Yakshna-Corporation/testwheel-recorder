# Security policy

## Supported version

Only the current approved public release is supported. This repository is a pre-release candidate until publication approval and release checks are complete.

## Reporting

Use GitHub private vulnerability reporting (enable it before publication). Do not post secrets, real recordings or exploit details in public issues. Include version, reproduction with synthetic data and impact. If private reporting is unavailable, contact the maintainers through https://testwheel.com.

## Security boundary

The recorder runs locally in a fresh Chromium context with sandbox requested and download acceptance disabled. It does not send recordings to TestWheel or persist authentication state. The target website is not trusted: it can access the exposed binding, fabricate valid events, manipulate DOM and trigger navigation. Schema, rate, size and page/frame checks reduce impact but cannot authenticate the origin of user actions or prevent all driver-level resource exhaustion. Never automatically replay an unreviewed recording. Use authorized test sites and synthetic data, a nonprivileged OS account, and a private workspace. Do not disable sandboxing to work around startup failures.

Initial URL is always omitted from export. Text and dropdown values are omitted by default. Opt-in capture is heuristic: mislabeled sensitive fields may escape detection. Standard locators can contain private identifiers; strict privacy restricts locators to positional selectors with standard tag names, but page structure and actions themselves may disclose information. No mode guarantees anonymity. Browser/OS/driver logs, process arguments and target network traffic are outside export redaction. Do not pass secret-bearing URLs on the command line. Generated files have owner-only POSIX permissions on creation where supported; on Windows they inherit directory ACLs. Use a directory owned and controlled by the current user; symlink checks are not a defense against concurrent hostile filesystem modification.

## Release controls

Require successful tests, coverage, vulnerability scan, SBOM, independent secret scan, manual review of driver/Chromium and third-party notices, and company approval. Set an NVD_API_KEY repository secret, enable GitHub security features, restrict tags and configure required reviewers for the public-release environment. The automated release gate is not certification of compliance.
