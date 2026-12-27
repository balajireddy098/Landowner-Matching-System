package com.landowner.backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.Map;

@RestController
public class HealthController {

    private final JdbcTemplate jdbc;

    public HealthController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/health")
    public Map<String, Object> health() {

        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM land_records",
            Integer.class
        );

        return Map.of(
            "status", "running",
            "database", "connected",
            "total_records", count
        );
    }
}