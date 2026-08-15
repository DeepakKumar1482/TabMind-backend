package com.tabmind.backend.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

// Loads backend/.env (KEY=value per line) into the Spring Environment before
// beans are created, so ${GEMINI_API_KEY} etc. resolve in application.yml.
// Runs via the EnvironmentPostProcessor SPI (registered in
// META-INF/spring/org.springframework.boot.env.EnvironmentPostProcessor.imports)
// — a hand-rolled replacement for spring-dotenv, which registers itself via
// the legacy META-INF/spring.factories SpringApplicationRunListener hook and
// silently never fires on Spring Boot 4.1.
public class DotenvEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Path envFile = Path.of(".env");
        if (!Files.exists(envFile)) {
            return;
        }

        Map<String, Object> props = new LinkedHashMap<>();
        try {
            for (String line : Files.readAllLines(envFile)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int eq = trimmed.indexOf('=');
                if (eq < 0) {
                    continue;
                }
                String key = trimmed.substring(0, eq).trim();
                String value = trimmed.substring(eq + 1).trim();
                if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                if (!key.isEmpty()) {
                    props.put(key, value);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read .env file", e);
        }

        // addLast: real OS/deployment env vars (already in the environment
        // by this point) take precedence over the local .env file.
        environment.getPropertySources().addLast(new MapPropertySource("dotenv", props));
    }
}
