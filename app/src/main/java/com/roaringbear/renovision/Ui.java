package com.roaringbear.renovision;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class Ui {
    private Ui() {}

    public static int dp(Context c, float value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable rounded(int color, float radiusDp, Context c) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(c, radiusDp));
        return drawable;
    }

    public static TextView text(Context c, String value, float size, int color, boolean bold) {
        TextView view = new TextView(c);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setLineSpacing(0, 1.12f);
        if (bold) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return view;
    }

    public static TextView heading(Context c, String value) {
        return text(c, value, 24, c.getColor(R.color.ink), true);
    }

    public static TextView sectionTitle(Context c, String value) {
        TextView view = text(c, value, 18, c.getColor(R.color.ink), true);
        view.setPadding(0, dp(c, 8), 0, dp(c, 8));
        return view;
    }

    public static TextView body(Context c, String value) {
        return text(c, value, 15, c.getColor(R.color.muted), false);
    }

    public static TextView label(Context c, String value) {
        TextView view = text(c, value.toUpperCase(), 11, c.getColor(R.color.forest), true);
        view.setLetterSpacing(0.10f);
        return view;
    }

    public static Button button(Context c, String label, boolean primary) {
        Button button = new Button(c);
        button.setText(label);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        button.setMinHeight(dp(c, 50));
        button.setMinimumHeight(dp(c, 50));
        button.setPadding(dp(c, 18), 0, dp(c, 18), 0);
        int base = c.getColor(primary ? R.color.forest : R.color.mint);
        int pressed = c.getColor(primary ? R.color.forest_dark : R.color.line);
        GradientDrawable shape = rounded(base, 12, c);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(pressed), shape, null));
        button.setTextColor(c.getColor(primary ? R.color.white : R.color.forest_dark));
        button.setStateListAnimator(null);
        return button;
    }

    public static EditText input(Context c, String hint, boolean decimal) {
        EditText input = new EditText(c);
        input.setHint(hint);
        input.setTextSize(16);
        input.setTextColor(c.getColor(R.color.ink));
        input.setHintTextColor(c.getColor(R.color.muted));
        input.setSingleLine(true);
        input.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
        input.setInputType(decimal
                ? InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
                : InputType.TYPE_CLASS_TEXT);
        GradientDrawable background = rounded(c.getColor(R.color.white), 10, c);
        background.setStroke(dp(c, 1), c.getColor(R.color.line));
        input.setBackground(background);
        return input;
    }

    public static LinearLayout card(Context c) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(c, 18), dp(c, 18), dp(c, 18), dp(c, 18));
        card.setBackground(rounded(c.getColor(R.color.white), 16, c));
        card.setElevation(dp(c, 1));
        return card;
    }

    public static LinearLayout row(Context c) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    public static ScrollView scroll(Context c) {
        ScrollView scroll = new ScrollView(c);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        return scroll;
    }

    public static LinearLayout content(Context c) {
        LinearLayout content = new LinearLayout(c);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(c, 20);
        content.setPadding(padding, padding, padding, padding);
        return content;
    }

    public static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static void margins(View view, Context c, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params;
        ViewGroup.LayoutParams existing = view.getLayoutParams();
        if (existing instanceof LinearLayout.LayoutParams) {
            params = (LinearLayout.LayoutParams) existing;
        } else {
            params = matchWrap();
        }
        params.setMargins(dp(c, left), dp(c, top), dp(c, right), dp(c, bottom));
        view.setLayoutParams(params);
    }

    public static View spacer(Context c, int heightDp) {
        View spacer = new View(c);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, heightDp)));
        return spacer;
    }

    public static void addAll(LinearLayout parent, View... children) {
        for (View child : children) parent.addView(child);
    }

    public static void open(Context c, android.content.Intent intent) {
        try {
            c.startActivity(intent);
        } catch (Exception e) {
            android.widget.Toast.makeText(c,
                    "No app is available to open this link.", android.widget.Toast.LENGTH_LONG).show();
        }
    }

    public static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
