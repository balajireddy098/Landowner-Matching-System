package com.landowner.backend;

public record MatchResult(
    double name_score,
    double sound_score,
    double father_score,
    double village_score,
    double match_score,
    boolean probable_match
) {}