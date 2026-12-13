package com.randomjump.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "random_jump_prefs";
    private static final String KEY_PACKAGES = "selected_packages";

    private SharedPreferences prefs;
    private AppAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        Set<String> selected = prefs.getStringSet(KEY_PACKAGES, new HashSet<>());
        if (selected == null) selected = new HashSet<>();

        if (!selected.isEmpty()) {
            launchRandom(selected);
            return;
        }

        // First-time setup UI
        setContentView(R.layout.activity_main);
        setupRecyclerView();
        setupButtons();
    }

    private void setupRecyclerView() {
        List<AppInfo> apps = getLaunchableApps();
        adapter = new AppAdapter(apps);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupButtons() {
        findViewById(R.id.btnSelectAll).setOnClickListener(v -> adapter.selectAll());
        findViewById(R.id.btnClear).setOnClickListener(v -> adapter.clearSelection());
        findViewById(R.id.btnSave).setOnClickListener(v -> {
            Set<String> selected = adapter.getSelectedPackages();
            if (selected.isEmpty()) {
                Toast.makeText(this, R.string.empty_selection, Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putStringSet(KEY_PACKAGES, selected).apply();
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
            launchRandom(selected);
        });
    }

    private void launchRandom(Set<String> packages) {
        List<String> valid = new ArrayList<>();
        for (String pkg : packages) {
            if (isLaunchable(pkg)) {
                valid.add(pkg);
            }
        }

        if (valid.isEmpty()) {
            // All previously selected apps are gone → reset to setup
            prefs.edit().remove(KEY_PACKAGES).apply();
            recreate();
            return;
        }

        String target = valid.get(new Random().nextInt(valid.size()));
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(target);
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launchIntent);
        }
        finish();
    }

    private boolean isLaunchable(String packageName) {
        try {
            return getPackageManager().getLaunchIntentForPackage(packageName) != null;
        } catch (Exception e) {
            return false;
        }
    }

    private List<AppInfo> getLaunchableApps() {
        PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL);

        String myPackage = getPackageName();
        List<AppInfo> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (ResolveInfo ri : resolveInfos) {
            if (ri.activityInfo == null || ri.activityInfo.applicationInfo == null) continue;
            String pkg = ri.activityInfo.applicationInfo.packageName;
            if (pkg.equals(myPackage) || seen.contains(pkg)) continue;
            seen.add(pkg);

            String label = ri.activityInfo.applicationInfo.loadLabel(pm).toString();
            Drawable icon = ri.activityInfo.applicationInfo.loadIcon(pm);
            result.add(new AppInfo(pkg, label, icon));
        }

        Collections.sort(result, (a, b) -> a.label.toLowerCase().compareTo(b.label.toLowerCase()));
        return result;
    }

    public static class AppInfo {
        public final String packageName;
        public final String label;
        public final Drawable icon;

        public AppInfo(String packageName, String label, Drawable icon) {
            this.packageName = packageName;
            this.label = label;
            this.icon = icon;
        }
    }
}
