package com.transitpulse.config;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {
    private static final Pattern PATTERN = Pattern.compile("postgres(?:ql)?://([^:/]+):([^@]+)@([^:/]+)(?::(\\d+))?/([^?]+)");

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String databaseUrl = environment.getProperty("DATABASE_URL");
        if (databaseUrl == null || environment.containsProperty("DB_URL")) return;
        Matcher m = PATTERN.matcher(databaseUrl);
        if (!m.matches()) return;
        try {
            Map<String, Object> props = new HashMap<>();
            props.put("DB_URL", "jdbc:postgresql://" + m.group(3) + ":" + (m.group(4) == null ? "5432" : m.group(4)) + "/" + m.group(5));
            props.put("DB_USERNAME", URLDecoder.decode(m.group(1), StandardCharsets.UTF_8));
            props.put("DB_PASSWORD", URLDecoder.decode(m.group(2), StandardCharsets.UTF_8));
            environment.getPropertySources().addFirst(new MapPropertySource("databaseUrl", props));
        } catch (Exception ignored) {
        }
    }
}
