package com.roaringbear.renovision;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Starter prices are deliberately editable planning assumptions, not live quotes. */
public final class MaterialCatalog {
    private static final List<Material> MATERIALS;
    private static final String[] COMMON_TOOLS = {
            "Safety glasses, hearing protection, and work gloves",
            "Tape measure, pencil, chalk line, and 2-ft level",
            "Utility knife and straightedge"
    };

    static {
        List<Material> items = new ArrayList<>();
        items.add(new Material(
                "treated-pine", "Pressure-treated pine", "Budget-friendly wood decking",
                "Covered or open porches with sound framing", "Wood needs cleaning and periodic sealing. Check fastener compatibility with treated lumber.",
                2.40, 0.95, 45, 0xFF9B6A3D, 0xFF694328, Material.Pattern.PLANK,
                new String[]{"Exterior decking screws or approved hidden fasteners", "Joist tape and compatible flashing", "Exterior wood sealer", "Construction adhesive"},
                concat(COMMON_TOOLS, "Circular saw and speed square", "Drill/driver and exterior-rated bits", "Miter saw", "Pry bar and hammer", "Paintbrush or stain pad"),
                new String[]{
                        "Inspect the framing and existing surface. Probe for soft wood and correct structural or drainage problems before covering them.",
                        "Confirm decking direction, board spacing, joist condition, and the manufacturer's span and fastening requirements.",
                        "Remove the old finish down to a sound substrate. Replace damaged boards and secure loose framing.",
                        "Snap layout lines and dry-lay several rows. Keep end joints staggered and supported.",
                        "Fasten each board with the specified gap and edge distance. Predrill near board ends where needed.",
                        "Trim the perimeter, reinstall flashing where required, and add the specified finish after the wood dries."
                }));
        items.add(new Material(
                "cedar", "Cedar decking", "Warm natural wood with visible grain",
                "Visible porch floors where regular upkeep is acceptable", "Cedar is softer than many composites and requires gentle cleaning and finish maintenance.",
                5.25, 1.05, 45, 0xFFB77A4E, 0xFF7C472D, Material.Pattern.PLANK,
                new String[]{"Stainless or approved exterior fasteners", "Joist protection tape", "Penetrating exterior wood finish", "End-grain preservative"},
                concat(COMMON_TOOLS, "Circular saw with fine-tooth blade", "Drill/driver", "Random-orbit sander", "Clamps", "Finish applicator"),
                new String[]{
                        "Check framing, ventilation, and drainage before selecting cedar. Repair rot and protruding fasteners.",
                        "Acclimate the boards as directed and sort them for color and grain. Seal cut ends where required.",
                        "Prepare a clean, dry, structurally sound substrate and establish a straight starter line.",
                        "Dry-lay the pattern. Stagger end joints and maintain consistent gaps for drainage.",
                        "Fasten with the approved system, avoiding overdriven or angled fasteners.",
                        "Sand splinters, clean dust, and apply the manufacturer-approved exterior finish."
                }));
        items.add(new Material(
                "composite", "Composite decking", "Low-maintenance capped boards",
                "Busy households seeking reduced staining and sealing", "Composite can get hot and expands with temperature. Use the brand's clips, gaps, and joist spacing.",
                7.50, 1.40, 55, 0xFF80624D, 0xFF46392F, Material.Pattern.COMPOSITE,
                new String[]{"Brand-approved clips and starter fasteners", "Color-matched screws", "Joist tape", "Manufacturer edge and fascia accessories"},
                concat(COMMON_TOOLS, "Circular saw with composite-rated blade", "Drill/driver with clutch", "Spacers and manufacturer clip tool", "Miter saw", "Rubber mallet"),
                new String[]{
                        "Verify that joists meet the selected board's span, condition, and flatness requirements.",
                        "Remove the old surface and correct framing, flashing, and drainage problems first.",
                        "Plan board direction and picture-frame borders. Check temperature-dependent gapping.",
                        "Install starter clips and the first board exactly as the selected system specifies.",
                        "Continue with approved clips and gaps. Stagger joints and support every board end.",
                        "Install fascia and transitions, then clean the surface using only approved products."
                }));
        items.add(new Material(
                "pvc", "Cellular PVC decking", "Lightweight capped polymer boards",
                "Porches needing low upkeep and moisture resistance", "PVC requires system-specific fastening and larger thermal movement gaps than wood.",
                9.00, 1.45, 55, 0xFFB8B2A5, 0xFF746F65, Material.Pattern.PVC,
                new String[]{"Approved PVC fasteners or clips", "Color-matched plugs", "Joist protection", "PVC adhesive where specified"},
                concat(COMMON_TOOLS, "Fine-tooth saw with PVC-rated blade", "Drill/driver with depth control", "Non-marring rubber mallet", "Spacers", "Oscillating tool"),
                new String[]{
                        "Read the selected PVC system's framing and temperature rules before ordering.",
                        "Remove the old surface and repair framing. Confirm the structure can handle the planned use.",
                        "Dry-fit the layout and calculate end and edge gaps for the installation temperature.",
                        "Install the specified starter system and first straight reference board.",
                        "Fasten subsequent boards without overtightening. Maintain all required movement gaps.",
                        "Fit trim and transitions with approved methods, then remove dust with a soft brush."
                }));
        items.add(new Material(
                "porcelain", "Exterior porcelain tile", "Durable tile with stone or wood looks",
                "Sound concrete or rated exterior tile substrates", "Exterior tile needs suitable slope, movement joints, freeze-thaw-rated products, and waterproofing where required.",
                4.80, 2.20, 85, 0xFFB7B2A6, 0xFF7B7A72, Material.Pattern.TILE,
                new String[]{"Exterior-rated large-format thinset", "Grout and compatible sealer", "Tile spacers and movement-joint materials", "Backer board or uncoupling membrane where specified", "Primer and surface preparation materials"},
                concat(COMMON_TOOLS, "Wet saw with diamond tile blade", "Notched trowel and grout float", "Tile leveling system", "Mixing bucket and drill paddle", "Sponges and knee pads"),
                new String[]{
                        "Confirm the substrate, slope, drainage, waterproofing, and freeze-thaw suitability. Tile does not repair a failing base.",
                        "Check the tile and setting-material ratings for exterior use and your climate.",
                        "Clean and prepare the substrate. Dry-lay the pattern and mark cuts and movement joints.",
                        "Mix and apply the specified mortar, back-butter where required, and set tiles with full coverage.",
                        "Keep joints consistent, check lippage, and allow the mortar to cure before traffic.",
                        "Grout, tool movement joints with the specified flexible sealant, clean, and seal only if required."
                }));
        items.add(new Material(
                "stone", "Natural stone pavers", "Irregular flagstone and natural variation",
                "Dry-set patios or properly engineered mortar-set floors", "This estimate assumes a surface finish. Base excavation, structural support, sealing, and drainage are excluded.",
                8.50, 2.60, 95, 0xFF91897A, 0xFF5E5B53, Material.Pattern.STONE,
                new String[]{"Exterior-rated setting bed or mortar", "Polymeric sand for dry-set applications", "Edge restraints", "Stone-compatible cleaner and optional sealer"},
                concat(COMMON_TOOLS, "Masonry saw or angle grinder with diamond blade", "Rubber mallet", "Plate compactor for dry-set bases", "Screed guides", "Mason's trowel and jointing tool"),
                new String[]{
                        "Choose dry-set or mortar-set before estimating the base. Confirm loads, drainage, frost depth, and local requirements.",
                        "Excavate and construct the specified base, or inspect an engineered existing concrete slab.",
                        "Dry-lay stones to balance shapes and colors. Plan cuts and a stable edge restraint.",
                        "Set units in the specified mortar or bedding layer while checking level, slope, and lippage.",
                        "Fill joints with the specified material and compact only where the system allows it.",
                        "Clean with stone-safe products and test any sealer on an inconspicuous piece."
                }));
        items.add(new Material(
                "paint", "Porch & floor paint", "Affordable solid-color coating",
                "Sound, previously prepared wood or masonry", "Coating life depends heavily on preparation, moisture, and foot traffic. Peeling existing coatings must be addressed.",
                1.15, 0.55, 35, 0xFF6D8378, 0xFF425B4E, Material.Pattern.PAINT,
                new String[]{"Compatible porch-and-floor paint", "Bonding primer", "Masonry or wood filler as needed", "Painter's tape and drop cloths", "Roller covers and tray liners"},
                concat(COMMON_TOOLS, "Scraper and wire brush", "Sandpaper and sanding block", "Paint roller and angled brush", "Moisture meter where appropriate", "Knee pads"),
                new String[]{
                        "Identify the substrate and existing coating. Test questionable old coatings and follow lead-safe rules where applicable.",
                        "Repair damage, remove loose material, clean thoroughly, and dull glossy surfaces.",
                        "Correct moisture and drainage issues. Mask adjacent surfaces and protect landscaping.",
                        "Apply the compatible primer at the specified spread rate and drying conditions.",
                        "Apply the finish in thin, even coats with the recommended roller or brush.",
                        "Respect recoat and full-cure times before replacing furniture or allowing traffic."
                }));
        items.add(new Material(
                "epoxy", "Decorative epoxy coating", "Smooth coating with colored flakes",
                "Interior or suitable covered concrete floors", "Most epoxy is not UV-stable and is unsuitable over damp, weak, contaminated, or unsound concrete.",
                3.25, 0.90, 65, 0xFF6C7777, 0xFFB7B0A0, Material.Pattern.EPOXY,
                new String[]{"Compatible concrete epoxy system", "Decorative flakes and compatible clear topcoat", "Concrete patch and crack products", "Mixing buckets, rollers, and spiked shoes"},
                concat(COMMON_TOOLS, "Floor buffer or angle grinder with dust collection", "Concrete diamond grinding cup", "Moisture test kit", "Notched squeegee", "Mixing drill and ventilation/respirator specified by the product"),
                new String[]{
                        "Verify that the slab is suitable, dry, sound, and within the product's moisture limits.",
                        "Grind or shot-blast to the specified profile while controlling silica dust. Repair defects.",
                        "Vacuum thoroughly, mask edges, and mix each component at the specified ratio and temperature.",
                        "Apply the base coat within its working time and broadcast flakes as directed.",
                        "Scrape and vacuum loose flakes after curing, then apply the compatible topcoat.",
                        "Keep traffic off until the manufacturer's full cure time has elapsed."
                }));
        MATERIALS = Collections.unmodifiableList(items);
    }

    private MaterialCatalog() {}

    public static List<Material> all() {
        return MATERIALS;
    }

    public static Material byId(String id) {
        if (id != null) {
            for (Material material : MATERIALS) {
                if (material.id.equals(id)) return material;
            }
        }
        return MATERIALS.get(2);
    }

    private static String[] concat(String[] first, String... rest) {
        String[] result = new String[first.length + rest.length];
        System.arraycopy(first, 0, result, 0, first.length);
        System.arraycopy(rest, 0, result, first.length, rest.length);
        return result;
    }
}
