package com.bainamigo.phonedoctor;

import android.content.Context;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Phone Doctor v1.0 — permanent debug log.
 * Long-press the footer to view.
 */
public class DoctorLog {

    private static File logFile;
    private static final SimpleDateFormat FMT =
            new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);

    public static void init(Context ctx) {
        try {
            File dir = ctx.getExternalFilesDir(null);
            if (dir == null) dir = ctx.getFilesDir();
            logFile = new File(dir, "phonedoctor.log");
            d("Phone Doctor started");
        } catch (Exception e) {
            logFile = null;
        }
    }

    public static synchronized void d(String msg) {
        if (logFile == null) return;
        try {
            FileWriter w = new FileWriter(logFile, true);
            w.write("TRACE " + FMT.format(new Date()) +
                    " " + msg + "\n");
            w.close();
        } catch (Exception e) {
            // Never crash on logging
        }
    }

    public static String readAll() {
        if (logFile == null || !logFile.exists()) {
            return "(log empty)";
        }
        try {
            java.util.Scanner s =
                    new java.util.Scanner(logFile).useDelimiter("\\Z");
            String out = s.hasNext() ? s.next() : "(log empty)";
            s.close();
            return out;
        } catch (Exception e) {
            return "(cannot read log: " + e.getMessage() + ")";
        }
    }

    public static void clear() {
        if (logFile != null && logFile.exists()) {
            logFile.delete();
        }
        d("log cleared");
    }
}
