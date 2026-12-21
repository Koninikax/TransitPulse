package com.transitpulse.service;

import com.opencsv.CSVReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class GtfsParser {
    public record Row(Map<String, String> values) {
        public String get(String key) { return values.getOrDefault(key, ""); }
        public int integer(String key, int fallback) { try { return Integer.parseInt(get(key)); } catch (NumberFormatException e) { return fallback; } }
        public double decimal(String key) { try { return Double.parseDouble(get(key)); } catch (NumberFormatException e) { return 0; } }
        public LocalTime time(String key) { String v = get(key); if (v.isBlank()) return null; String[] p = v.split(":"); try { return LocalTime.of(Integer.parseInt(p[0]) % 24, Integer.parseInt(p[1]), p.length > 2 ? Integer.parseInt(p[2]) : 0); } catch (Exception e) { return null; } }
        public LocalDate date(String key) { String v = get(key); try { return LocalDate.parse(v); } catch (Exception e) { return null; } }
    }
    public Map<String, Row> read(InputStream input) throws Exception {
        Map<String, Row> rows = new HashMap<>();
        try (CSVReader reader = new CSVReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String[] headers = reader.readNext(); if (headers == null) return rows;
            String[] values;
            while ((values = reader.readNext()) != null) {
                Map<String, String> map = new HashMap<>();
                for (int i = 0; i < headers.length && i < values.length; i++) map.put(headers[i], values[i]);
                rows.put(map.getOrDefault("id", map.getOrDefault("trip_id", map.getOrDefault("route_id", map.getOrDefault("stop_id", String.valueOf(rows.size()))))), new Row(map));
            }
        }
        return rows;
    }
}
