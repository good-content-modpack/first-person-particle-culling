package dev.goodcontent.clearance;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ClearanceTest {
    @Test void endpointsAndMidpoint() {
        assertEquals(0f, Clearance.opacity(0));
        assertEquals(0f, Clearance.opacity(0.25));
        assertEquals(0.5f, Clearance.opacity(0.75 * 0.75));
        assertEquals(1f, Clearance.opacity(1));
        assertEquals(1f, Clearance.opacity(12345));
    }

    @Test void noReversalsOrJumps() {
        float previous = 0;
        for (int mm = 0; mm <= 1200; mm++) {
            double distance = mm / 1000.0;
            float next = Clearance.opacity(distance * distance);
            assertTrue(next >= previous && next - previous <= 0.00301f);
            previous = next;
        }
    }
}
