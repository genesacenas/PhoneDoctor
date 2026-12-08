package com.bainamigo.phonedoctor;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.TrafficStats;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Debug;
import android.os.Environment;
import android.os.StatFs;

import java.io.RandomAccessFile;
import java.util.Locale;

/**
 * Phone Doctor v1.0 — on-device diagnostics.
 * Battery, storage, memory, CPU, network, processes.
 */
public class PhoneStats {

    // ---------- Device ----------
    public static String deviceModel() {
        String m = Build.MANUFACTURER;
        String cap = m.substring(0, 1).toUpperCase() +
                m.substring(1);
        return cap + " " + Build.MODEL;
    }

    public static String androidVersion() {
        return "Android " + Build.VERSION.RELEASE +
                " (SDK " + Build.VERSION.SDK_INT + ")";
    }

    public static int cpuCores() {
        return Runtime.getRuntime().availableProcessors();
    }

    // ---------- Storage ----------
    public static long[] storageBytes() {
        StatFs s = new StatFs(
                Environment.getDataDirectory().getPath());
        long block = s.getBlockSizeLong();
        long total = s.getBlockCountLong() * block;
        long free = s.getAvailableBlocksLong() * block;
        return new long[]{total, free};
    }

    // ---------- Memory ----------
    public static long[] memoryBytes(Context ctx) {
        ActivityManager am = (ActivityManager) ctx
                .getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi =
                new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        return new long[]{mi.totalMem, mi.availMem,
                mi.threshold};
    }

    // ---------- Battery ----------
    public static class Battery {
        public int level;
        public float tempC;
        public int voltageMv;
        public String health;
        public String status;
        public String plugged;
    }

    public static Battery battery(Context ctx) {
        Battery b = new Battery();
        Intent i = ctx.registerReceiver(null,
                new IntentFilter(
                        Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return b;
        int level = i.getIntExtra(
                BatteryManager.EXTRA_LEVEL, -1);
        int scale = i.getIntExtra(
                BatteryManager.EXTRA_SCALE, -1);
        b.level = scale > 0 ? level * 100 / scale : level;
        b.tempC = i.getIntExtra(
                BatteryManager.EXTRA_TEMPERATURE, 0) / 10f;
        b.voltageMv = i.getIntExtra(
                BatteryManager.EXTRA_VOLTAGE, 0);
        switch (i.getIntExtra(BatteryManager.EXTRA_HEALTH,
                BatteryManager.BATTERY_HEALTH_UNKNOWN)) {
            case BatteryManager.BATTERY_HEALTH_GOOD:
                b.health = "Good"; break;
            case BatteryManager.BATTERY_HEALTH_OVERHEAT:
                b.health = "Overheat"; break;
            case BatteryManager.BATTERY_HEALTH_DEAD:
                b.health = "Dead"; break;
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE:
                b.health = "Over voltage"; break;
            case BatteryManager.BATTERY_HEALTH_COLD:
                b.health = "Cold"; break;
            default: b.health = "Unknown";
        }
        switch (i.getIntExtra(BatteryManager.EXTRA_STATUS,
                -1)) {
            case BatteryManager.BATTERY_STATUS_CHARGING:
                b.status = "Charging"; break;
            case BatteryManager.BATTERY_STATUS_FULL:
                b.status = "Full"; break;
            case BatteryManager.BATTERY_STATUS_DISCHARGING:
                b.status = "Discharging"; break;
            default: b.status = "—";
        }
        switch (i.getIntExtra(
                BatteryManager.EXTRA_PLUGGED, 0)) {
            case BatteryManager.BATTERY_PLUGGED_AC:
                b.plugged = "AC"; break;
            case BatteryManager.BATTERY_PLUGGED_USB:
                b.plugged = "USB"; break;
            case BatteryManager.BATTERY_PLUGGED_WIRELESS:
                b.plugged = "Wireless"; break;
            default: b.plugged = "Unplugged";
        }
        return b;
    }

    // ---------- CPU ----------
    private static long[] readCpu() {
        try {
            RandomAccessFile f = new RandomAccessFile(
                    "/proc/stat", "r");
            String line = f.readLine();
            f.close();
            String[] t = line.trim().split("\\s+");
            long idle = Long.parseLong(t[4]);
            long total = 0;
            for (int k = 1; k < t.length; k++) {
                total += Long.parseLong(t[k]);
            }
            return new long[]{idle, total};
        } catch (Exception e) {
            return null;
        }
    }

    /** Blocking ~400ms sample. Call off the UI thread. */
    public static int cpuPercent() {
        long[] a = readCpu();
        if (a == null) return -1;
        try {
            Thread.sleep(400);
        } catch (InterruptedException e) {
            return -1;
        }
        long[] b = readCpu();
        if (b == null) return -1;
        long idleD = b[0] - a[0];
        long totalD = b[1] - a[1];
        if (totalD <= 0) return -1;
        return (int) ((totalD - idleD) * 100 / totalD);
    }

    // ---------- Network ----------
    public static String networkStats() {
        long rxMobile = TrafficStats.getMobileRxBytes();
        long txMobile = TrafficStats.getMobileTxBytes();
        long rxTotal = TrafficStats.getTotalRxBytes();
        long txTotal = TrafficStats.getTotalTxBytes();
        long rxWifi = rxTotal - rxMobile;
        long txWifi = txTotal - txMobile;
        return "WiFi ↓ " + fmtBytes(rxWifi) + " ↑ " +
                fmtBytes(txWifi) + "\nMobile ↓ " +
                fmtBytes(rxMobile) + " ↑ " +
                fmtBytes(txMobile);
    }

    // ---------- Processes ----------
    public static java.util.List<ActivityManager
            .RunningAppProcessInfo> processes(Context ctx) {
        ActivityManager am = (ActivityManager) ctx
                .getSystemService(Context.ACTIVITY_SERVICE);
        java.util.List<ActivityManager.RunningAppProcessInfo>
                list = am.getRunningAppProcesses();
        return list != null ? list :
                new java.util.ArrayList<ActivityManager
                        .RunningAppProcessInfo>();
    }

    public static int killBackground(Context ctx,
                                     String pkg) {
        ActivityManager am = (ActivityManager) ctx
                .getSystemService(Context.ACTIVITY_SERVICE);
        try {
            am.killBackgroundProcesses(pkg);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    public static long procMemKb(Context ctx, int pid) {
        ActivityManager am = (ActivityManager) ctx
                .getSystemService(Context.ACTIVITY_SERVICE);
        try {
            Debug.MemoryInfo[] mi = am.getProcessMemoryInfo(
                    new int[]{pid});
            if (mi != null && mi.length > 0) {
                return mi[0].getTotalPss();
            }
        } catch (Exception e) {
            // Restricted on newer Android
        }
        return -1;
    }

    // ---------- Formatting ----------
    public static String fmtBytes(long b) {
        if (b < 1024) return b + " B";
        if (b < 1024L * 1024)
            return String.format(Locale.US, "%.1f KB",
                    b / 1024.0);
        if (b < 1024L * 1024 * 1024)
            return String.format(Locale.US, "%.1f MB",
                    b / (1024.0 * 1024));
        return String.format(Locale.US, "%.2f GB",
                b / (1024.0 * 1024 * 1024));
    }

    public static String fmtTemp(float c) {
        return String.format(Locale.US, "%.1f°C", c);
    }
}
