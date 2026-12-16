
package com.wecare.wecare_backend.controller;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {

        return Map.of(
            "status", "success",
            "message", "WeCare Backend is running!"
        );
    }

    @GetMapping("/api/health/db")
    public Map<String, String> databaseHealth() {

        String databaseName = jdbcTemplate.queryForObject(
            "SELECT DATABASE()",
            String.class
        );

        return Map.of(
            "status", "success",
            "database", databaseName,
            "message", "MySQL connected successfully!"
        );
    }
}
