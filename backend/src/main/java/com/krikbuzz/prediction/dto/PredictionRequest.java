package com.krikbuzz.prediction.dto;

public record PredictionRequest(int innings, int over, String bucket) {
}