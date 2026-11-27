package com.dex.screenflipper;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private TextView status;
    private android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("rotation_backup", MODE_PRIVATE);
        buildUi();
        runRoot("id", result -> {
            if (result.contains("uid=0")) setStatus("Root access available. Choose a rotation.");
            else setStatus("Root access not confirmed. This app needs a working su binary and root permission.");
        });
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 24, 28, 24);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFFF5F7FA);

        TextView title = new TextView(this);
        title.setText("DEX SCREEN FLIPPER");
        title.setTextSize(23);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFF172554);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Bliss OS / Android 9 • Global display rotation");
        subtitle.setTextSize(13);
        subtitle.setTextColor(0xFF475569);
        subtitle.setPadding(0, 8, 0, 20);
        root.addView(subtitle);

        addButton(root, "0°  •  Normal", () -> rotate(0));
        addButton(root, "90°  •  Portrait", () -> rotate(1));
        addButton(root, "180°  •  Upside down", () -> rotate(2));
        addButton(root, "270°  •  Reverse portrait", () -> rotate(3));

        addButton(root, "Automatic rotation", () -> {
            runRoot("settings put system accelerometer_rotation 1", r ->
                setStatus("Automatic rotation requested. Sensor/firmware support is required."));
        });

        addButton(root, "Restore saved settings", this::restore);

        status = new TextView(this);
        status.setText("Checking root access…");
        status.setTextSize(14);
        status.setTextColor(0xFF334155);
        status.setPadding(4, 20, 4, 8);
        root.addView(status);

        TextView note = new TextView(this);
        note.setText("Requires root (su). Android firmware may still refuse global rotation. The app cannot guarantee rotation if Bliss OS locks the display orientation.");
        note.setTextSize(12);
        note.setTextColor(0xFF64748B);
        note.setPadding(4, 14, 4, 0);
        root.addView(note);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void addButton(LinearLayout parent, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 5, 0, 5);
        parent.addView(b, lp);
        b.setOnClickListener(v -> action.run());
    }

    private void rotate(int angle) {
        runRoot("settings get system accelerometer_rotation; settings get system user_rotation", result -> {
            String[] lines = result.trim().split("\\s+");
            if (lines.length >= 2 && !prefs.getBoolean("saved", false)) {
                prefs.edit().putString("accel", lines[lines.length-2])
                    .putString("rotation", lines[lines.length-1]).putBoolean("saved", true).apply();
            }
            runRoot("settings put system accelerometer_rotation 0 && settings put system user_rotation " + angle,
                r -> setStatus("Requested " + (angle * 90) + "°. Check whether the physical display changes. " + r));
        });
    }

    private void restore() {
        if (!prefs.getBoolean("saved", false)) {
            runRoot("settings put system user_rotation 0", r -> setStatus("No backup found; requested normal 0°."));
            return;
        }
        String accel = prefs.getString("accel", "0");
        String rotation = prefs.getString("rotation", "0");
        runRoot("settings put system user_rotation " + safeNumber(rotation) +
                " && settings put system accelerometer_rotation " + safeNumber(accel),
                r -> setStatus("Previous rotation settings restored. " + r));
    }

    private String safeNumber(String s) { return ("1".equals(s) || "2".equals(s) || "3".equals(s)) ? s : "0"; }

    private interface ResultCallback { void done(String result); }

    private void runRoot(String command, ResultCallback callback) {
        worker.execute(() -> {
            String result = exec("su -c \"" + command.replace("\"", "") + "\"");
            runOnUiThread(() -> callback.done(result));
        });
    }

    private String exec(String command) {
        StringBuilder out = new StringBuilder();
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"sh", "-c", command});
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) out.append(line).append('\n');
            BufferedReader err = new BufferedReader(new InputStreamReader(p.getErrorStream()));
            while ((line = err.readLine()) != null) out.append(line).append('\n');
            p.waitFor();
            if (out.length() == 0) out.append("Command completed (no output).");
        } catch (Exception e) { out.append(e.getMessage()); }
        return out.toString().trim();
    }

    private void setStatus(String text) {
        if (status != null) status.setText(text);
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        worker.shutdown();
    }
}
