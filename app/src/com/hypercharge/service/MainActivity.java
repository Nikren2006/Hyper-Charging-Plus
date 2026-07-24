package com.hypercharge.service;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.widget.Toast;
import android.os.Environment;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Properties;

public class MainActivity extends Activity {
    private WebView web;
    private File cfg;
    private Properties props = new Properties();
    private long lastSave = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new JsBridge(), "AndroidInterface");
        setContentView(web);
        cfg = new File(Environment.getExternalStorageDirectory(), "hypercharge_settings.cfg");
        if (!cfg.exists()) copyAsset("thermal_tiers.cfg", cfg);
        loadProps();
        web.loadUrl("file:///android_asset/webview_settings.html");
    }

    private void loadProps() {
        try {
            props.clear();
            FileReader r = new FileReader(cfg);
            props.load(r);
            r.close();
        } catch (Exception ignored) {
        }
    }

    private void writeProp(String k, String v) {
        try {
            if (!cfg.exists()) {
                cfg.createNewFile();
                loadProps();
            }
            props.setProperty(k, v);
            FileWriter fw = new FileWriter(cfg, false);
            props.store(fw, "Updated by Hyper Charging+ Settings");
            fw.close();
            loadProps();
        } catch (Exception ignored) {
        }
    }

    private void migrateWhitelist(String json) {
        org.json.JSONObject obj;
        try { obj = new org.json.JSONObject(json); }
        catch (Exception e) { return; }
        String[] mapping = {
            "ULTRA","TIER_ULTRA_ENABLED",
            "COOL","TIER_COOL_ENABLED",
            "COOL_LOW","TIER_COOL_LOW_ENABLED",
            "NORMAL","TIER_NORMAL_ENABLED",
            "NORMAL_LOW","TIER_NORMAL_LOW_ENABLED",
            "WARM_LOW","TIER_WARM_LOW_ENABLED",
            "WARM_LIGHT","TIER_WARM_LIGHT_ENABLED",
            "WARM","TIER_WARM_ENABLED",
            "WARM_HIGH","TIER_WARM_HIGH_ENABLED",
            "HOT","TIER_HOT_ENABLED",
            "VERY_HOT","TIER_VERY_HOT_ENABLED",
            "CRITICAL","TIER_CRITICAL_ENABLED"
        };
        for (int i = 0; i < mapping.length; i += 2) {
            String key = mapping[i];
            String valKey = mapping[i+1];
            int v = obj.optInt(key, -1);
            if (v >= 0) {
                writeProp(valKey, String.valueOf(v));
            }
        }
    }

    private void copyAsset(String name, File out) {
        try {
            java.io.InputStream is = getAssets().open(name);
            java.io.OutputStream os = new java.io.FileOutputStream(out);
            byte[] b = new byte[8192];
            int n;
            while ((n = is.read(b)) > 0) os.write(b, 0, n);
            os.close(); is.close();
        } catch (Exception ignored) {
        }
    }

    private class JsBridge {
        @JavascriptInterface
        public void applySettings(String json) {
            lastSave = System.currentTimeMillis();
            runOnUiThread(() -> {
                migrateWhitelist(json);
                try {
                    Toast.makeText(MainActivity.this, "Settings saved", Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {
                }
            });
        }
    }
}


    private void loadProps() {
        try {
            props.clear();
            FileReader r = new FileReader(cfg);
            props.load(r);
            r.close();
        } catch (Exception ignored) {
        }
    }

    private void writeProp(String k, String v) {
        try {
            java.io.FileWriter fw = new java.io.FileWriter(cfg, true);
            fw.write(k + "=" + v + "\n");
            fw.close();
        } catch (Exception ignored) {
        }
    }

    private void migrateWhitelist(String json) {
        org.json.JSONObject obj;
        try { obj = new org.json.JSONObject(json); }
        catch (Exception e) { return; }
        loadProps();
        String[] mapping = {
          "ULTRA","TIER_ULTRA_ENABLED",
          "COOL","TIER_COOL_ENABLED",
          "COOL_LOW","TIER_COOL_LOW_ENABLED",
          "NORMAL","TIER_NORMAL_ENABLED",
          "NORMAL_LOW","TIER_NORMAL_LOW_ENABLED",
          "WARM_LOW","TIER_WARM_LOW_ENABLED",
          "WARM_LIGHT","TIER_WARM_LIGHT_ENABLED",
          "WARM","TIER_WARM_ENABLED",
          "WARM_HIGH","TIER_WARM_HIGH_ENABLED",
          "HOT","TIER_HOT_ENABLED",
          "VERY_HOT","TIER_VERY_HOT_ENABLED",
          "CRITICAL","TIER_CRITICAL_ENABLED"
        };
        for (int i = 0; i < mapping.length; i += 2) {
            String key = mapping[i];
            String valKey = mapping[i+1];
            int v = obj.optInt(key, -1);
            if (v >= 0) {
                writeProp(valKey, String.valueOf(v));
            }
        }
        loadProps();
    }

    private void copyAsset(String name, File out) {
        try {
            java.io.InputStream is = getAssets().open(name);
            java.io.OutputStream os = new java.io.FileOutputStream(out);
            byte[] b = new byte[8192];
            int n;
            while ((n = is.read(b)) > 0) os.write(b, 0, n);
            os.close(); is.close();
        } catch (Exception ignored) {
        }
    }

    private class JsBridge {
        @JavascriptInterface
        public void applySettings(String json) {
            lastSave = System.currentTimeMillis();
            runOnUiThread(() -> {
                migrateWhitelist(json);
                try {
                    Toast.makeText(MainActivity.this, "Settings saved", Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {
                }
            });
        }
    }
}
