package com.jatin.codereview;

import com.jatin.codereview.analyzer.ReportParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportParserTest {

    private final ReportParser parser = new ReportParser();

    @Test
    void normalizesSeverities() {
        assertEquals("HIGH", parser.normalizeSeverity("ERROR"));
        assertEquals("MEDIUM", parser.normalizeSeverity("warn"));
        assertEquals("LOW", parser.normalizeSeverity(null));
    }
}
