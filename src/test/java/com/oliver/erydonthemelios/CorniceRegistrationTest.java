package com.oliver.erydonthemelios;

import com.oliver.erydonthemelios.migration.ThemeliosIdMigration;
import org.junit.jupiter.api.Test;

import java.util.List;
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

    @Test
    void allRegisteredFamiliesHaveOneCanonicalIdAndMatchingTiledForms() {
        var families = List.of(ModBlockIds.FULL_BLOCKS, ModBlockIds.SLABS, ModBlockIds.STAIRS,
                ModBlockIds.WALLS, ModBlockIds.POSTS, ModBlockIds.HORIZONTAL_SLICES, ModBlockIds.VERTICAL_SLICES,
                ModBlockIds.LAYERS, ModBlockIds.VERTICAL_LAYERS, ModBlockIds.CYLINDER_SMALLS,
                ModBlockIds.CYLINDER_LARGES, ModBlockIds.CORNICE_SMALLS, ModBlockIds.CORNICE_LARGES);
        var registered = families.stream().flatMap(List::stream).toList();
        assertEquals(3588, registered.size());
        assertEquals(registered.size(), registered.stream().distinct().count(),
                "Derived cylinder lists must not duplicate the Tiled post material family");
        assertEquals(registered.size(), registered.stream().map(ThemeliosIdMigration::canonicalPath).distinct().count());
        assertEquals(648, registered.stream().filter(name -> name.contains("_tiled_")).count());
        for (var family : families) {
            long tiled = family.stream().filter(name -> name.contains("_tiled_")).count();
            assertEquals(family == ModBlockIds.WALLS ? 0 : 54, tiled);
        }
    }
}
