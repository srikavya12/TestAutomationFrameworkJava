package com.handlewebtable.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class MarketDataPage extends BasePage  {
    private final Logger log = LoggerFactory.getLogger(MarketDataPage.class);

    private final String tableSelector   = "div.js-table-values>table";
    private final String headersSelector = tableSelector+">thead>tr>th";
    private final String rowsSelector    = tableSelector + ">tbody>tr.active";
    public MarketDataPage(Page page) {
        super(page);
    }


    public List<String> headers() {
        log.debug("Waiting for market data table to load..");
        page.waitForSelector(tableSelector);
        Locator headerCells = page.locator(headersSelector);
        int count = headerCells.count();
        List<String> headers = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            headers.add(formattedString(headerCells.nth(i).innerText()));
        }
        log.info("Detected table headers.");
        return headers;
    }


    public List<Hashtable<String, String>> extractColumnsToHashtables(List<String> desiredColumns) {
        log.info("Extracting column data");

        List<String> headerTexts = headers(); // assumes headers() returns normalized header list

        //Create a hashmap with the row data
        Map<String, Integer> indexByName = new LinkedHashMap<>();
        for (String desired : desiredColumns) {
            String desiredNorm = formattedString(desired);
            int idx = headerTexts.indexOf(desiredNorm);
            if (idx < 0) {
                log.error("Missing desired column: {}", desired);
                throw new IllegalStateException("Missing column: " + desired);
            }
            indexByName.put(desired, idx); // key: original desired name (for CSV header)
        }

        //Iterate table rows and build table containing only desired columns
        Locator rows = page.locator(rowsSelector);
        int rowCount = rows.count();
        log.info("Found active rows in table");
        List<Hashtable<String, String>> data = new ArrayList<>(rowCount);

        for (int r = 0; r < rowCount; r++) {
            Locator cells = rows.nth(r).locator("td");
            int cellCount = cells.count();
            if (cellCount == 0) continue;

            Hashtable<String, String> rowMap = new Hashtable<>();
            for (Map.Entry<String, Integer> e : indexByName.entrySet()) {
                String colName = e.getKey();
                int colIdx = e.getValue();
                String val = (colIdx < cellCount) ? formattedString(cells.nth(colIdx).innerText()) :"";
                rowMap.put(colName, val);
            }
            data.add(rowMap);
        }
        log.info("Extracted rows with selected columns");
        return data;
    }

    private String formattedString(String s) {
        if (s == null) return "";
        s = s.trim().replaceAll("\\s+", " ");
        // Remove anything in parentheses
        return s.replaceAll("\\(.*?\\)", "").trim();


    }
}