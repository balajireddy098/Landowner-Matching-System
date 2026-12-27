package com.landowner.backend;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

@Service
public class MatchingService {

    private final RestClient client;

    public MatchingService(
            @Value("${matching.api.url}") String apiUrl) {

        this.client = RestClient.builder()
            .baseUrl(apiUrl)
            .build();
    }

    public MatchResult compare(
            LandRecord first, LandRecord second) {

        return client.post()
            .uri("/match")
            .body(Map.of(
                "record1", first,
                "record2", second
            ))
            .retrieve()
            .body(MatchResult.class);
    }

    public List<MatchCandidate> findMatches(
        LandRecord selected,
        List<LandRecord> records) {

        List<MatchCandidate> matches = new ArrayList<>();

        for (LandRecord candidate : records) {

            if (selected.record_id().equals(
                    candidate.record_id())) {
                continue;
            }

            MatchResult result = compare(selected, candidate);

            if (result.probable_match()) {
                matches.add(
                    new MatchCandidate(candidate, result)
                );
            }
        }

        matches.sort(
            Comparator.comparingDouble(
                (MatchCandidate candidate) ->
                    candidate.scores().match_score()
            ).reversed()
        );

        return matches;
    }
}