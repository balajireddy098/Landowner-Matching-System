package com.landowner.backend;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClientException;
import java.util.List;
import java.util.Map;

@Service
public class NewRecordService {

    private final LandRecordRepository repository;
    private final MatchingService matchingService;

    public NewRecordService(
            LandRecordRepository repository,
            MatchingService matchingService) {

        this.repository = repository;
        this.matchingService = matchingService;
    }

    public synchronized ResponseEntity<Map<String, Object>> create(
            NewRecordRequest request) {

        String id = request.record_id().trim();

        if (repository.findById(id).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Record ID already exists"
            );
        }

        LandRecord record = new LandRecord(
            id,
            request.owner_name().trim(),
            request.father_name().trim(),
            request.village().trim()
        );

        List<MatchCandidate> matches;

        try {
            matches = matchingService.findMatches(
                record,
                repository.findAll()
            );
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Matching service unavailable"
            );
        }

        if (!matches.isEmpty()) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of(
                    "status", "REVIEW_REQUIRED",
                    "message", "Probable matches found",
                    "candidates", matches
                ));
        }

        repository.save(record);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of(
                "status", "CREATED",
                "record", record
            ));
    }
}