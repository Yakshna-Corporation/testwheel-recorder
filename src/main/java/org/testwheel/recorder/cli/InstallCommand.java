package org.testwheel.recorder.cli;

/** Delegates to the official Playwright browser installer. */
public final class InstallCommand {
	@FunctionalInterface
	interface Installer {
		void run(String[] args) throws java.io.IOException, InterruptedException, java.net.URISyntaxException;
	}

	private final Installer installer;

	public InstallCommand() {
		this(com.microsoft.playwright.CLI::main);
	}

	InstallCommand(Installer installer) {
		this.installer = installer;
	}

	public void execute() throws java.io.IOException, InterruptedException, java.net.URISyntaxException {
		installer.run(new String[] { "install", "chromium" });
	}
}
