package com.roaringbear.renovision;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Builds searches only. No scraping, fake inventory, or price claims. */
public final class StoreLinks {
    private StoreLinks() {}

    public static String normalizeZip(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        return trimmed.matches("\\d{5}(-\\d{4})?") ? trimmed : "";
    }

    public static String mapsUrl(String zip, String materialQuery) {
        String place = normalizeZip(zip);
        String query = "hardware stores"
                + (materialQuery == null || materialQuery.trim().isEmpty()
                ? "" : " " + materialQuery.trim())
                + (place.isEmpty() ? " near me" : " near " + place);
        return "https://www.google.com/maps/search/?api=1&query=" + encode(query);
    }

    public static String homeDepotUrl(String materialQuery) {
        return "https://www.homedepot.com/s/" + encode(materialQuery);
    }

    public static String lowesUrl(String materialQuery) {
        return "https://www.lowes.com/search?searchTerm=" + encode(materialQuery);
    }

    public static String menardsUrl(String materialQuery) {
        return "https://www.menards.com/main/search.html?search=" + encode(materialQuery);
    }

    public static String materialQuery(Material material) {
        if (material == null) return "flooring";
        switch (material.pattern) {
            case PLANK:
            case COMPOSITE:
            case PVC:
                return material.name + " porch flooring";
            case TILE:
                return "exterior porcelain floor tile";
            case STONE:
                return "natural stone floor pavers";
            case PAINT:
                return "exterior porch floor paint";
            case EPOXY:
                return "concrete floor epoxy coating";
            default:
                return "flooring";
        }
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8.name());
        } catch (Exception impossible) {
            return "flooring";
        }
    }
}
