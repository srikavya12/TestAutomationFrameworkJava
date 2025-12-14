package com.handlewebtable.tests;

import com.handlewebtable.pages.MarketDataPage;
import com.handlewebtable.utilities.CSVWriter;
import com.microsoft.playwright.Locator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

public class MarketDataPageTests extends BaseTest {
    private static final Logger log = LoggerFactory.getLogger(MarketDataPageTests.class);



    @Test(description = "Launch, scrape selected columns from Market Data, and write them to CSV")
    public void scrapeAndExportMarketData() throws Exception {
        //Launch & navigate – already done in BaseTest.beforeMethod()

        log.info("Test started: scrapeAndExportMarketData");
        MarketDataPage marketDataPage = new MarketDataPage(page);

        List<String> columnsToExtract = Arrays.asList(
                "Low",
                "High",
                "Last",
                "Weight Avg."
        );

        // Extract rows as List<Hashtable<String, String>>
        List<Hashtable<String, String>> rows = marketDataPage.extractColumnsToHashtables(columnsToExtract);

        // Basic validations
        Assert.assertNotNull(rows, "Scraped rows should not be null.");
        Assert.assertFalse(rows.isEmpty(), "No rows scraped from market data table.");
        log.info("Scraped rows from market data table");

        //Write to CSV under target/market-data/ with a timestamped filename
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path outputDir = Paths.get("target", "market-data");
        Files.createDirectories(outputDir);
        Path outputCsv = outputDir.resolve("market_data_" + timestamp + ".csv");

        CSVWriter.write(outputCsv.toString(), columnsToExtract, rows);
        log.info("Market data exported to: {}", outputCsv.toAbsolutePath());

        // Optional: verify file creation
        Assert.assertTrue(Files.exists(outputCsv), "CSV file was not created.");
        Assert.assertTrue(Files.size(outputCsv) > 0, "CSV file is empty.");
        log.info("CSV file created successfully.");
    }

}