package com.krikbuzz.match.summary;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.krikbuzz.match.entity.Ball;
import com.krikbuzz.match.entity.Match;
import com.krikbuzz.match.service.MatchService;

@Service
public class InningsSummaryService {

    private final MatchService matchService;

    public InningsSummaryService(MatchService matchService) {
        this.matchService = matchService;
    }

    public InningsSummaryResponse getSummary(String matchId) {
        Match match = matchService.getMatch(matchId);
        List<Ball> allBalls = matchService.getAllBalls(matchId);
        int cycle = allBalls.stream()
                .map(Ball::getMatchCycle)
                .filter(value -> value != null)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(1);

        List<Ball> current = allBalls.stream()
                .filter(ball -> ball.getMatchCycle() != null && ball.getMatchCycle() == cycle)
                .toList();

        List<InningsSummaryResponse.InningsSummary> innings = new ArrayList<>();
        for (int number = 1; number <= 2; number++) {
            final int inningsNumber = number;
            List<Ball> deliveries = current.stream()
                    .filter(ball -> ball.getInnings() == inningsNumber)
                    .toList();
            if (deliveries.isEmpty()) {
                continue;
            }
            innings.add(buildInnings(number,
                    number == 1 ? match.getTeamA() : match.getTeamB(), deliveries));
        }

        return new InningsSummaryResponse(matchId, cycle, match.getStatus(), innings);
    }

    private InningsSummaryResponse.InningsSummary buildInnings(
            int number, String team, List<Ball> balls) {
        int runs = balls.stream().mapToInt(ball -> ball.getRuns() == null ? 0 : ball.getRuns()).sum();
        int wickets = (int) balls.stream().filter(Ball::isWicket).count();
        long legalBalls = balls.stream().filter(Ball::isLegal).count();
        int extras = balls.stream().mapToInt(ball -> ball.getExtras() == null ? 0 : ball.getExtras()).sum();
        long boundaries = balls.stream().filter(ball -> ball.getBatterRuns() != null
                && (ball.getBatterRuns() == 4 || ball.getBatterRuns() == 6)).count();
        long sixes = balls.stream().filter(ball -> ball.getBatterRuns() != null && ball.getBatterRuns() == 6).count();
        double rate = legalBalls == 0 ? 0.0 : runs * 6.0 / legalBalls;

        Map<Integer, Integer> overRuns = new LinkedHashMap<>();
        for (Ball ball : balls) {
            if (ball.getOverNumber() != null) {
                overRuns.merge(ball.getOverNumber(), ball.getRuns() == null ? 0 : ball.getRuns(), Integer::sum);
            }
        }
        String bestOver = overRuns.entrySet().stream()
                .max(Comparator.comparingInt(Map.Entry::getValue))
                .map(entry -> "Highest-scoring over: over " + (entry.getKey() + 1)
                        + " with " + entry.getValue() + " runs.")
                .orElse("No deliveries have been recorded in this innings yet.");

        List<String> highlights = List.of(
                bestOver,
                boundaries + " boundary deliveries, including " + sixes + " sixes.",
                wickets + " wickets lost and " + extras + " extras conceded.");

        return new InningsSummaryResponse.InningsSummary(
                number, team, runs, wickets, legalBalls,
                (legalBalls / 6) + "." + (legalBalls % 6),
                Math.round(rate * 100.0) / 100.0,
                highlights);
    }
}
