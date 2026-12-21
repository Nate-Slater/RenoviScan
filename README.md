# RenoviScan

An offline-first Android MVP for previewing porch and room floor finishes.

## What it does

- Opens a live in-app camera preview that overlays the selected floor finish while you aim and drag the four floor corners, or imports from the Android photo picker.
- Captures the framed live view for the saved photo-based design editor, so you can fine-tune corners, opacity, and material afterward.
- Aligns a flooring material over four user-adjustable floor corners.
- Provides procedural previews for decking, composite, PVC, tile, stone, and coating.
- Calculates area, purchase quantity with waste, material and supply costs, and a DIY total from editable dimensions and unit prices.
- Lists material-specific tools and a general installation sequence.
- Opens ZIP-based searches for nearby hardware stores and retailer product listings.

## Important limits

This MVP does **not** infer room geometry, identify structural conditions, or retrieve live retailer prices and inventory. The four-corner alignment is manual. Estimates are planning aids, not quotes. Installation steps are general guidance; follow the selected manufacturer's instructions and local building codes. Structural repairs, waterproofing, electrical work, and elevated decks may require a qualified professional.

## Build in Android Studio

1. Install Android Studio with Android SDK Platform 35 and Build Tools 35.0.0.
2. Open this directory as a project.
3. Let Gradle sync and run the `app` configuration on Android 8.0 (API 26) or newer.
4. Run the local JVM tests with `./gradlew :app:testDebugUnitTest`.

The application source uses only Android platform APIs and has no third-party runtime dependencies. Prices and product search links are isolated in `MaterialCatalog.java` and `StoreLinks.java` for later retailer API integration.

## Project layout

- `MainActivity.java`: live-camera/photo import, project summary, ZIP entry.
- `LiveCameraActivity.java`: live camera feed with the floor-finish overlay, corner handles, material/opacity controls, and capture.
- `DesignActivity.java`: material selection and corner-aligned preview.
- `EstimateActivity.java`: editable quantities, costs, tools, installation, store searches.
- `FloorPreviewView.java`: perspective-mapped material mesh and draggable corners.
- `MaterialCatalog.java`, `EstimateEngine.java`: catalog and estimate calculations.
- `Homography.java`: planar homography used by the preview.
- `StoreLinks.java`: map, retailer, and product-search intents.

## Package

- Application ID: `com.roaringbear.renovision`
- Minimum SDK: 26
- Target SDK: 35
- Orientation: portrait
