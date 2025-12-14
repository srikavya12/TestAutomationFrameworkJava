package com.handlewebtable.core;


import com.handlewebtable.models.Config;
import com.handlewebtable.models.Config.BrowserConfig;
import com.handlewebtable.models.Config.CsvConfig;
import com.handlewebtable.models.Config.LoggingConfig;
import com.handlewebtable.models.Config.LoggingConfig.Level;
import com.handlewebtable.models.Config.TimeoutConfig;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads YAML config from the path .
 * Applies system property overrides (if provided) i.e. maven command parameters and ensures output directory exists.
 */
public final class ConfigManager {

    private static final String DEFAULT_RESOURCE_PATH = "config/envsettings.yml";
    private Config config;

    /**Load, override, validate, and return the Config.**/
    public Config load() {
        if (config != null) return config;

        Config base = readYaml(DEFAULT_RESOURCE_PATH); //This is the cached config that is available during runtime
        Config overridden = applySystemOverrides(base); //Apply any mvn command overrides Ex:- -Dbrowser.name=chrome
        ensureOutputDir(overridden.getCsv().getOutputDir());
        config = overridden;
        return config;
    }

    // ---------------- YAML reading ----------------

    private Config readYaml(String resourcePath) {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        try (InputStream input = cl.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("Config resource not found on classpath: " + resourcePath);
            }
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory())
                    // Catch typos in YAML keys early:
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true)
                    // Allow case-insensitive enums (INFO, info, Info):
                    .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS);

            return mapper.readValue(input, Config.class);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read YAML config: " + resourcePath, e);
        }
    }

    // ---------------- System properties overrides/Maven params ----------------
    // These follow the flat key names you’ve been using, e.g.:
    // -Dbrowser.name=chrome
    // -Dbrowser.headless=true
    // -Dbrowser.slowMoMs=50
    // -Dtimeouts.loadMs=45000
    // -Dtimeouts.locatorMs=15000
    // -Dcsv.outputDir=./target/exports
    // -Dcsv.filePrefix=my_table
    // -Dlogging.level=DEBUG
    // -DbaseUrl=https://example

    private Config applySystemOverrides(Config original) {
        // Read overrides (null if not present)
        String baseUrlOvr = property("baseUrl");

        String browserNameOvr = property("browser.name");
        String browserHeadlessOvr = property("browser.headless");
        String browserSlowMoOvr = property("browser.slowMoMs");

        String loadMsOvr = property("timeouts.loadMs");
        String locatorMsOvr = property("timeouts.locatorMs");

        String csvOutDirOvr = property("csv.outputDir");
        String csvFilePrefixOvr = property("csv.filePrefix");

        String loggingLevelOvr = property("logging.level");

        // Start with the existing nested values
        String baseUrl = baseUrlOvr != null ? baseUrlOvr : original.getBaseUrl();

        // --- Browser ---
        String name = browserNameOvr != null ? browserNameOvr : original.getBrowser().getName();
        boolean headless = browserHeadlessOvr != null
                ? Boolean.parseBoolean(browserHeadlessOvr)
                : original.getBrowser().isHeadless();
        int slowMoMs = browserSlowMoOvr != null
                ? safeParseInt(browserSlowMoOvr, original.getBrowser().getSlowMoMs(), "browser.slowMoMs")
                : original.getBrowser().getSlowMoMs();

        BrowserConfig browser = new BrowserConfig(name, headless, slowMoMs);

        // --- Timeouts ---
        int loadMs = loadMsOvr != null
                ? safeParseInt(loadMsOvr, original.getTimeouts().getLoadMs(), "timeouts.loadMs")
                : original.getTimeouts().getLoadMs();
        int locatorMs = locatorMsOvr != null
                ? safeParseInt(locatorMsOvr, original.getTimeouts().getLocatorMs(), "timeouts.locatorMs")
                : original.getTimeouts().getLocatorMs();

        TimeoutConfig timeouts = new TimeoutConfig(loadMs, locatorMs);

        // --- CSV ---
        String outputDir = csvOutDirOvr != null ? csvOutDirOvr : original.getCsv().getOutputDir();
        String filePrefix = csvFilePrefixOvr != null ? csvFilePrefixOvr : original.getCsv().getFilePrefix();

        CsvConfig csv = new CsvConfig(outputDir, filePrefix);

        // --- Logging ---
        Level level = loggingLevelOvr != null
                ? parseLevel(loggingLevelOvr, original.getLogging().getLevel())
                : original.getLogging().getLevel();

        LoggingConfig logging = new LoggingConfig(level);

        // Construct the final immutable Config (constructor will validate)
        return new Config(baseUrl, browser, timeouts, csv, logging);
    }

    private String property(String key) {
        String v = System.getProperty(key);
        return (v != null && !v.isBlank()) ? v : null;
    }

    private int safeParseInt(String raw, int fallback, String key) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException nfe) {
            throw new IllegalArgumentException("Invalid integer for " + key + ": " + raw, nfe);
        }
    }

    private Level parseLevel(String raw, Level fallback) {
        try {
            return Level.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException iae) {
            throw new IllegalArgumentException("Invalid logging.level: " + raw +
                    ". Allowed: TRACE | DEBUG | INFO | WARN | ERROR", iae);
        }
    }

    // ---------------- Filesystem helpers ----------------

    private void ensureOutputDir(String dir) {
        try {
            Path p = Path.of(dir);
            if (!Files.exists(p)) Files.createDirectories(p);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to ensure csv.outputDir exists: " + dir, e);
        }
    }
}
