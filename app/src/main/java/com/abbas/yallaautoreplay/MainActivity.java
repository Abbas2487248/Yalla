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
 @Override public void onCreate(Bundle b) { super.onCreate(b);
  LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(32,48,32,32); box.setGravity(Gravity.CENTER_HORIZONTAL);
  TextView title=new TextView(this); title.setText("Yalla Auto Replay"); title.setTextSize(26); box.addView(title);
  TextView info=new TextView(this); info.setText("يفحص عناصر الشاشة بحثاً عن زر العب مرة أخرى، وينقره مرة واحدة عند ظهوره.\n\nفعّل خدمة التطبيق من إعدادات إمكانية الوصول، ثم ارجع إلى Yalla Ludo.\n\nيعمل فقط عندما تكون اللعبة مفتوحة وتسمح أندرويد بالخدمة."); info.setTextSize(17); info.setPadding(0,32,0,32); box.addView(info);
  Button settings=new Button(this); settings.setText("تفعيل خدمة إمكانية الوصول"); settings.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); box.addView(settings);
  setContentView(box);
 }
}
