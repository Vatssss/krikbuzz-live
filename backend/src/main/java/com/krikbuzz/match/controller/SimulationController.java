package com.krikbuzz.match.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.match.service.MatchService;
import com.krikbuzz.match.simulator.MatchSimulator;

@RestController
@RequestMapping("/api/matches")
public class SimulationController {

    private final MatchService matchService;
    private final MatchSimulator simulator;

    public SimulationController(MatchService matchService, MatchSimulator simulator) {
        this.matchService = matchService;
        this.simulator = simulator;
    }

    @PostMapping("/{id}/simulate")
    public Map<String, String> simulate(@PathVariable String id) {
        matchService.getMatch(id);
        if (!"demo".equals(id)) {
            throw new IllegalArgumentException("Manual simulation is available only for the demo match");
        }
        simulator.simulateOnce(id);
        return Map.of("status", "simulated", "matchId", id);
    }
}
