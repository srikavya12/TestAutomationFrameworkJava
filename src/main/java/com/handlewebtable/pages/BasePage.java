package com.handlewebtable.pages;

import com.microsoft.playwright.Page;

/**
 * Abstract base class for all page objects.
 * Provides shared page reference handling and staleness checks.
 */
public abstract class BasePage {
    protected Page page;

    protected BasePage(Page page) {
        this.page = page;
    }

    /**
     * Fail fast if the page is null or closed.
     */
    protected void assertPageActive() {
        if (page == null) {
            throw new IllegalStateException("Page is null. Ensure BaseTest created a Page and passed it in.");
        }
        if (page.isClosed()) {
            throw new IllegalStateException("Page is closed/stale. Recreate the Page and call setPage(newPage).");
        }
    }

    /**
     * Safe accessor for derived classes.
     */
    protected Page page() {
        assertPageActive();
        return page;
    }

    /**
     * Refresh the page reference if a new Page was created mid-test.
     */
    public void setPage(Page newPage) {
        this.page = newPage;
    }
}
