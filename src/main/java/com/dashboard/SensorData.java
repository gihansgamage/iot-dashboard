package com.dashboard;

public record SensorData(double temperature, double humidity, boolean isDoorOpen, boolean isFanOn) {}