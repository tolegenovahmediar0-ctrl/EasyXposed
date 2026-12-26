package com.zqstudio.easyxposed;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class EasyHooker implements IXposedHookLoadPackage {

    private static final String PREFS_NAME = "tiktok_saturn_mod_prefs";
    private float dX, dY;
    private boolean isMoved = false;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!lpparam.packageName.equals("com.zhiliaoapp.musically") &&
            !lpparam.packageName.equals("com.ss.android.ugc.trill")) {
            return;
        }

        // 1. ФИЧА: Подмена региона SIM-карты
        XposedHelpers.findAndHookMethod(TelephonyManager.class, "getSimCountryIso", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Context ctx = (Context) XposedHelpers.callStaticMethod(
                        XposedHelpers.findClass("android.app.ActivityThread", null), "currentApplication");
                if (ctx != null) {
                    SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    if (prefs.getBoolean("spoof_region", false)) {
                        param.setResult("us");
                    }
                }
            }
        });

        // 2. ИНТЕРФЕЙС: Плавающая кнопка 🪐 поверх ленты TikTok
        XposedHelpers.findAndHookMethod(Activity.class, "onCreate", Bundle.class, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Activity activity = (Activity) param.thisObject;
                if (!activity.getClass().getName().contains("MainActivity")) return;

                activity.getWindow().getDecorView().post(() -> addFloatingButton(activity));
            }
        });
    }

    private void addFloatingButton(Activity activity) {
        ViewGroup rootView = (ViewGroup) activity.getWindow().getDecorView();
        if (rootView.findViewWithTag("saturn_mod_btn") != null) return;

        TextView btn = new TextView(activity);
        btn.setTag("saturn_mod_btn");
        btn.setText("🪐");
        btn.setTextSize(20);
        btn.setTextColor(Color.WHITE);
        btn.setGravity(Gravity.CENTER);

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(Color.parseColor("#E6000000"));
        shape.setStroke(4, Color.parseColor("#D8A464"));
        btn.setBackground(shape);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(125, 125);
        params.gravity = Gravity.TOP | Gravity.END;
        params.topMargin = 300;
        params.rightMargin = 40;
        btn.setLayoutParams(params);

        btn.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    dX = v.getX() - event.getRawX();
                    dY = v.getY() - event.getRawY();
                    isMoved = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (Math.abs(event.getRawX() + dX - v.getX()) > 10 ||
                        Math.abs(event.getRawY() + dY - v.getY()) > 10) {
                        isMoved = true;
                        v.setX(event.getRawX() + dX);
                        v.setY(event.getRawY() + dY);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!isMoved) {
                        showModMenu(activity);
                    }
                    return true;
            }
            return false;
        });

        rootView.addView(btn);
    }

    // 3. МЕНЮ НАСТРОЕК TIKTOK SATURN
    private void showModMenu(Activity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 45, 60, 45);
        layout.setBackgroundColor(Color.parseColor("#0D0D0D"));

        TextView title = new TextView(activity);
        title.setText("🪐 TikTok Saturn");
        title.setTextColor(Color.parseColor("#D8A464"));
        title.setTextSize(22);
        title.setPadding(0, 0, 0, 35);
        layout.addView(title);

        Switch regionSwitch = new Switch(activity);
        regionSwitch.setText("Подмена региона (США)");
        regionSwitch.setTextColor(Color.WHITE);
        regionSwitch.setChecked(prefs.getBoolean("spoof_region", false));
        regionSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("spoof_region", isChecked).apply();
            Toast.makeText(activity, "Перезапусти TikTok Saturn для применения", Toast.LENGTH_SHORT).show();
        });
        layout.addView(regionSwitch);

        Switch cleanUiSwitch = new Switch(activity);
        cleanUiSwitch.setText("Чистый экран (скоро)");
        cleanUiSwitch.setTextColor(Color.GRAY);
        cleanUiSwitch.setChecked(prefs.getBoolean("clean_ui", false));
        cleanUiSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("clean_ui", isChecked).apply();
            Toast.makeText(activity, "Добавим в следующем обновлении!", Toast.LENGTH_SHORT).show();
        });
        layout.addView(cleanUiSwitch);

        new AlertDialog.Builder(activity)
                .setView(layout)
                .setPositiveButton("Закрыть", null)
                .show();
    }
}
