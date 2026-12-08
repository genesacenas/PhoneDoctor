package com.bainamigo.phonedoctor;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * Phone Doctor v1.0 — all phone diagnostics in one app.
 * Battery, storage, memory, CPU, network, running apps,
 * one-tap optimize.
 */
public class DoctorActivity extends Activity {

    private final Handler handler = new Handler();
    private TextView verdictText;
    private TextView verdictDetail;
    private TextView batteryText;
    private ProgressBar batteryBar;
    private TextView storageText;
    private ProgressBar storageBar;
    private TextView memoryText;
    private ProgressBar memoryBar;
    private TextView cpuText;
    private ProgressBar cpuBar;
    private TextView networkText;
    private TextView deviceText;
    private LinearLayout appsList;
    private volatile int cpuPct = -1;
    private volatile boolean running = true;

    private final Runnable refresher = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            refreshStats();
            handler.postDelayed(this, 3000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DoctorLog.init(this);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0D1117);
        root.setPadding(28, 28, 28, 28);
        scroll.addView(root);

        // Header
        TextView title = new TextView(this);
        title.setText("🩺 PHONE DOCTOR");
        title.setTextColor(0xFFFFD700);
        title.setTextSize(26);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("All diagnostics in one place");
        sub.setTextColor(0xFF00D4FF);
        sub.setTextSize(14);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 16);
        root.addView(sub);

        // Verdict card
        LinearLayout verdict = card(root);
        verdictText = new TextView(this);
        verdictText.setTextSize(22);
        verdictText.setTypeface(null, Typeface.BOLD);
        verdictText.setGravity(Gravity.CENTER);
        verdict.addView(verdictText);
        verdictDetail = new TextView(this);
        verdictDetail.setTextColor(0xFFAAAAAA);
        verdictDetail.setTextSize(13);
        verdictDetail.setGravity(Gravity.CENTER);
        verdictDetail.setPadding(0, 8, 0, 0);
        verdict.addView(verdictDetail);

        // Optimize button
        Button optBtn = new Button(this);
        optBtn.setText("⚡ OPTIMIZE NOW");
        optBtn.setTextSize(16);
        optBtn.setTypeface(null, Typeface.BOLD);
        optBtn.setTextColor(0xFF000000);
        optBtn.setBackgroundColor(0xFF4CAF50);
        LinearLayout.LayoutParams olp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        olp.setMargins(0, 0, 0, 16);
        optBtn.setLayoutParams(olp);
        optBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                optimize();
            }
        });
        root.addView(optBtn);

        // Stat cards
        batteryText = addStatCard(root, "🔋 BATTERY");
        batteryBar = addBar(root);
        storageText = addStatCard(root, "💾 STORAGE");
        storageBar = addBar(root);
        memoryText = addStatCard(root, "🧠 MEMORY");
        memoryBar = addBar(root);
        cpuText = addStatCard(root, "⚙ CPU");
        cpuBar = addBar(root);
        networkText = addStatCard(root, "📡 NETWORK");
        deviceText = addStatCard(root, "📱 DEVICE");

        // Running apps
        LinearLayout appsCard = card(root);
        TextView appsTitle = new TextView(this);
        appsTitle.setText("🏃 RUNNING APPS");
        appsTitle.setTextColor(0xFF00D4FF);
        appsTitle.setTextSize(15);
        appsTitle.setTypeface(null, Typeface.BOLD);
        appsTitle.setPadding(0, 0, 0, 8);
        appsCard.addView(appsTitle);
        appsList = new LinearLayout(this);
        appsList.setOrientation(LinearLayout.VERTICAL);
        appsCard.addView(appsList);

        // Footer — long-press for debug log
        TextView footer = new TextView(this);
        footer.setText("Developed by Bain Amigo");
        footer.setTextColor(0xFFFFD700);
        footer.setTextSize(12);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 20, 0, 8);
        footer.setOnLongClickListener(
                new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        startActivity(new Intent(
                                DoctorActivity.this,
                                LogViewActivity.class));
                        return true;
                    }
                });
        root.addView(footer);

        setContentView(scroll);

        // CPU sampler thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (running) {
                    cpuPct = PhoneStats.cpuPercent();
                }
            }
        }).start();

        refreshStats();
        handler.postDelayed(refresher, 3000);
    }

    @Override
    protected void onDestroy() {
        running = false;
        handler.removeCallbacks(refresher);
        super.onDestroy();
    }

    private LinearLayout card(LinearLayout root) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundColor(0xFF161B22);
        c.setPadding(24, 20, 24, 20);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 16);
        c.setLayoutParams(lp);
        root.addView(c);
        return c;
    }

    private TextView addStatCard(LinearLayout root,
                                 String title) {
        LinearLayout c = card(root);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(0xFF00D4FF);
        t.setTextSize(15);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, 0, 0, 8);
        c.addView(t);
        TextView body = new TextView(this);
        body.setTextColor(0xFFE8E8E8);
        body.setTextSize(14);
        c.addView(body);
        // Tag the body as the last child for bar insertion
        c.setTag(body);
        return body;
    }

    private ProgressBar addBar(LinearLayout root) {
        // Find the last card added and append a bar
        int n = root.getChildCount();
        LinearLayout c = (LinearLayout) root.getChildAt(
                n - 1);
        ProgressBar bar = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 8, 0, 0);
        bar.setLayoutParams(lp);
        c.addView(bar);
        return bar;
    }

    private void refreshStats() {
        // Battery
        PhoneStats.Battery b =
                PhoneStats.battery(this);
        batteryText.setText(
                b.level + "% · " + b.status +
                "\nTemp " + PhoneStats.fmtTemp(b.tempC) +
                " · Health " + b.health +
                "\n" + b.plugged + " · " +
                b.voltageMv + " mV");
        batteryBar.setProgress(b.level);

        // Storage
        long[] st = PhoneStats.storageBytes();
        long usedSt = st[0] - st[1];
        int stPct = st[0] > 0 ?
                (int) (usedSt * 100 / st[0]) : 0;
        storageText.setText(
                PhoneStats.fmtBytes(st[1]) + " free of " +
                PhoneStats.fmtBytes(st[0]) +
                " (" + stPct + "% used)");
        storageBar.setProgress(stPct);

        // Memory
        long[] mem = PhoneStats.memoryBytes(this);
        long usedMem = mem[0] - mem[1];
        int memPct = mem[0] > 0 ?
                (int) (usedMem * 100 / mem[0]) : 0;
        memoryText.setText(
                PhoneStats.fmtBytes(mem[1]) +
                " available of " +
                PhoneStats.fmtBytes(mem[0]) +
                " (" + memPct + "% used)");
        memoryBar.setProgress(memPct);

        // CPU
        int cpu = cpuPct;
        cpuText.setText(cpu >= 0 ?
                "Usage " + cpu + "% · " +
                PhoneStats.cpuCores() + " cores" :
                PhoneStats.cpuCores() + " cores");
        cpuBar.setProgress(Math.max(0, cpu));

        // Network
        networkText.setText(PhoneStats.networkStats());

        // Device
        deviceText.setText(PhoneStats.deviceModel() +
                "\n" + PhoneStats.androidVersion());

        // Verdict
        StringBuilder issues = new StringBuilder();
        if (stPct >= 90) {
            issues.append("• Storage almost full\n");
        }
        if (memPct >= 85) {
            issues.append("• Memory under pressure\n");
        }
        if (b.tempC >= 40) {
            issues.append("• Battery running hot\n");
        }
        if (!"Good".equals(b.health)) {
            issues.append(
                    "• Battery health: " + b.health + "\n");
        }
        if (issues.length() == 0) {
            verdictText.setText("✅ HEALTHY");
            verdictText.setTextColor(0xFF4CAF50);
            verdictDetail.setText(
                    "No issues found. Phone is running well.");
        } else {
            verdictText.setText("⚠ NEEDS ATTENTION");
            verdictText.setTextColor(0xFFFF9800);
            verdictDetail.setText(
                    issues.toString().trim());
        }

        DoctorLog.d("refresh: storage " + stPct +
                "% mem " + memPct + "% batt " +
                b.level + "%");

        refreshApps();
    }

    private void refreshApps() {
        appsList.removeAllViews();
        List<ActivityManager.RunningAppProcessInfo> procs =
                PhoneStats.processes(this);
        String own = getPackageName();
        int shown = 0;
        for (final ActivityManager.RunningAppProcessInfo p :
                procs) {
            if (shown >= 12) break;
            String name = p.processName;
            // Skip system internals, show app packages
            if (name.startsWith("com.android.") ||
                    name.startsWith("android.") ||
                    name.equals(own) ||
                    !name.contains(".")) {
                continue;
            }
            final String pkg = name.split(":")[0];

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 6, 0, 6);

            TextView tv = new TextView(this);
            tv.setText(shortName(pkg));
            tv.setTextColor(0xFFE8E8E8);
            tv.setTextSize(13);
            LinearLayout.LayoutParams tp =
                    new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams
                                    .WRAP_CONTENT, 1f);
            row.addView(tv, tp);

            Button kill = new Button(this);
            kill.setText("CLOSE");
            kill.setTextSize(11);
            kill.setTextColor(0xFFFFFFFF);
            kill.setBackgroundColor(0xFFF44336);
            kill.setOnClickListener(
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            int r = PhoneStats
                                    .killBackground(
                                            DoctorActivity.this,
                                            pkg);
                            DoctorLog.d("close " + pkg +
                                    " -> " + r);
                            Toast.makeText(
                                    DoctorActivity.this,
                                    r > 0 ?
                                            "Closed " +
                                                    shortName(
                                                            pkg) :
                                            "Could not close " +
                                                    shortName(
                                                            pkg),
                                    Toast.LENGTH_SHORT)
                                    .show();
                            refreshApps();
                        }
                    });
            row.addView(kill);
            appsList.addView(row);
            shown++;
        }
        if (shown == 0) {
            TextView tv = new TextView(this);
            tv.setText("No third-party apps running.");
            tv.setTextColor(0xFF888888);
            tv.setTextSize(13);
            appsList.addView(tv);
        }
    }

    private String shortName(String pkg) {
        int i = pkg.lastIndexOf('.');
        return i >= 0 ? pkg.substring(i + 1) : pkg;
    }

    private void optimize() {
        List<ActivityManager.RunningAppProcessInfo> procs =
                PhoneStats.processes(this);
        String own = getPackageName();
        int killed = 0;
        for (ActivityManager.RunningAppProcessInfo p :
                procs) {
            String name = p.processName;
            if (name.startsWith("com.android.") ||
                    name.startsWith("android.") ||
                    name.equals(own) ||
                    !name.contains(".")) {
                continue;
            }
            String pkg = name.split(":")[0];
            killed += PhoneStats.killBackground(this,
                    pkg);
        }
        long[] mem = PhoneStats.memoryBytes(this);
        DoctorLog.d("optimize: closed " + killed +
                " apps, " +
                PhoneStats.fmtBytes(mem[1]) +
                " available");
        Toast.makeText(this,
                "Closed " + killed + " apps · " +
                PhoneStats.fmtBytes(mem[1]) +
                " memory free",
                Toast.LENGTH_LONG).show();
        refreshStats();
    }
}
