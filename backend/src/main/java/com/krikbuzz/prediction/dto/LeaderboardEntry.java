package com.krikbuzz.prediction.dto;

public record LeaderboardEntry(String email, int points, int exactPredictions, int adjacentPredictions) {
}