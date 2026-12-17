package me.waffles.additional.render;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ScreenEdgeTest {
    private static final float WIDTH = 400.0F;
    private static final float HEIGHT = 200.0F;
    private static final float MARGIN = 20.0F;
    private static final float EPSILON = 1.0E-4F;

    private final float[] out = new float[4];

    @Test
    public void pointInFrontMapsToScreenPosition() {
        // NDC (0.5, 0.5) with w = 2: right of centre and above it (GUI y points down).
        assertFalse(ScreenEdge.place(1.0, 1.0, 2.0, WIDTH, HEIGHT, MARGIN, out));
        assertEquals(300.0F, out[0], EPSILON);
        assertEquals(50.0F, out[1], EPSILON);
        assertEquals(0.0F, out[2], EPSILON);
        assertEquals(0.0F, out[3], EPSILON);
    }

    @Test
    public void pointOffTheRightEdgeClampsInsideMargin() {
        assertTrue(ScreenEdge.place(3.0, 0.0, 1.0, WIDTH, HEIGHT, MARGIN, out));
        assertEquals(WIDTH - MARGIN, out[0], EPSILON);
        assertEquals(HEIGHT / 2, out[1], EPSILON);
        assertEquals(1.0F, out[2], EPSILON);
        assertEquals(0.0F, out[3], EPSILON);
    }

    @Test
    public void pointInsideMarginBandCountsAsOffScreen() {
        // NDC x = 0.95 is on screen but within the margin.
        assertTrue(ScreenEdge.place(0.95, 0.0, 1.0, WIDTH, HEIGHT, MARGIN, out));
        assertEquals(WIDTH - MARGIN, out[0], EPSILON);
    }

    @Test
    public void markerIsContinuousAcrossTheMargin() {
        float[] inside = new float[4];
        // Just inside and just outside the inner rectangle on the right.
        double edgeNdc = (WIDTH / 2 - MARGIN) / (WIDTH / 2);
        assertFalse(ScreenEdge.place(edgeNdc - 1.0E-6, 0.2, 1.0, WIDTH, HEIGHT, MARGIN, inside));
        assertTrue(ScreenEdge.place(edgeNdc + 1.0E-6, 0.2, 1.0, WIDTH, HEIGHT, MARGIN, out));
        assertEquals(inside[0], out[0], 0.01F);
        assertEquals(inside[1], out[1], 0.01F);
    }

    @Test
    public void pointBehindAndToTheRightPointsRight() {
        // Behind the camera w is negative; dividing would mirror the point to the left.
        assertTrue(ScreenEdge.place(0.5, 0.0, -1.0, WIDTH, HEIGHT, MARGIN, out));
        assertEquals(WIDTH - MARGIN, out[0], EPSILON);
        assertEquals(1.0F, out[2], EPSILON);
    }

    @Test
    public void pointBehindAndAbovePointsUp() {
        assertTrue(ScreenEdge.place(0.0, 0.5, -1.0, WIDTH, HEIGHT, MARGIN, out));
        assertEquals(MARGIN, out[1], EPSILON);
        assertEquals(-1.0F, out[3], EPSILON);
    }

    @Test
    public void pointDirectlyBehindPointsDown() {
        assertTrue(ScreenEdge.place(0.0, 0.0, -1.0, WIDTH, HEIGHT, MARGIN, out));
        assertEquals(WIDTH / 2, out[0], EPSILON);
        assertEquals(HEIGHT - MARGIN, out[1], EPSILON);
        assertEquals(1.0F, out[3], EPSILON);
    }

    @Test
    public void diagonalClampsToTheNearerEdge() {
        // Screen offset (400, -100) per unit w: the right edge is reached first.
        assertTrue(ScreenEdge.place(2.0, 1.0, 1.0, WIDTH, HEIGHT, MARGIN, out));
        assertEquals(WIDTH - MARGIN, out[0], EPSILON);
        assertEquals(HEIGHT / 2 - 45.0F, out[1], EPSILON);
    }
}
