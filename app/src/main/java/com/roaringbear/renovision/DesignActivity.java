package com.roaringbear.renovision;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

public final class DesignActivity extends Activity {
    private ProjectStore project;
    private FloorPreviewView preview;
    private Material material;
    private TextView opacityLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        project = ProjectStore.load(this);
        material = project.material();
        if (project.price <= 0) project.price = material.defaultPrice;
        preview = new FloorPreviewView(this, material, project.corners);
        preview.setOpacity(project.opacity);
        Bitmap photo = PhotoUtils.decodeUpright(project.photoPath, 1800);
        preview.setPhoto(photo);
        preview.setOnAlignmentChanged(corners -> {
            project.corners = corners;
            project.save(this);
        });
        buildUi();
    }

    private void buildUi() {
        LinearLayout content = Ui.content(this);
        LinearLayout top = Ui.row(this);
        Button back = Ui.button(this, "‹", false);
        back.setTextSize(24);
        back.setContentDescription("Back to home");
        back.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
                Ui.dp(this, 50), Ui.dp(this, 50));
        top.addView(back, backParams);
        LinearLayout titleGroup = new LinearLayout(this);
        titleGroup.setOrientation(LinearLayout.VERTICAL);
        titleGroup.setPadding(Ui.dp(this, 14), 0, 0, 0);
        titleGroup.addView(Ui.label(this, "Step 1 of 2"));
        titleGroup.addView(Ui.heading(this, "Design your floor"));
        top.addView(titleGroup);
        content.addView(top);

        FrameLayout previewFrame = new FrameLayout(this);
        previewFrame.setBackground(Ui.rounded(getColor(R.color.ink), 16, this));
        previewFrame.setClipToOutline(true);
        previewFrame.addView(preview, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 410)));
        Ui.margins(previewFrame, this, 0, 16, 0, 8);
        content.addView(previewFrame);

        TextView instructions = Ui.body(this,
                "Drag handles 1–4 to the floor corners. Start with 1 near-left, 2 near-right, 3 far-right, and 4 far-left.");
        instructions.setTextSize(13);
        content.addView(instructions);

        LinearLayout compareRow = Ui.row(this);
        Button reset = Ui.button(this, "Reset corners", false);
        reset.setOnClickListener(v -> {
            preview.resetCorners();
            project.corners = preview.normalizedCorners();
            project.save(this);
        });
        compareRow.addView(reset, new LinearLayout.LayoutParams(0,
                Ui.dp(this, 50), 1));
        Button compare = Ui.button(this, "Hold for original", false);
        compare.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    preview.setCompareMode(true);
                    return true;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    preview.setCompareMode(false);
                    v.performClick();
                    return true;
            }
            return false;
        });
        LinearLayout.LayoutParams compareParams = new LinearLayout.LayoutParams(0,
                Ui.dp(this, 50), 1);
        compareParams.setMargins(Ui.dp(this, 10), 0, 0, 0);
        compareRow.addView(compare, compareParams);
        Ui.margins(compareRow, this, 0, 8, 0, 8);
        content.addView(compareRow);

        LinearLayout materialCard = Ui.card(this);
        materialCard.addView(Ui.sectionTitle(this, "Choose a finish"));
        Spinner spinner = new Spinner(this);
        spinner.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 12));
        ArrayAdapter<Material> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, MaterialCatalog.all());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(MaterialCatalog.all().indexOf(material));
        materialCard.addView(spinner);
        TextView summary = Ui.body(this, material.summary + "\n\nBest for: " + material.bestFor);
        materialCard.addView(summary);
        TextView note = Ui.body(this, material.note);
        note.setTextSize(13);
        note.setPadding(0, Ui.dp(this, 10), 0, 0);
        materialCard.addView(note);
        TextView priceLabel = Ui.label(this, "Starter price  $"
                + String.format(java.util.Locale.US, "%.2f", material.defaultPrice)
                + " / " + material.unit);
        priceLabel.setPadding(0, Ui.dp(this, 12), 0, 0);
        materialCard.addView(priceLabel);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Material selected = MaterialCatalog.all().get(position);
                material = selected;
                project.materialId = selected.id;
                project.price = selected.defaultPrice;
                preview.setMaterial(selected);
                summary.setText(selected.summary + "\n\nBest for: " + selected.bestFor);
                note.setText(selected.note);
                priceLabel.setText("STARTER PRICE  $"
                        + String.format(java.util.Locale.US, "%.2f", selected.defaultPrice)
                        + " / " + selected.unit);
                project.save(DesignActivity.this);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        Ui.margins(materialCard, this, 0, 10, 0, 0);
        content.addView(materialCard);

        LinearLayout opacityCard = Ui.card(this);
        opacityLabel = Ui.sectionTitle(this, "Finish opacity  ·  " + project.opacity + "%");
        opacityCard.addView(opacityLabel);
        SeekBar seek = new SeekBar(this);
        seek.setMax(80);
        seek.setProgress(project.opacity - 20);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                project.opacity = progress + 20;
                opacityLabel.setText("Finish opacity  ·  " + project.opacity + "%");
                preview.setOpacity(project.opacity);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                project.save(DesignActivity.this);
            }
        });
        opacityCard.addView(seek);
        Ui.margins(opacityCard, this, 0, 12, 0, 0);
        content.addView(opacityCard);

        Button estimate = Ui.button(this, "Estimate materials & cost", true);
        estimate.setOnClickListener(v -> {
            project.corners = preview.normalizedCorners();
            project.save(this);
            startActivity(new Intent(this, EstimateActivity.class));
        });
        Ui.margins(estimate, this, 0, 18, 0, 0);
        content.addView(estimate);
        TextView note2 = Ui.body(this,
                "The preview is a planning visualization, not an exact product sample. Colors and scale vary by device and lighting.");
        note2.setTextSize(12);
        Ui.margins(note2, this, 2, 14, 2, 10);
        content.addView(note2);

        ScrollView scroll = Ui.scroll(this);
        scroll.addView(content);
        setContentView(scroll);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (project != null && preview != null) {
            project.corners = preview.normalizedCorners();
            project.save(this);
        }
    }
}
