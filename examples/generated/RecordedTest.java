import com.microsoft.playwright.*;

public class RecordedTest {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create();
             Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false).setChromiumSandbox(true));
             BrowserContext context = browser.newContext(new Browser.NewContextOptions().setAcceptDownloads(false))) {
            Page page = context.newPage();
            // REVIEW: confirm selector or provide omitted value.
            page.navigate(validatedUrl(requiredEnv("TW_TARGET_URL")));
            page.locator("#name").fill("a\"b\\c\n");
            // REVIEW: confirm selector or provide omitted value.
            page.locator("#password").fill(requiredEnv("TW_INPUT_3"));
            page.locator("#button").dblclick();
            page.locator("#country").selectOption("us");
            page.locator("#terms").check();
            page.locator("#terms").uncheck();
            page.locator("#name").press("Enter");
        }
    }
    private static String validatedUrl(String value) {
        java.net.URI uri = java.net.URI.create(value);
        if (value.length() > 8192 || uri.getHost() == null || uri.getRawUserInfo() != null || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) throw new IllegalArgumentException("Invalid HTTP(S) target URL");
        return value;
    }
    private static String requiredEnv(String key) {
        String value = System.getenv(key);
        if (value == null) throw new IllegalStateException("Missing environment variable: " + key);
        return value;
    }
}
