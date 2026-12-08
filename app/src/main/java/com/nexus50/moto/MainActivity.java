package com.nexus50.moto;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(17, 19, 22);
    private static final int SURFACE = Color.rgb(32, 35, 39);
    private static final int SURFACE_HI = Color.rgb(47, 51, 56);
    private static final int ORANGE = Color.rgb(255, 126, 43);
    private static final int WHITE = Color.rgb(242, 243, 244);
    private static final int MUTED = Color.rgb(157, 164, 171);

    private final List<ApplicationInfo> launchableApps = new ArrayList<>();
    private LinearLayout root;
    private LinearLayout appResults;
    private boolean showingDrawer = false;

    private int dp(float n) {
        return (int) (n * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(Color.rgb(9, 11, 13));
        refreshApps();
        showHome();
    }

    @Override protected void onResume() {
        super.onResume();
        refreshApps();
    }

    @Override public void onBackPressed() {
        if (showingDrawer) showHome();
        else super.onBackPressed();
    }

    private void refreshApps() {
        PackageManager pm = getPackageManager();
        launchableApps.clear();
        for (ApplicationInfo info : pm.getInstalledApplications(PackageManager.GET_META_DATA)) {
            if (!getPackageName().equals(info.packageName) &&
                pm.getLaunchIntentForPackage(info.packageName) != null) {
                launchableApps.add(info);
            }
        }
        Collections.sort(launchableApps, new Comparator<ApplicationInfo>() {
            @Override public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString().compareToIgnoreCase(
                    pm.getApplicationLabel(b).toString());
            }
        });
    }

    private void setupRoot() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(16));
        root.setBackgroundColor(BG);
        setContentView(root);
    }

    private void showHome() {
        showingDrawer = false;
        setupRoot();

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = label("N E X U S   5 0", 12, ORANGE, true);
        top.addView(brand, new LinearLayout.LayoutParams(0, dp(38), 1));
        TextView settings = label("•••", 22, MUTED, true);
        settings.setGravity(Gravity.CENTER);
        settings.setBackground(shape(SURFACE, Color.rgb(68, 73, 79), 13));
        top.addView(settings, new LinearLayout.LayoutParams(dp(42), dp(38)));
        settings.setOnClickListener(v -> openSettingsMenu());
        root.addView(top);

        TextView clock = label(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()),
                48, WHITE, true);
        LinearLayout.LayoutParams clockLp = new LinearLayout.LayoutParams(-1, dp(65));
        clockLp.topMargin = dp(22);
        root.addView(clock, clockLp);

        TextView date = label(new SimpleDateFormat("EEEE  •  d MMMM", Locale.getDefault())
                .format(new Date()).toUpperCase(Locale.getDefault()), 10, MUTED, true);
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(-1, dp(26));
        dateLp.bottomMargin = dp(22);
        root.addView(date, dateLp);

        LinearLayout status = new LinearLayout(this);
        status.setGravity(Gravity.CENTER_VERTICAL);
        status.setPadding(dp(15), 0, dp(15), 0);
        status.setBackground(shape(SURFACE, Color.rgb(62, 67, 73), 15));
        TextView statusLeft = label("TITANIUM INTERFACE", 10, WHITE, true);
        status.addView(statusLeft, new LinearLayout.LayoutParams(0, dp(46), 1));
        status.addView(label("● READY", 9, ORANGE, true));
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, dp(46));
        statusLp.bottomMargin = dp(22);
        root.addView(status, statusLp);

        TextView favTitle = label("FAVOURITES", 10, ORANGE, true);
        LinearLayout.LayoutParams favLp = new LinearLayout.LayoutParams(-1, dp(25));
        favLp.bottomMargin = dp(8);
        root.addView(favTitle, favLp);

        GridLayout favourites = new GridLayout(this);
        favourites.setColumnCount(4);
        List<ApplicationInfo> featured = getFeatured();
        for (ApplicationInfo info : featured) favourites.addView(appTile(info, false));
        root.addView(favourites, new LinearLayout.LayoutParams(-1, 0, 1));

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(58, 62, 67));
        root.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(0, dp(12), 0, 0);
        TextView all = dockItem("▦", "ALL APPS");
        TextView prefs = dockItem("⚙", "SETTINGS");
        TextView wall = dockItem("◈", "WALLPAPER");
        dock.addView(all, new LinearLayout.LayoutParams(0, dp(62), 1));
        dock.addView(prefs, new LinearLayout.LayoutParams(0, dp(62), 1));
        dock.addView(wall, new LinearLayout.LayoutParams(0, dp(62), 1));
        root.addView(dock);
        all.setOnClickListener(v -> showDrawer());
        prefs.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_SETTINGS)));
        wall.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_SET_WALLPAPER)));
    }

    private List<ApplicationInfo> getFeatured() {
        List<ApplicationInfo> out = new ArrayList<>();
        String[] preferred = {
            "com.google.android.dialer", "com.google.android.apps.messaging",
            "com.android.chrome", "com.google.android.youtube",
            "com.google.android.gm", "com.google.android.apps.photos",
            "com.google.android.apps.maps", "com.android.settings"
        };
        for (String pkg : preferred) {
            for (ApplicationInfo a : launchableApps) {
                if (pkg.equals(a.packageName) && !out.contains(a)) out.add(a);
            }
        }
        for (ApplicationInfo a : launchableApps) {
            if (out.size() == 8) break;
            if (!out.contains(a)) out.add(a);
        }
        return out;
    }

    private View appTile(ApplicationInfo info, boolean compact) {
        PackageManager pm = getPackageManager();
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(3), dp(6), dp(3), dp(6));

        FrameLayout iconPlate = new FrameLayout(this);
        iconPlate.setBackground(shape(SURFACE_HI, Color.rgb(91, 96, 102), 16));
        iconPlate.setElevation(dp(5));
        ImageView icon = new ImageView(this);
        try { icon.setImageDrawable(pm.getApplicationIcon(info)); } catch (Exception ignored) {}
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iconPlate.addView(icon, new FrameLayout.LayoutParams(dp(35), dp(35), Gravity.CENTER));
        int side = compact ? 54 : 58;
        tile.addView(iconPlate, new LinearLayout.LayoutParams(dp(side), dp(side)));

        TextView name = label(pm.getApplicationLabel(info).toString(), compact ? 9 : 9, WHITE, false);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(1);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(-1, dp(25));
        nameLp.topMargin = dp(5);
        tile.addView(name, nameLp);

        tile.setOnClickListener(v -> launch(info));
        tile.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle(pm.getApplicationLabel(info))
                .setItems(new String[]{"Open", "App info"}, (dialog, which) -> {
                    if (which == 0) launch(info);
                    else {
                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        i.setData(Uri.parse("package:" + info.packageName));
                        startActivity(i);
                    }
                }).show();
            return true;
        });
        return tile;
    }

    private TextView dockItem(String glyph, String caption) {
        TextView t = label(glyph + "\n" + caption, 10, WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(shape(SURFACE, Color.rgb(62, 67, 73), 14));
        return t;
    }

    private void showDrawer() {
        showingDrawer = true;
        setupRoot();

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = label("‹", 32, ORANGE, true);
        back.setGravity(Gravity.CENTER);
        header.addView(back, new LinearLayout.LayoutParams(dp(40), dp(44)));
        back.setOnClickListener(v -> showHome());
        header.addView(label("APPLICATIONS", 13, WHITE, true));
        root.addView(header);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setTextColor(WHITE);
        search.setHintTextColor(MUTED);
        search.setHint("Search installed apps");
        search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackground(shape(SURFACE, Color.rgb(75, 80, 86), 14));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(-1, dp(48));
        searchLp.topMargin = dp(10);
        searchLp.bottomMargin = dp(12);
        root.addView(search, searchLp);

        ScrollView scroll = new ScrollView(this);
        appResults = new LinearLayout(this);
        appResults.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appResults);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        populateApps("");
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                populateApps(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable e) {}
        });
    }

    private void populateApps(String query) {
        appResults.removeAllViews();
        PackageManager pm = getPackageManager();
        String q = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        int count = 0;
        for (ApplicationInfo info : launchableApps) {
            String name = pm.getApplicationLabel(info).toString();
            if (!name.toLowerCase(Locale.ROOT).contains(q)) continue;
            grid.addView(appTile(info, true));
            count++;
        }
        if (count == 0) {
            TextView empty = label("No matching apps", 13, MUTED, false);
            appResults.addView(empty);
        } else appResults.addView(grid);
    }

    private void launch(ApplicationInfo info) {
        Intent i = getPackageManager().getLaunchIntentForPackage(info.packageName);
        if (i != null) startActivity(i);
    }

    private void openSettingsMenu() {
        new AlertDialog.Builder(this)
            .setTitle("NEXUS 50")
            .setItems(new String[]{"Android settings", "Wallpaper", "NEXUS app info"},
                (dialog, which) -> {
                    if (which == 0) startActivity(new Intent(Settings.ACTION_SETTINGS));
                    else if (which == 1) startActivity(new Intent(Intent.ACTION_SET_WALLPAPER));
                    else {
                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        i.setData(Uri.parse("package:" + getPackageName()));
                        startActivity(i);
                    }
                }).show();
    }
}
