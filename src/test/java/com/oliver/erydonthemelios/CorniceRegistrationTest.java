package com.oliver.erydonthemelios;

import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

final class CorniceRegistrationTest {
    @Test
    void registersBothSizesForTheErydonCorniceTextureSet() {
        assertEquals(108, ModBlockIds.CORNICE_SMALLS.size());
        assertEquals(108, ModBlockIds.CORNICE_LARGES.size());
        assertEquals(216, Stream.concat(
                        ModBlockIds.CORNICE_SMALLS.stream(),
                        ModBlockIds.CORNICE_LARGES.stream())
                .distinct()
                .count());
        assertEquals(108, Stream.concat(ModBlockIds.CYLINDER_SMALLS.stream(), ModBlockIds.CYLINDER_LARGES.stream())
                .filter(name -> name.contains("_tiled_")).count());
    }

    @Test
    void usesCanonicalAgedIdOrder() {
        assertFalse(Stream.concat(
                        ModBlockIds.CORNICE_SMALLS.stream(),
                        ModBlockIds.CORNICE_LARGES.stream())
                .anyMatch(name -> name.matches(".*_cornice_(small|large)_aged")));
    }
}
