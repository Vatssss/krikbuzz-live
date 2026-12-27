package com.krikbuzz.match.summary;

import java.util.List;

public record InningsSummaryResponse(
        String matchId,
        int matchCycle,
        String status,
        List<InningsSummary> innings) {

    public record InningsSummary(
            int innings,
            String battingTeam,
            int runs,
            int wickets,
            long legalBalls,
            String overs,
            double runRate,
            List<String> highlights) {
    }
}
