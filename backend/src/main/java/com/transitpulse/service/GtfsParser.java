package com.transitpulse.service;

import com.opencsv.CSVReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.springframework.stereotype.Service;

@Service
public class GtfsParser {
    public record Row(Map<String, String> values) {
        public String get(String key) { return values.getOrDefault(key, ""); }
        public int integer(String key, int fallback) { try { return Integer.parseInt(get(key)); } catch (NumberFormatException e) { return fallback; } }
        public double decimal(String key) { try { return Double.parseDouble(get(key)); } catch (NumberFormatException e) { return 0; } }
        public String time(String key) { return get(key); }
        public LocalDate gtfsDate(String key) {
            String value = get(key);
            try { return LocalDate.of(Integer.parseInt(value.substring(0, 4)), Integer.parseInt(value.substring(4, 6)), Integer.parseInt(value.substring(6, 8))); }
            catch (Exception e) { return null; }
        }
    }

    public List<Row> read(InputStream input) throws Exception {
        List<Row> rows = new ArrayList<>();
        forEachRow(input, rows::add);
        return rows;
    }

    public void forEachRow(InputStream input, Consumer<Row> consumer) throws Exception {
        try (CSVReader reader = new CSVReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String[] headers = reader.readNext();
            if (headers == null) return;
            String[] values;
            while ((values = reader.readNext()) != null) {
                Map<String, String> map = new HashMap<>();
                for (int i = 0; i < headers.length && i < values.length; i++) map.put(headers[i], values[i]);
                consumer.accept(new Row(map));
            }
        }
    }
}
