package com.handlewebtable.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class Config {
    private final String baseUrl;
    private final BrowserConfig browser;
    private final TimeoutConfig timeouts;
    private final CsvConfig csv;
    private final LoggingConfig logging;

    @JsonCreator
    public Config(
            @JsonProperty(value = "baseUrl", required = true) String baseUrl,
            @JsonProperty(value = "browser", required = true) BrowserConfig browser,
            @JsonProperty(value = "timeouts", required = true) TimeoutConfig timeouts,
            @JsonProperty(value = "csv", required = true) CsvConfig csv,
            @JsonProperty(value = "logging", required = true) LoggingConfig logging
    ) {
        // Fail-fast validation (examples)
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("baseUrl is required and cannot be blank");
        }
        this.baseUrl = baseUrl;
        this.browser = browser;
        this.timeouts = timeouts;
        this.csv = csv;
        this.logging = logging;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public BrowserConfig getBrowser() {
        return browser;
    }

    public TimeoutConfig getTimeouts() {
        return timeouts;
    }

    public CsvConfig getCsv() {
        return csv;
    }

    public LoggingConfig getLogging() {
        return logging;
    }

    // --- Nested immutable value types ---

    public static final class BrowserConfig {
        private final String name;     // "chromium" | "firefox" | "webkit" | "chrome"
        private final boolean headless;
        private final int slowMoMs;

        @JsonCreator
        public BrowserConfig(
                @JsonProperty(value = "name", required = true) String name,
                @JsonProperty(value = "headless", required = true) boolean headless,
                @JsonProperty(value = "slowMoMs", required = true) int slowMoMs
        ) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("browser.name is required");
            }
            this.name = name;
            this.headless = headless;
            this.slowMoMs = slowMoMs < 0 ? 0 : slowMoMs;
        }

        public String getName() {
            return name;
        }

        public boolean isHeadless() {
            return headless;
        }

        public int getSlowMoMs() {
            return slowMoMs;
        }
    }

    public static final class TimeoutConfig {
        private final int loadMs;
        private final int locatorMs;

        @JsonCreator
        public TimeoutConfig(
                @JsonProperty(value = "loadMs", required = true) int loadMs,
                @JsonProperty(value = "locatorMs", required = true) int locatorMs
        ) {
            if (loadMs <= 0) throw new IllegalArgumentException("Page load timeout is invalid or null.");
            if (locatorMs <= 0) throw new IllegalArgumentException("Locator timeout is invalid or null.");
            this.loadMs = loadMs;
            this.locatorMs = locatorMs;
        }

        public int getLoadMs() {
            return loadMs;
        }

        public int getLocatorMs() {
            return locatorMs;
        }
    }

    public static final class CsvConfig {
        private final String outputDir;
        private final String filePrefix;

        @JsonCreator
        public CsvConfig(
                @JsonProperty(value = "outputDir", required = true) String outputDir,
                @JsonProperty(value = "filePrefix", required = true) String filePrefix
        ) {
            if (outputDir == null || outputDir.isBlank()) {
                throw new IllegalArgumentException("csv.outputDir is required");
            }
            if (filePrefix == null || filePrefix.isBlank()) {
                throw new IllegalArgumentException("csv.filePrefix is required");
            }
            this.outputDir = outputDir;
            this.filePrefix = filePrefix;
        }

        public String getOutputDir() {
            return outputDir;
        }


        public String getFilePrefix() {
            return filePrefix;
        }
    }

    public static final class LoggingConfig {
        private final Level level;

        public enum Level {TRACE, DEBUG, INFO, WARN, ERROR}

        @JsonCreator
        public LoggingConfig(@JsonProperty(value = "level", required = true) Level level) {
            this.level = level == null ? Level.INFO : level; // default example
        }

        public Level getLevel() {
            return level;
        }
    }
}

