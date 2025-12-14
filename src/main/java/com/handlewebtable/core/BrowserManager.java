package com.handlewebtable.core;

import com.handlewebtable.models.Config;
import com.microsoft.playwright.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class BrowserManager {
    private final Config config;
    private final Logger log = LoggerFactory.getLogger(BrowserManager.class);

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    public BrowserManager(Config config) {
        this.config = config;
    }

    public Browser launchBrowser() {
        playwright = Playwright.create();

        String name = config.getBrowser().getName();
        boolean headless = config.getBrowser().isHeadless();
        int slowMo = config.getBrowser().getSlowMoMs();

        log.info("Launching browser: name={}, headless={}, slowMoMs={}", name, headless, slowMo);

        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setSlowMo(slowMo)
                .setArgs(Arrays.asList("--start-maximized"));

        switch (name.trim().toUpperCase()) {
            case "CHROMIUM":
                browser = playwright.chromium().launch(options);
                break;
            case "CHROME":
                browser = playwright.chromium().launch(options.setChannel("chrome"));
                break;
            case "MSEDGE":
                browser = playwright.chromium().launch(options.setChannel("msedge"));
                break;
            case "FIREFOX":
                browser = playwright.firefox().launch(options);
                break;
            case "WEBKIT":
                browser = playwright.webkit().launch(options);
                break;
            default:
                throw new IllegalStateException("Unexpected browser: " + name);
        }

        log.debug("Browser launched successfully");
        return browser;
    }

    public BrowserContext newContext() {
        if (browser == null) {
            launchBrowser();
        }

        Browser.NewContextOptions ctxOptions = new Browser.NewContextOptions();
        context = browser.newContext(ctxOptions);
        return context;
    }

    public Page newPage() {
        int pageTimeout = config.getTimeouts().getLoadMs();
        int locatorTimeout = config.getTimeouts().getLocatorMs();
        if (context == null) {
            newContext();
        }
        page = context.newPage();
        page.setDefaultNavigationTimeout(pageTimeout);
        page.setDefaultTimeout(locatorTimeout);
        return page;
    }

    public void navigate(Page page, String url) {
        if (page == null) {
            throw new IllegalStateException("Page is not initialized.");
        }
        log.info("Navigating to the site..");
        page.navigate(url);
    }

    public Page startAndNavigate() {
        log.info("Starting browser and navigating to page.");
        launchBrowser();
        newContext();
        newPage();
        navigate(page, config.getBaseUrl());
        return page;
    }

    public void close() {
        log.info("Closing Playwright resources");
        try { if (page != null) { page.close(); page = null; } } catch (Exception ignored) {}
        try { if (context != null) { context.close(); context = null; } } catch (Exception ignored) {}
        try { if (browser != null) { browser.close(); browser = null; } } catch (Exception ignored) {}
        try { if (playwright != null) { playwright.close(); playwright = null; } } catch (Exception ignored) {}
    }

}