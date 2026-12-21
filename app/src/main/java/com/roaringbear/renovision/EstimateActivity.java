package com.roaringbear.renovision;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public final class EstimateActivity extends Activity {
    private ProjectStore project;
    private Material material;
    private EditText widthInput;
    private EditText depthInput;
    private EditText wasteInput;
    private EditText priceInput;
    private EditText zipInput;
    private TextView areaValue;
    private TextView purchaseValue;
    private TextView materialValue;
    private TextView suppliesValue;
    private TextView toolsValue;
    private TextView totalValue;
    private TextView unitValue;
    private TextView errorText;
    private boolean updating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        project = ProjectStore.load(this);
        material = project.material();
        buildUi();
        refreshEstimate();
    }

    private void buildUi() {
        LinearLayout content = Ui.content(this);
        LinearLayout top = Ui.row(this);
        Button back = Ui.button(this, "‹", false);
        back.setTextSize(24);
        back.setContentDescription("Back to design preview");
        back.setOnClickListener(v -> finish());
        top.addView(back, new LinearLayout.LayoutParams(Ui.dp(this, 50), Ui.dp(this, 50)));
        LinearLayout titleGroup = new LinearLayout(this);
        titleGroup.setOrientation(LinearLayout.VERTICAL);
        titleGroup.setPadding(Ui.dp(this, 14), 0, 0, 0);
        titleGroup.addView(Ui.label(this, "Step 2 of 2"));
        titleGroup.addView(Ui.heading(this, "Plan & shop"));
        top.addView(titleGroup);
        content.addView(top);

        LinearLayout measure = Ui.card(this);
        measure.addView(Ui.sectionTitle(this, "Your measurements"));
        measure.addView(Ui.body(this,
                "Measure the finished floor at its widest points. The estimate uses a rectangle; add extra waste for complex shapes and cuts."));
        LinearLayout dimensions = Ui.row(this);
        widthInput = Ui.input(this, "Width (ft)", true);
        widthInput.setText(number(project.width));
        dimensions.addView(widthInput, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView times = Ui.text(this, "×", 22, getColor(R.color.muted), false);
        times.setGravity(android.view.Gravity.CENTER);
        times.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 10), 0);
        dimensions.addView(times);
        depthInput = Ui.input(this, "Depth (ft)", true);
        depthInput.setText(number(project.depth));
        dimensions.addView(depthInput, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Ui.margins(dimensions, this, 0, 14, 0, 0);
        measure.addView(dimensions);
        LinearLayout secondRow = Ui.row(this);
        wasteInput = Ui.input(this, "Waste %", true);
        wasteInput.setText(number(project.waste));
        secondRow.addView(wasteInput, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        priceInput = Ui.input(this, "$ / sq ft", true);
        priceInput.setText(String.format(Locale.US, "%.2f", project.price));
        LinearLayout.LayoutParams priceParams = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        priceParams.setMargins(Ui.dp(this, 10), 0, 0, 0);
        secondRow.addView(priceInput, priceParams);
        Ui.margins(secondRow, this, 0, 10, 0, 0);
        measure.addView(secondRow);
        TextView priceNote = Ui.body(this,
                "Use your local product price per sq ft. The catalog price is an editable starter assumption, not a live quote.");
        priceNote.setTextSize(12);
        priceNote.setPadding(0, Ui.dp(this, 10), 0, 0);
        measure.addView(priceNote);
        Ui.margins(measure, this, 0, 18, 0, 0);
        content.addView(measure);

        LinearLayout breakdown = Ui.card(this);
        breakdown.setBackgroundColor(getColor(R.color.forest_dark));
        breakdown.addView(Ui.label(this, material.name));
        TextView title = Ui.text(this, "Planning budget", 21, getColor(R.color.white), true);
        title.setPadding(0, 4, 0, 12);
        breakdown.addView(title);
        areaValue = addMetric(breakdown, "Finished area", true);
        purchaseValue = addMetric(breakdown, "Area incl. waste", true);
        unitValue = addMetric(breakdown, "Material unit price", true);
        materialValue = addMetric(breakdown, "Flooring material", true);
        suppliesValue = addMetric(breakdown, "Setting / install supplies", true);
        toolsValue = addMetric(breakdown, "Tool allowance", true);
        View divider = new View(this);
        divider.setBackgroundColor(Ui.withAlpha(getColor(R.color.white), 50));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 1));
        dividerParams.setMargins(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
        breakdown.addView(divider, dividerParams);
        totalValue = addMetric(breakdown, "Estimated total", false);
        TextView excludes = Ui.body(this,
                "USD before tax. Excludes demolition, structural repairs, delivery, base construction, waterproofing, permits, and labor unless you add them to your own budget.");
        excludes.setTextColor(0xFFCAD8D2);
        excludes.setTextSize(12);
        excludes.setPadding(0, Ui.dp(this, 12), 0, 0);
        breakdown.addView(excludes);
        Ui.margins(breakdown, this, 0, 14, 0, 0);
        content.addView(breakdown);

        TextView error = Ui.text(this, "", 13, getColor(R.color.warning), true);
        errorText = error;
        error.setVisibility(View.GONE);
        Ui.margins(error, this, 2, 8, 2, 0);
        content.addView(error);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (!updating) refreshEstimate();
            }
        };
        widthInput.addTextChangedListener(watcher);
        depthInput.addTextChangedListener(watcher);
        wasteInput.addTextChangedListener(watcher);
        priceInput.addTextChangedListener(watcher);

        LinearLayout supplies = Ui.card(this);
        supplies.addView(Ui.sectionTitle(this, "Supplies checklist"));
        for (String item : material.supplies) addBullet(supplies, item, false);
        Ui.margins(supplies, this, 0, 14, 0, 0);
        content.addView(supplies);

        LinearLayout tools = Ui.card(this);
        tools.addView(Ui.sectionTitle(this, "Tools to buy, borrow, or rent"));
        for (String tool : material.tools) addBullet(tools, tool, false);
        TextView toolNote = Ui.body(this,
                "Follow tool and material instructions, ventilation requirements, and applicable safety rules. Specialized saws and grinders may be rental items.");
        toolNote.setTextSize(12);
        toolNote.setPadding(0, Ui.dp(this, 10), 0, 0);
        tools.addView(toolNote);
        Ui.margins(tools, this, 0, 12, 0, 0);
        content.addView(tools);

        LinearLayout steps = Ui.card(this);
        steps.addView(Ui.sectionTitle(this, "How the swap works"));
        for (int i = 0; i < material.steps.size(); i++) {
            addStep(steps, i + 1, material.steps.get(i));
        }
        TextView howtoNote = Ui.body(this,
                "This is a planning outline, not project-specific instructions. Use the selected manufacturer's instructions and a qualified contractor for structural, waterproofing, gas, electrical, or other regulated work.");
        howtoNote.setTextSize(12);
        howtoNote.setPadding(0, Ui.dp(this, 10), 0, 0);
        steps.addView(howtoNote);
        Ui.margins(steps, this, 0, 12, 0, 0);
        content.addView(steps);

        LinearLayout shop = Ui.card(this);
        shop.addView(Ui.sectionTitle(this, "Find materials nearby"));
        shop.addView(Ui.body(this,
                "Open a search for local hardware stores or a retailer's product results. Verify price, stock, delivery, and product suitability with the seller."));
        zipInput = Ui.input(this, "ZIP code (optional)", false);
        zipInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        zipInput.setText(project.zip);
        zipInput.setHint("5-digit ZIP");
        zipInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                project.zip = s.toString().trim();
                project.save(EstimateActivity.this);
            }
        });
        Ui.margins(zipInput, this, 0, 12, 0, 12);
        shop.addView(zipInput);
        Button maps = Ui.button(this, "Find hardware stores", true);
        maps.setOnClickListener(v -> openLink(StoreLinks.mapsUrl(project.zip,
                StoreLinks.materialQuery(material))));
        shop.addView(maps);
        LinearLayout.LayoutParams buttonParams;
        Button homeDepot = Ui.button(this, "Home Depot product search", false);
        homeDepot.setOnClickListener(v -> openLink(StoreLinks.homeDepotUrl(
                StoreLinks.materialQuery(material))));
        buttonParams = Ui.matchWrap();
        buttonParams.setMargins(0, Ui.dp(this, 8), 0, 0);
        shop.addView(homeDepot, buttonParams);
        Button lowes = Ui.button(this, "Lowe’s product search", false);
        lowes.setOnClickListener(v -> openLink(StoreLinks.lowesUrl(
                StoreLinks.materialQuery(material))));
        buttonParams = Ui.matchWrap();
        buttonParams.setMargins(0, Ui.dp(this, 8), 0, 0);
        shop.addView(lowes, buttonParams);
        Button menards = Ui.button(this, "Menards product search", false);
        menards.setOnClickListener(v -> openLink(StoreLinks.menardsUrl(
                StoreLinks.materialQuery(material))));
        buttonParams = Ui.matchWrap();
        buttonParams.setMargins(0, Ui.dp(this, 8), 0, 0);
        shop.addView(menards, buttonParams);
        TextView zipNote = Ui.body(this,
                "Without a valid 5-digit ZIP, Maps searches “near me.” Retailer links open their websites; the app does not check live stock.");
        zipNote.setTextSize(12);
        zipNote.setPadding(0, Ui.dp(this, 12), 0, 0);
        shop.addView(zipNote);
        Ui.margins(shop, this, 0, 12, 0, 18);
        content.addView(shop);

        Button editDesign = Ui.button(this, "Back to floor preview", false);
        editDesign.setOnClickListener(v -> finish());
        content.addView(editDesign);
        Ui.margins(content, this, 0, 0, 0, 10);

        ScrollView scroll = Ui.scroll(this);
        scroll.addView(content);
        setContentView(scroll);
    }

    private TextView addMetric(LinearLayout parent, String label, boolean muted) {
        LinearLayout row = Ui.row(this);
        TextView name = Ui.text(this, label, muted ? 14 : 17,
                muted ? 0xFFCAD8D2 : getColor(R.color.white), !muted);
        row.addView(name, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView value = Ui.text(this, "—", muted ? 14 : 18,
                getColor(R.color.white), true);
        row.addView(value);
        Ui.margins(row, this, 0, 5, 0, 5);
        parent.addView(row);
        return value;
    }

    private void addBullet(LinearLayout parent, String value, boolean numbered) {
        LinearLayout row = Ui.row(this);
        TextView marker = Ui.text(this, numbered ? "" : "•", 18,
                getColor(R.color.forest), true);
        marker.setGravity(android.view.Gravity.TOP);
        row.addView(marker, new LinearLayout.LayoutParams(Ui.dp(this, 20),
                LinearLayout.LayoutParams.WRAP_CONTENT));
        TextView label = Ui.body(this, value);
        row.addView(label, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Ui.margins(row, this, 0, 5, 0, 5);
        parent.addView(row);
    }

    private void addStep(LinearLayout parent, int number, String step) {
        LinearLayout row = Ui.row(this);
        TextView badge = Ui.text(this, Integer.toString(number), 12,
                getColor(R.color.white), true);
        badge.setGravity(android.view.Gravity.CENTER);
        badge.setBackground(Ui.rounded(getColor(R.color.forest), 13, this));
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                Ui.dp(this, 26), Ui.dp(this, 26));
        badgeParams.setMargins(0, Ui.dp(this, 5), Ui.dp(this, 10), 0);
        row.addView(badge, badgeParams);
        TextView label = Ui.body(this, step);
        row.addView(label, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Ui.margins(row, this, 0, 5, 0, 5);
        parent.addView(row);
    }

    private void refreshEstimate() {
        try {
            double width = parse(widthInput, "width");
            double depth = parse(depthInput, "depth");
            double waste = parse(wasteInput, "waste");
            double price = parse(priceInput, "price");
            Estimate estimate = EstimateEngine.calculate(material, width, depth, waste, price);
            project.width = width;
            project.depth = depth;
            project.waste = waste;
            project.price = price;
            project.save(this);
            areaValue.setText(String.format(Locale.US, "%.1f sq ft", estimate.area));
            purchaseValue.setText(String.format(Locale.US, "%.1f sq ft", estimate.purchaseArea));
            unitValue.setText(String.format(Locale.US, "$%.2f / %s", price, material.unit));
            materialValue.setText(money(estimate.materialCost));
            suppliesValue.setText(money(estimate.suppliesCost));
            toolsValue.setText(money(estimate.toolAllowance));
            totalValue.setText(money(estimate.total));
            setError("");
        } catch (IllegalArgumentException e) {
            setError(e.getMessage());
            areaValue.setText("—");
            purchaseValue.setText("—");
            unitValue.setText("—");
            materialValue.setText("—");
            suppliesValue.setText("—");
            toolsValue.setText("—");
            totalValue.setText("—");
        }
    }

    private void setError(String message) {
        if (errorText == null) return;
        errorText.setText(message);
        errorText.setVisibility(message == null || message.isEmpty()
                ? View.GONE : View.VISIBLE);
    }

    private double parse(EditText input, String name) {
        String value = input.getText().toString().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Enter " + name + " to calculate.");
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid " + name + ".");
        }
    }

    private void openLink(String url) {
        project.zip = zipInput.getText().toString().trim();
        project.save(this);
        if (!project.zip.isEmpty() && StoreLinks.normalizeZip(project.zip).isEmpty()) {
            Toast.makeText(this, "Enter a valid 5-digit ZIP, or leave it blank to search near you.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        Ui.open(this, new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private String number(double value) {
        return value == Math.rint(value) ? Long.toString(Math.round(value))
                : String.format(Locale.US, "%.2f", value);
    }

    private String money(double value) {
        return String.format(Locale.US, "$%,.2f", value);
    }
}
