package com.roaringbear.renovision;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class Material {
    public enum Pattern { PLANK, COMPOSITE, PVC, TILE, STONE, PAINT, EPOXY }

    public final String id;
    public final String name;
    public final String summary;
    public final String bestFor;
    public final String note;
    public final double defaultPrice;
    public final double suppliesRate;
    public final double toolAllowance;
    public final int baseColor;
    public final int accentColor;
    public final Pattern pattern;
    public final String unit = "sq ft";
    public final List<String> supplies;
    public final List<String> tools;
    public final List<String> steps;

    public Material(String id, String name, String summary, String bestFor,
                    String note, double defaultPrice, double suppliesRate,
                    double toolAllowance, int baseColor, int accentColor,
                    Pattern pattern, String[] supplies, String[] tools,
                    String[] steps) {
        this.id = id;
        this.name = name;
        this.summary = summary;
        this.bestFor = bestFor;
        this.note = note;
        this.defaultPrice = defaultPrice;
        this.suppliesRate = suppliesRate;
        this.toolAllowance = toolAllowance;
        this.baseColor = baseColor;
        this.accentColor = accentColor;
        this.pattern = pattern;
        this.supplies = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(supplies)));
        this.tools = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(tools)));
        this.steps = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(steps)));
    }

    @Override
    public String toString() {
        return name;
    }
}
