package com.fpshelper.app;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.StatFs;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String ROBLOX = "com.roblox.client";
    private TextView status;
    private LinearLayout box;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad * 2, pad, pad);

        status = new TextView(this);
        status.setTextSize(18);
        box.addView(status);

        button("Battery saver settings (turn it OFF)",
                () -> open(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)));
        button("Free up storage",
                () -> open(new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)));
        button("Roblox app settings",
                () -> open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + ROBLOX))));
        button("PLAY ROBLOX", () -> {
            Intent play = getPackageManager().getLaunchIntentForPackage(ROBLOX);
            if (play == null) toast("Roblox is not installed");
            else open(play);
        });

        TextView tips = new TextView(this);
        tips.setText("\nIn Roblox: Settings > Graphics Mode > Manual, then lower the quality.\n"
                + "Close other apps and let a hot phone cool down.");
        box.addView(tips);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ActivityManager.MemoryInfo mem = new ActivityManager.MemoryInfo();
        ((ActivityManager) getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mem);
        boolean saver = ((PowerManager) getSystemService(POWER_SERVICE)).isPowerSaveMode();
        long free = new StatFs(getFilesDir().getPath()).getAvailableBytes();
        status.setText("Free RAM: " + mem.availMem / 1048576 + " MB"
                + "\nFree storage: " + free / 1048576 + " MB"
                + "\nBattery saver: " + (saver ? "ON (can lower FPS)" : "off") + "\n");
    }

    private void button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(v -> action.run());
        box.addView(b);
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (Exception e) {
            toast("Not available on this phone");
        }
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
