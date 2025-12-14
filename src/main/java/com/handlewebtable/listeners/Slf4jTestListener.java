package com.handlewebtable.listeners;

import com.handlewebtable.core.ConfigManager;
import com.handlewebtable.models.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener that:
 * - Reads YAML config via ConfigManager at suite start
 * - Wires SLF4J Simple logger level from config.logging.level
 * - Logs test start/stop and failures using SLF4J
 */
public class Slf4jTestListener implements ISuiteListener, ITestListener {
    private volatile boolean configured = false;
    private Logger log;

    // -------------- Suite lifecycle --------------
    @Override
    public void onStart(ISuite suite) {
        configureLoggingFromYamlIfNeeded();
        if (log != null) {
            log.info("Suite started: {}", suite.getName());
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        if (log != null) {
            log.info("Suite finished: {}", suite.getName());
        }
    }

    // -------------- Test lifecycle --------------
    @Override
    public void onStart(ITestContext context) {
        // Safety: ensure configured even if TestNG order varies
        configureLoggingFromYamlIfNeeded();
        if (log != null) {
            log.info("Test started: {}", context.getName());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        if (log != null) {
            log.info("Test finished: {}", context.getName());
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        if (log != null) {
            log.info("Case starting: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (log != null) {
            log.info("Case passed: {}.{} ({} ms)",
                    result.getTestClass().getName(), result.getMethod().getMethodName(),
                    result.getEndMillis() - result.getStartMillis());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (log != null) {
            Throwable t = result.getThrowable();
            String msg = t == null ? "(no exception message)" : t.getMessage();
            log.error("Case failed: {}.{} - {}", result.getTestClass().getName(), result.getMethod().getMethodName(), msg, t);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (log != null) {
            log.warn("Case skipped: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
        }
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        if (log != null) {
            log.warn("Case partial success: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
        }
    }

    // -------------- Helpers --------------
    private synchronized void configureLoggingFromYamlIfNeeded() {
        if (configured) return;

        // Read config from YAML
        Config config = new ConfigManager().load();
        String level = toSimpleLoggerLevel(config.getLogging().getLevel());

        // Configure SLF4J Simple via system properties BEFORE obtaining a logger
        System.setProperty("org.slf4j.simpleLogger.showDateTime", "true");
        System.setProperty("org.slf4j.simpleLogger.dateTimeFormat", "yyyy-MM-dd HH:mm:ss.SSS");
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", level);

        // Now create logger
        log = LoggerFactory.getLogger(Slf4jTestListener.class);
        log.info("Configured SLF4J Simple level from YAML: {}", level.toUpperCase());
        configured = true;
    }

    private static String toSimpleLoggerLevel(Config.LoggingConfig.Level lvl) {
        switch (lvl) {
            case TRACE: return "trace";
            case DEBUG: return "debug";
            case INFO:  return "info";
            case WARN:  return "warn";
            case ERROR: return "error";
            default:    return "info";
        }
    }
}
