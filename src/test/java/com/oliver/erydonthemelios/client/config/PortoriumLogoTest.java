package com.oliver.erydonthemelios.client.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PortoriumLogoTest {
    @Test
    void playsAllApprovedFramesAtTwentyFpsAndSkipsEmptyCells() {
        assertEquals(1602, PortoriumLogo.SHEET_HEIGHT);
        for (int i = 0; i < 142; i++) {
            assertEquals(i, PortoriumLogo.frameAt(i * 50L));
            assertEquals(i, PortoriumLogo.frameAt(i * 50L + 49));
        }
        assertEquals(0, PortoriumLogo.frameAt(142 * 50L));
    }

    @Test
    void headerFitsAboveTitleAndFallsBackToTextWhenNeeded() {
        for (int[] size : new int[][] {{320, 180}, {320, 240}, {640, 360}, {1920, 1080}}) {
            var panel = ThemeliosConfigLayout.frame(size[0], size[1]);
            assertTrue(PortoriumLogo.fits(panel, true));
            assertFalse(PortoriumLogo.fits(panel, false));
            assertTrue(PortoriumLogo.WIDTH <= panel.contentWidth());
            assertTrue(PortoriumLogo.TOP + PortoriumLogo.HEIGHT < 43);
        }
        assertFalse(PortoriumLogo.fits(ThemeliosConfigLayout.frame(128, 240), true));
        assertFalse(PortoriumLogo.fits(ThemeliosConfigLayout.frame(320, 140), true));
    }
}
