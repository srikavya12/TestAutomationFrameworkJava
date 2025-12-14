package com.handlewebtable.tests;

import com.handlewebtable.core.ConfigManager;
import com.handlewebtable.core.BrowserManager;
import com.handlewebtable.models.Config;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import org.testng.annotations.*;

public class BaseTest {
    protected Config config;
    protected BrowserManager browserManager;

    protected BrowserContext context;
    protected Page page;

    @BeforeClass(alwaysRun = true)
    public void beforeClass() {
        ConfigManager cm = new ConfigManager();
        config = cm.load();
        browserManager = new BrowserManager(config);
        browserManager.launchBrowser(); // keep browser/Playwright alive across suite
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeMethod() {
        context = browserManager.newContext(); // fresh per test
        page = browserManager.newPage();
        browserManager.navigate(page, config.getBaseUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void afterMethod() {
        // Close per-test context (auto-closes pages)
        try { if (context != null) context.close(); } catch (Exception ignored) {}
        context = null;
        page = null;
    }

    @AfterClass(alwaysRun = true)
    public void afterClass() {
        // Close browser & Playwright once
        if (browserManager != null) {
            browserManager.close();
        }
    }
}