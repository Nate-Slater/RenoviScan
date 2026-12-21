package com.roaringbear.renovision;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StoreLinksTest {
    @Test
    public void normalizesOnlyUsZipFormats() {
        assertEquals("55401", StoreLinks.normalizeZip(" 55401 "));
        assertEquals("55401-1234", StoreLinks.normalizeZip("55401-1234"));
        assertEquals("", StoreLinks.normalizeZip("5540"));
        assertEquals("", StoreLinks.normalizeZip("5540A"));
        assertEquals("", StoreLinks.normalizeZip("55401-123"));
        assertEquals("", StoreLinks.normalizeZip(null));
    }

    @Test
    public void buildsEncodedStoreSearches() {
        assertEquals("https://www.google.com/maps/search/?api=1&query="
                        + "hardware+stores+Treated+pine+porch+flooring+near+55401",
                StoreLinks.mapsUrl("55401", "Treated pine porch flooring"));
        assertEquals("https://www.google.com/maps/search/?api=1&query=hardware+stores+near+me",
                StoreLinks.mapsUrl("", ""));
        assertEquals("https://www.homedepot.com/s/Treated+pine+porch+flooring",
                StoreLinks.homeDepotUrl("Treated pine porch flooring"));
        assertEquals("https://www.lowes.com/search?searchTerm=Treated+pine+porch+flooring",
                StoreLinks.lowesUrl("Treated pine porch flooring"));
        assertEquals("https://www.menards.com/main/search.html?search=Treated+pine+porch+flooring",
                StoreLinks.menardsUrl("Treated pine porch flooring"));
    }

    @Test
    public void catalogProvidesCompletePlanningContent() {
        assertEquals(8, MaterialCatalog.all().size());
        for (Material material : MaterialCatalog.all()) {
            assertFalse(material.id.trim().isEmpty());
            assertEquals("sq ft", material.unit);
            assertTrue(material.defaultPrice > 0);
            assertTrue(material.suppliesRate >= 0);
            assertTrue(material.toolAllowance >= 0);
            assertFalse(material.supplies.isEmpty());
            assertFalse(material.tools.isEmpty());
            assertFalse(material.steps.isEmpty());
            assertFalse(StoreLinks.materialQuery(material).trim().isEmpty());
        }
    }
}
