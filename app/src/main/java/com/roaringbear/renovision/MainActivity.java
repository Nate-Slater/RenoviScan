package com.roaringbear.renovision;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final int REQUEST_PHOTO = 41;
    private static final int REQUEST_CAMERA = 42;
    private static final int REQUEST_PERMISSION = 43;

    private ProjectStore project;
    private Uri pendingCaptureUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildContent());
    }

    private View buildContent() {
        project = ProjectStore.load(this);
        LinearLayout content = Ui.content(this);
        content.addView(Ui.label(this, "RenoviScan"));
        content.addView(Ui.heading(this, "See the floor\nbefore you build it."));
        content.addView(Ui.body(this,
                "Photograph a porch or room, align the floor, and compare finishes with a material list and budget."));

        LinearLayout start = Ui.card(this);
        start.addView(Ui.sectionTitle(this, "Start with your space"));
        start.addView(Ui.body(this,
                "For the most useful preview, stand near the center and include the whole floor. Photos are processed only on this device."));
        android.widget.Button camera = Ui.button(this, "Live camera preview", true);
        camera.setOnClickListener(v -> requestCamera());
        Ui.margins(camera, this, 0, 16, 0, 8);
        android.widget.Button library = Ui.button(this, "Choose from photos", false);
        library.setOnClickListener(v -> choosePhoto());
        start.addView(camera);
        start.addView(library);
        Ui.margins(start, this, 0, 20, 0, 0);
        content.addView(start);

        if (!project.photoPath.isEmpty()) {
            LinearLayout recent = Ui.card(this);
            recent.addView(Ui.sectionTitle(this, "Your renovation"));
            ImageView photo = new ImageView(this);
            photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            photo.setAdjustViewBounds(true);
            photo.setMaxHeight(Ui.dp(this, 220));
            Bitmap thumbnail = PhotoUtils.decodeUpright(project.photoPath, 720);
            if (thumbnail != null) photo.setImageBitmap(thumbnail);
            recent.addView(photo);
            recent.addView(Ui.text(this, project.material().name, 17,
                    getColor(R.color.ink), true));
            String summary = format(project.width) + " × " + format(project.depth)
                    + " ft  •  $" + format(project.price) + " / " + project.material().unit;
            recent.addView(Ui.body(this, summary));
            android.widget.Button resume = Ui.button(this, "Continue planning", true);
            resume.setOnClickListener(v -> openDesign());
            Ui.margins(resume, this, 0, 14, 0, 0);
            recent.addView(resume);
            Ui.margins(recent, this, 0, 16, 0, 0);
            content.addView(recent);
        }

        LinearLayout how = Ui.card(this);
        how.addView(Ui.sectionTitle(this, "What you’ll get"));
        addPoint(how, "1", "Preview", "Map a wood, composite, tile, stone, paint, or epoxy finish onto your floor.");
        addPoint(how, "2", "Estimate", "Adjust dimensions, waste, and local pricing to see materials and a planning budget.");
        addPoint(how, "3", "Shop", "Build a tool checklist and open map or retailer searches using your ZIP code.");
        Ui.margins(how, this, 0, 20, 0, 0);
        content.addView(how);

        android.widget.TextView note = Ui.body(this,
                "Planning guidance only. Confirm quantities, structural work, electrical/plumbing details, and local requirements with qualified professionals.");
        note.setTextSize(12);
        Ui.margins(note, this, 2, 18, 2, 10);
        content.addView(note);
        android.widget.ScrollView scroll = Ui.scroll(this);
        scroll.addView(content);
        return scroll;
    }

    private void addPoint(LinearLayout parent, String number, String title, String description) {
        LinearLayout row = Ui.row(this);
        android.widget.TextView badge = Ui.text(this, number, 13,
                getColor(R.color.white), true);
        badge.setGravity(android.view.Gravity.CENTER);
        badge.setBackground(Ui.rounded(getColor(R.color.forest), 16, this));
        int size = Ui.dp(this, 32);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(size, size);
        badgeParams.setMargins(0, Ui.dp(this, 6), Ui.dp(this, 12), 0);
        row.addView(badge, badgeParams);
        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.addView(Ui.text(this, title, 16, getColor(R.color.ink), true));
        copy.addView(Ui.body(this, description));
        row.addView(copy, new LinearLayout.LayoutParams(0,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Ui.margins(row, this, 0, 10, 0, 4);
        parent.addView(row);
    }

    private void requestCamera() {
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else if (requestCode == REQUEST_PERMISSION) {
            Toast.makeText(this,
                    "Camera access is off. You can still choose an existing photo.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void launchCamera() {
        try {
            startActivity(new Intent(this, LiveCameraActivity.class));
        } catch (Exception e) {
            Toast.makeText(this, "Could not open the live camera preview. Choose an existing photo instead.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void choosePhoto() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQUEST_PHOTO);
        } catch (Exception e) {
            Toast.makeText(this, "No photo picker is available on this device.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK) return;
        Uri source = null;
        if (requestCode == REQUEST_PHOTO && data != null) source = data.getData();
        if (requestCode == REQUEST_CAMERA) source = pendingCaptureUri;
        if (source == null) return;
        try {
            if (requestCode == REQUEST_PHOTO && data != null) {
                int flags = data.getFlags()
                        & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                getContentResolver().takePersistableUriPermission(source,
                        flags & Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
            String path = PhotoUtils.copyToProject(this, source);
            ProjectStore store = ProjectStore.load(this);
            store.photoPath = path;
            store.captureUri = source.toString();
            store.save(this);
            openDesign();
        } catch (Exception e) {
            Toast.makeText(this, "We couldn’t open that photo. Please try another one.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void openDesign() {
        startActivity(new Intent(this, DesignActivity.class));
    }

    private String format(double value) {
        return value == Math.rint(value) ? Long.toString(Math.round(value))
                : String.format(java.util.Locale.US, "%.2f", value);
    }
}
