package com.example.demo.service;

public final class ProgressCalculator {

    private ProgressCalculator() {
    }

    /** Fortschritt in Prozent: erledigte / alle Aufgaben, kaufmännisch gerundet. */
    public static int percent(long done, long total) {
        if (total <= 0) {
            return 0;
        }
        return (int) Math.round(done * 100.0 / total);
    }
}