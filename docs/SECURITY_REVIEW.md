# Security review and release evidence

| Finding | Implementation | Remaining verification |
|---|---|---|
| SEC-001 | Sandbox enabled in recorder and generated scripts | Live sandbox on supported OS |
| SEC-002 | Main-frame/page checks, strict schema, selector allowlist, rate limit | Website can still forge valid events; review required |
| SEC-003 | URL omitted, strict positional mode | Inspect exports; no guarantee of anonymization |
| SEC-004 | Dropdown redacted unless capture opted in | Live demo |
| SEC-005 | Context rejects accepted downloads | Live demo |
| SEC-006 | Exclusive create, POSIX 0600/0700 for new output, symlink checks | Windows directory ACL review; existing directories unchanged |
| SEC-007 | 100 events/sec fixed window, 10k steps, 20 MiB estimated cumulative data, 2h duration, field limits | Driver deserialization occurs first; not a hard process memory limit |
| SEC-008 | Actions pinned to upstream full commit SHAs | GitHub workflow runs and repository rules |
| SEC-009 | OWASP scan at CVSS >=7, fail on error; dependency review | Actual report required; nested driver/browser dependencies separately |
| SEC-010 | SBOM and checksum release assets, manual protected environment | Gitleaks, license inventory, approval and signed/reviewed release tag |

No formal compliance standard was specified. These are security controls, not a compliance certification. Scan all dependencies including build plugins, test dependencies and embedded Playwright driver/Node/Chromium components. Review medium/low issues and document exceptions; do not suppress without rationale.

References: https://dependency-check.github.io/DependencyCheck/dependency-check-maven/check-mojo.html ; https://github.com/microsoft/playwright-java/releases/tag/v1.65.2 ; https://github.com/CycloneDX/cyclonedx-maven-plugin .

Before enabling releases configure the GitHub `public-release` environment with required reviewers, restrict tag creation to maintainers, require successful checks on main, and approve the exact tag commit. Enable dependency graph, Dependabot alerts, secret scanning/push protection and private reporting. Run Gitleaks on both worktree and new Git history. Do not copy original enterprise history. Review fat JAR third-party notices and browser/driver license inventory; company approval of Apache 2.0 is pending.
