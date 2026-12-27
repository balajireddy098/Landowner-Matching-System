package com.landowner.backend;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchingController {

    private final LandRecordRepository repository;
    private final MatchingService matchingService;

    public MatchingController(
            LandRecordRepository repository,
            MatchingService matchingService) {

        this.repository = repository;
        this.matchingService = matchingService;
    }

    @GetMapping("/compare")
    public MatchResult compare(
            @RequestParam("id1") String id1,
            @RequestParam("id2") String id2) {

        if (id1.equalsIgnoreCase(id2)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot compare a record with itself"
            );
        }

        LandRecord first = repository.findById(id1)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "First record not found"
            ));

        LandRecord second = repository.findById(id2)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Second record not found"
            ));

        return matchingService.compare(first, second);
    }

    @GetMapping("/search/{id}")
    public List<MatchCandidate> search(
            @PathVariable("id") String id) {

        LandRecord selected = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Record not found"
            ));

        return matchingService.findMatches(
            selected,
            repository.findUnreviewedRecords(selected.record_id())
        );
    }
}