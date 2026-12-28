package de.zte.linuxbooster;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQUEST_TERMUX = 41;
    private LinearLayout root;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        refreshStatus();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        root.setBackgroundColor(0xFFF4F6FA);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("ZTE Linux Booster");
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(0xFF14213D);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Termux · Debian · XFCE | ohne Root");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFF526078);
        subtitle.setPadding(0, dp(4), 0, dp(16));
        root.addView(subtitle);

        status = new TextView(this);
        status.setTextSize(14);
        status.setTextColor(0xFF203047);
        status.setBackgroundColor(0xFFE5EAF2);
        status.setPadding(dp(14), dp(12), dp(14), dp(12));
        root.addView(status, matchWrap());

        section("Einrichtung");
        addButton("1 · Termux-Basis vorbereiten", v -> runTermux(
            "pkg update -y && pkg upgrade -y && pkg install -y x11-repo proot-distro termux-x11-nightly nano git wget curl"
        ));
        addButton("2 · Debian installieren", v -> runTermux(
            "proot-distro install debian"
        ));
        addButton("3 · XFCE-Desktop installieren", v -> runTermux(
            "proot-distro login debian -- bash -lc 'apt update && DEBIAN_FRONTEND=noninteractive apt install -y xfce4 xfce4-terminal thunar dbus-x11 adwaita-icon-theme fonts-dejavu mousepad htop nano git curl wget python3 python3-pip'"
        ));
        section("Leistung & Desktop");
        addButton("XFCE vereinfachen (Compositing aus)", v -> runTermux(
            "proot-distro login debian -- bash -lc 'mkdir -p ~/.config/xfce4/xfconf/xfce-perchannel-xml; xfconf-query -c xfwm4 -p /general/use_compositing -n -t bool -s false 2>/dev/null || xfconf-query -c xfwm4 -p /general/use_compositing -s false'"
        ));
        addButton("X11-Server starten", v -> {
            runTermux("termux-x11 :1 >/dev/null 2>&1 &");
            launchPackage("com.termux.x11");
        });
        addButton("XFCE starten", v -> runTermux(
            "proot-distro login debian --shared-tmp -- bash -lc 'export DISPLAY=:1; dbus-launch --exit-with-session xfce4-session'"
        ));
        section("Prüfen & Hilfe");
        addButton("Status aktualisieren", v -> refreshStatus());
        addButton("Termux öffnen", v -> launchPackage("com.termux"));
        addButton("Berechtigungseinstellungen öffnen", v -> {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });

        TextView note = new TextView(this);
        note.setText("Hinweis: 4 GB RAM sind knapp. Installiere nur benötigte Pakete und baue größere Projekte mit maximal zwei Jobs (-j2). Ohne Root kann diese App weder CPU-Takt noch Kernel-Swap/ZRAM oder Android-Prozessverwaltung ändern. Installationen laufen in Termux und benötigen Internet sowie freien Speicher.");
        note.setTextSize(13);
        note.setTextColor(0xFF526078);
        note.setPadding(0, dp(18), 0, 0);
        root.addView(note);
    }

    private void section(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(17);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setTextColor(0xFF14213D);
        t.setPadding(0, dp(20), 0, dp(8));
        root.addView(t);
    }

    private void addButton(String label, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(7);
        root.addView(b, lp);
    }

    private void runTermux(String command) {
        if (!isPackageInstalled("com.termux")) {
            show("Termux ist nicht installiert. Installiere Termux zuerst aus einer vertrauenswürdigen Quelle.");
            return;
        }
        if (checkSelfPermission("com.termux.permission.RUN_COMMAND") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"com.termux.permission.RUN_COMMAND"}, REQUEST_TERMUX);
            show("Bitte erteile danach die Termux-Berechtigung „Run commands in Termux environment“ und aktiviere allow-external-apps in Termux.");
            return;
        }
        try {
            Intent intent = new Intent();
            intent.setClassName("com.termux", "com.termux.app.RunCommandService");
            intent.setAction("com.termux.RUN_COMMAND");
            intent.putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash");
            intent.putExtra("com.termux.RUN_COMMAND_ARGUMENTS", new String[]{"-lc", command});
            intent.putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home");
            intent.putExtra("com.termux.RUN_COMMAND_BACKGROUND", false);
            intent.putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0");
            startService(intent);
            show("Befehl an Termux übergeben. Wechsle zu Termux, um den Ablauf und mögliche Rückfragen zu sehen.");
        } catch (Exception e) {
            show("Start fehlgeschlagen: " + e.getMessage() + "\nPrüfe Termux-Version, Berechtigung und allow-external-apps.");
        }
    }

    private void launchPackage(String packageName) {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch == null) {
                show(packageName + " ist nicht installiert. Bitte installiere die passende Termux-App.");
            } else {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launch);
            }
        } catch (Exception e) {
            show("App konnte nicht geöffnet werden: " + e.getMessage());
        }
    }

    private boolean isPackageInstalled(String packageName) {
        try {
            getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (Exception e) { return false; }
    }

    private void refreshStatus() {
        boolean termux = isPackageInstalled("com.termux");
        boolean x11 = isPackageInstalled("com.termux.x11");
        status.setText("Geräteprofil: Android · ARM64-Zielgerät · 4 GB RAM\n"
            + "Termux: " + (termux ? "gefunden" : "nicht gefunden") + "\n"
            + "Termux:X11: " + (x11 ? "gefunden" : "nicht gefunden") + "\n"
            + "Root: nicht erforderlich / nicht verwendet\n"
            + "Hinweis: Debian-Status wird in Termux geprüft.");
    }

    private void show(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQUEST_TERMUX) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                show("Berechtigung erteilt. Tippe den gewünschten Einrichtungsschritt erneut an.");
            } else {
                show("Ohne die Termux-Ausführungsberechtigung kann die App keine Befehle starten.");
            }
        }
    }
}
