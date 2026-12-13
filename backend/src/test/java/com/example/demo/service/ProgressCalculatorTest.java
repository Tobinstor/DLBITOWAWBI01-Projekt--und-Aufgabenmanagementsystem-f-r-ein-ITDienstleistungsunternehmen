package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ProgressCalculatorTest {

    @Test
    void keineAufgabenErgibtNullProzent() {
        assertEquals(0, ProgressCalculator.percent(0, 0));
    }

    @Test
    void alleErledigtErgibtHundertProzent() {
        assertEquals(100, ProgressCalculator.percent(5, 5));
    }

    @Test
    void gemischterStandWirdGerundet() {
        assertEquals(60, ProgressCalculator.percent(6, 10));
        assertEquals(33, ProgressCalculator.percent(1, 3));
    }
}