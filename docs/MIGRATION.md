# Migration from TestWheel platform

Source reviewed: original recorder agent POM; PlaywrightRecorderAgentService; BrowserInstallationService; recorder.js; RawRecordedEventDTO; RecordedActionDTO; RecorderActionMapper; RecorderEventType; and module inventory.

| Original | Standalone replacement |
|---|---|
| Parent POM and common module | independent POM |
| PlaywrightRecorderAgentService | BrowserManager + RecorderEngine; retained exposed binding, init script and 250 ms Playwright event pump |
| AgentRecorderSession | RecordingSession (single local session) |
| RecorderActionMapper | ActionProcessor (reduced event vocabulary) |
| RawRecordedEventDTO / RecordedActionDTO | validated map and RecordedAction record |
| recorder.js | reduced capture script; reused CSS escaping and uniqueness helper, adapted binding/weak-map/event patterns |
| BrowserInstallationService | InstallCommand delegates to official Playwright CLI |
| RecorderAgentTransport, WebSocket client, pairing, agent server | removed; console and in-memory collection |
| Server action metadata | independent ActionType and LocatorType |
| Existing enterprise code generation | new JavaCodeExporter and JsonExporter |

No server source, proprietary advanced locator algorithms, certificates, runtime images, credentials, target artifacts or environment profiles are copied into the public project. Java 21 replaces the original parent compiler settings. The hardened candidate upgrades the original Playwright 1.62.0/Jackson 2.21.8 pins to 1.65.2/2.21.10; clean dependency resolution remains pending. A small JDK-only argument parser replaces the earlier proposed Picocli dependency to minimize dependencies; console output uses JDK streams, no SLF4J/Logback dependency. Tests use JUnit and test-scoped Mockito for browser lifecycle mocks.

The standalone capture script intentionally changes delayed click handling to immediate clicks, with Java-side double-click consolidation, and reduces the original input/clear/append variants to final FILL events. It accepts only events from the original main frame. It is a selective adaptation, not a wholesale copy.
