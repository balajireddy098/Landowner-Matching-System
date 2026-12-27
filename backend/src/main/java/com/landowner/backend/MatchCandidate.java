package com.landowner.backend;

public record MatchCandidate(
    LandRecord record,
    MatchResult scores
) {}