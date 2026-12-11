package com.abbas.yallaautoreplay;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;
    private Button toggle;
    private android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("replay", MODE_PRIVATE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(32, 48, 32, 32);
        box.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("Yalla Auto Replay");
        title.setTextSize(26);
        box.addView(title);

        TextView info = new TextView(this);
        info.setText("يتعرف على زر «العب مرة أخرى» من لون وشكل الزر في الشاشة، ثم ينقره مرة واحدة.\n\n1) فعّل خدمة إمكانية الوصول.\n2) ارجع للتطبيق واضغط تشغيل.\n3) افتح Yalla Ludo.\n\nأوقفه من هذا التطبيق متى ما تريد.");
        info.setTextSize(17);
        info.setPadding(0, 32, 0, 24);
        box.addView(info);

        status = new TextView(this);
        status.setTextSize(16);
        box.addView(status);

        toggle = new Button(this);
        toggle.setOnClickListener(v -> {
            boolean next = !prefs.getBoolean("running", false);
            prefs.edit().putBoolean("running", next).apply();
            refresh();
        });
        box.addView(toggle);

        Button settings = new Button(this);
        settings.setText("إعدادات إمكانية الوصول");
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        box.addView(settings);
        setContentView(box);
        refresh();
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private void refresh() {
        if (status == null || toggle == null || prefs == null) return;
        boolean running = prefs.getBoolean("running", false);
        status.setText(running ? "الحالة: يعمل — فحص بصري للشاشة" : "الحالة: متوقف");
        toggle.setText(running ? "إيقاف" : "تشغيل");
    }
}