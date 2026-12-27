package com.landowner.backend;

public record LandRecord(
    String record_id,
    String owner_name,
    String father_name,
    String village
) {}