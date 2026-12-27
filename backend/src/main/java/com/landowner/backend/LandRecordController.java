package com.landowner.backend;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/records")
public class LandRecordController {

    private final LandRecordRepository repository;
    private final NewRecordService newRecordService;

    public LandRecordController(
        LandRecordRepository repository,
        NewRecordService newRecordService) {

        this.repository = repository;
        this.newRecordService = newRecordService;
    }

    @GetMapping
    public List<LandRecord> getAllRecords() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<LandRecord> getRecord(
            @PathVariable("id") String id) {

        return repository.findById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() ->
                ResponseEntity.notFound().build()
            );
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createRecord(
            @Valid @RequestBody NewRecordRequest request) {

        return newRecordService.create(request);
    }
}