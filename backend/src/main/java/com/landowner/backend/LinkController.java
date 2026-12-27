package com.landowner.backend;

import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.web.csrf.CsrfToken;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/links")
public class LinkController {

    private final LinkService linkService;
    private final JdbcTemplate jdbc;

    public LinkController(
            LinkService linkService,
            JdbcTemplate jdbc) {

        this.linkService = linkService;
        this.jdbc = jdbc;
    }

    @PostMapping("/approve")
    public Map<String, Object> approve(
            @RequestBody LinkRequest request,
            Principal principal) {

        return linkService.review(
            request, principal.getName(), true
        );
    }

    @PostMapping("/reject")
    public Map<String, Object> reject(
            @RequestBody LinkRequest request,
            Principal principal) {

        return linkService.review(
            request, principal.getName(), false
        );
    }

    @GetMapping
    public List<Map<String, Object>> getLinks() {

        return jdbc.queryForList(
            "SELECT * FROM record_links ORDER BY link_id"
        );
    }

    @GetMapping("/audit")
    public List<Map<String, Object>> getAuditLogs() {

        return jdbc.queryForList(
            "SELECT * FROM audit_logs ORDER BY audit_id"
        );
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }
}