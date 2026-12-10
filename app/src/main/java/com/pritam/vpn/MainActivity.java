package com.pritam.vpn;

import android.app.Activity;
import android.content.Intent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import com.wireguard.config.Config;
import com.wireguard.android.backend.Tunnel;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.drawable.Drawable;
import android.content.res.ColorStateList;

public class MainActivity extends Activity {

    final int BG = Color.rgb(5, 12, 29);
    final int CARD = Color.rgb(13, 27, 49);
    final int CYAN = Color.rgb(0, 220, 255);
    final int WHITE = Color.WHITE;
    final int MUTED = Color.rgb(155, 174, 198);
    private static final int VPN_REQUEST_CODE = 910;
    private static final int CONFIG_PICK_REQUEST_CODE = 911;
    private WireGuardEngine wireGuardEngine;
    private Button connectButton;
    private boolean tunnelUp = false;

    int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(18), dp(17), dp(18), dp(17));
        l.setBackground(shape(CARD, 20));
        return l;
    }

    void space(LinearLayout parent, int height) {
        View v = new View(this);
        parent.addView(v, new LinearLayout.LayoutParams(1, dp(height)));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(25));
        scroll.addView(root);

        // Brand
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.pritam_vpn_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(dp(110), dp(110));
        lp.gravity = Gravity.CENTER;
        root.addView(logo, lp);

        space(root, 12);

        TextView title = text("PRITAM VPN", 29, CYAN, true);
        root.addView(title);

        TextView subtitle =
            text("SECURE  •  PRIVATE  •  WIREGUARD", 11, MUTED, true);
        root.addView(subtitle);

        space(root, 28);

        // Connection status
        LinearLayout statusCard = card();
        statusCard.addView(
            text("CONNECTION STATUS", 12, MUTED, true));
        space(statusCard, 12);
        statusCard.addView(
            text("●  SERVER NOT CONFIGURED", 17,
                Color.rgb(255, 210, 75), true));
        space(statusCard, 5);
        statusCard.addView(
            text("Configure a real server to connect",
                12, MUTED, false));

        root.addView(statusCard,
            new LinearLayout.LayoutParams(-1, -2));

        space(root, 20);

        // Server selection
        LinearLayout serverCard = card();
        serverCard.addView(
            text("SELECT SERVER LOCATION", 13, WHITE, true));
        space(serverCard, 12);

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
        serverCard.addView(spinner);

        root.addView(serverCard,
            new LinearLayout.LayoutParams(-1, -2));

        space(root, 20);

        // Connect button
        Button connect = new Button(this);
        connect.setText("CONNECT");
        connect.setTextSize(16);
        connect.setTypeface(null, Typeface.BOLD);
        connect.setTextColor(BG);
        connect.setBackgroundTintList(
            ColorStateList.valueOf(CYAN));

        root.addView(connect,
            new LinearLayout.LayoutParams(-1, dp(56)));

        connectButton = connect;
        connect.setOnClickListener(v -> handleVpnButton());

        Button importButton = new Button(this);
        importButton.setText("IMPORT CONFIG");
        importButton.setTextSize(15);
        importButton.setTypeface(null, Typeface.BOLD);
        importButton.setTextColor(CYAN);
        importButton.setBackgroundTintList(ColorStateList.valueOf(CARD));
        root.addView(importButton,
            new LinearLayout.LayoutParams(-1, dp(52)));
        importButton.setOnClickListener(v -> pickWireGuardConfig());

        space(root, 22);

        // Feature cards
        TextView featureTitle =
            text("YOUR VPN FEATURES", 13, WHITE, true);
        root.addView(featureTitle);
        space(root, 12);

        LinearLayout features = new LinearLayout(this);
        features.setOrientation(LinearLayout.HORIZONTAL);

        String[] featureNames = {
            "WIREGUARD", "PRIVATE", "SECURE"
        };

        for (String name : featureNames) {
            TextView item = text(name, 10, CYAN, true);
            item.setBackground(shape(CARD, 13));
            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, dp(48), 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            features.addView(item, p);
        }

        root.addView(features);

        space(root, 25);

        root.addView(text(
            "PRITAM VPN  •  VERSION 1.0",
            11, MUTED, true));

        root.addView(text(
            "Your private connection starts here.",
            12, MUTED, false));

        setContentView(scroll);
    }

    private void handleVpnButton() {
        if (wireGuardEngine == null) {
            wireGuardEngine = new WireGuardEngine(this);
        }

        if (tunnelUp) {
            wireGuardEngine.disconnect(makeVpnListener(false));
            return;
        }

        File file = new File(getFilesDir(), "wireguard.conf");

        if (!file.isFile()) {
            Toast.makeText(this,
                "Server configuration is not installed yet.",
                Toast.LENGTH_LONG).show();
            return;
        }

        Intent permission = wireGuardEngine.prepareVpn();

        if (permission != null) {
            startActivityForResult(permission, VPN_REQUEST_CODE);
        } else {
            startTunnelFromFile();
        }
    }

    private void startTunnelFromFile() {
        try (FileInputStream input = new FileInputStream(
                new File(getFilesDir(), "wireguard.conf"))) {

            Config config = Config.parse(input);
            wireGuardEngine.connect(config, makeVpnListener(true));

        } catch (Exception e) {
            Toast.makeText(this,
                "Configuration error: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
        }
    }

    private WireGuardEngine.Listener makeVpnListener(boolean connecting) {
        return new WireGuardEngine.Listener() {
            @Override
            public void onResult(boolean success, String message) {
                runOnUiThread(() -> {
                    if (success) {
                        tunnelUp = connecting;
                        connectButton.setText(
                            tunnelUp ? "DISCONNECT" : "CONNECT");
                    }

                    Toast.makeText(MainActivity.this,
                        message == null ? "VPN operation finished" : message,
                        Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onStateChanged(Tunnel.State state) {
            }
        };
    }


    private void pickWireGuardConfig() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, CONFIG_PICK_REQUEST_CODE);
    }

    private void importWireGuardConfig(android.net.Uri uri) {
        File temp = new File(getFilesDir(), "wireguard.tmp");
        File target = new File(getFilesDir(), "wireguard.conf");

        try (
            InputStream input = getContentResolver().openInputStream(uri);
            FileOutputStream output = new FileOutputStream(temp)
        ) {
            if (input == null) throw new Exception("Cannot open selected file");

            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
        } catch (Exception e) {
            temp.delete();
            Toast.makeText(this, "Import failed: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
            return;
        }

        try (FileInputStream input = new FileInputStream(temp)) {
            Config.parse(input);

            if (target.exists()) target.delete();
            if (!temp.renameTo(target)) {
                throw new Exception("Could not save configuration");
            }

            Toast.makeText(this, "WireGuard config imported successfully",
                Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            temp.delete();
            Toast.makeText(this, "Invalid WireGuard config: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CONFIG_PICK_REQUEST_CODE) {
            if (resultCode == RESULT_OK && data != null
                    && data.getData() != null) {
                importWireGuardConfig(data.getData());
            }
            return;
        }

        if (requestCode == VPN_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                startTunnelFromFile();
            } else {
                Toast.makeText(this,
                    "VPN permission was not granted.",
                    Toast.LENGTH_LONG).show();
            }
        }
    }

}
