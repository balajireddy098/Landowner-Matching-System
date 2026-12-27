package com.landowner.backend;

import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Map;

@Service
public class LinkService {

    private final JdbcTemplate jdbc;
    private final LandRecordRepository repository;
    private final MatchingService matchingService;

    public LinkService(
            JdbcTemplate jdbc,
            LandRecordRepository repository,
            MatchingService matchingService) {

        this.jdbc = jdbc;
        this.repository = repository;
        this.matchingService = matchingService;
    }

    @Transactional
    public Map<String, Object> review(
            LinkRequest request,
            String officer,
            boolean approved) {

        LandRecord first = repository
            .findById(request.record_id_1())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Record not found"
            ));

        LandRecord second = repository
            .findById(request.record_id_2())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Record not found"
            ));

        String id1 = first.record_id();
        String id2 = second.record_id();

        if (id1.equals(id2)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot link the same record"
            );
        }

        if (id1.compareTo(id2) > 0) {
            String temp = id1;
            id1 = id2;
            id2 = temp;
        }

        Integer existing = jdbc.queryForObject(
            "SELECT COUNT(*) FROM record_links "
            + "WHERE record_id_1 = ? AND record_id_2 = ?",
            Integer.class, id1, id2
        );

        if (existing > 0) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Records are already linked"
            );
        }

        MatchResult result =
            matchingService.compare(first, second);

        if (!result.probable_match()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Records are below the matching threshold"
            );
        }

        String action = approved ? "APPROVED" : "REJECTED";

        if (approved) {
            jdbc.update(
                "INSERT INTO record_links "
                + "(record_id_1, record_id_2, "
                + "match_score, approved_by) "
                + "VALUES (?, ?, ?, ?)",
                id1, id2, result.match_score(), officer
            );
        }

        jdbc.update(
            "INSERT INTO audit_logs "
            + "(record_id_1, record_id_2, action, officer_name) "
            + "VALUES (?, ?, ?, ?)",
            id1, id2, action, officer
        );

        return Map.of(
            "status", action,
            "record_id_1", id1,
            "record_id_2", id2,
            "match_score", result.match_score(),
            "officer", officer
        );
    }
}