package com.pritam.vpn;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    int bg = Color.rgb(5, 13, 31);
    int cyan = Color.rgb(0, 220, 255);

    TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(24, 35, 24, 24);
        root.setBackgroundColor(bg);

        TextView title = makeText("PRITAM VPN", 30, cyan);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = makeText(
            "SECURE • PRIVATE • WIREGUARD", 12, Color.LTGRAY);
        root.addView(subtitle);

        TextView status = makeText(
            "SERVER NOT CONFIGURED", 15, Color.YELLOW);
        status.setPadding(0, 45, 0, 25);
        root.addView(status);

        TextView selectLabel = makeText(
            "SELECT SERVER LOCATION", 15, Color.WHITE);
        root.addView(selectLabel);

        String[] countries = {
            "India", "United States", "United Kingdom",
            "Bangladesh", "Pakistan", "Spain", "China",
            "Japan", "Afghanistan", "South Africa",
            "Egypt", "Nigeria", "Kenya", "Morocco"
        };

        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, countries);
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        root.addView(spinner);

        Button connect = new Button(this);
        connect.setText("CONNECT");
        connect.setTextColor(Color.BLACK);
        connect.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(cyan));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                -1, -2);
        params.setMargins(0, 35, 0, 15);
        root.addView(connect, params);

        connect.setOnClickListener(v ->
            Toast.makeText(this,
                "WireGuard server configuration is required.",
                Toast.LENGTH_LONG).show()
        );

        TextView footer = makeText(
            "Your private connection starts here.",
            13, Color.LTGRAY);
        root.addView(footer);

        setContentView(root);
    }
}
