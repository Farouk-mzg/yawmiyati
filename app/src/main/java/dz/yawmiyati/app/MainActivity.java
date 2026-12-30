package dz.yawmiyati.app;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "Native");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        Reminder.schedule(this);
    }

    @Override protected void onResume() {
        super.onResume();
        web.evaluateJavascript("window.onAppResume && window.onAppResume()", null);
    }

    class Bridge {
        @JavascriptInterface public String load(String k) { return Store.get(MainActivity.this, k); }
        @JavascriptInterface public void save(String k, String v) { Store.put(MainActivity.this, k, v); }
        @JavascriptInterface public void refresh() { Widgets.refresh(MainActivity.this); }
        @JavascriptInterface public void schedule() { Reminder.schedule(MainActivity.this); }
        @JavascriptInterface public void askGemini(String prompt) { new Thread(() -> gemini(prompt)).start(); }
    }

    private void gemini(String prompt) {
        boolean ok = false;
        String text;
        try {
            String model = Store.get(this, "gemini_model");
            if (model.isEmpty()) model = "gemini-flash-latest";
            HttpURLConnection h = (HttpURLConnection) new URL(
                "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent").openConnection();
            h.setConnectTimeout(15000);
            h.setReadTimeout(30000);
            h.setRequestMethod("POST");
            h.setRequestProperty("Content-Type", "application/json");
            h.setRequestProperty("x-goog-api-key", Store.get(this, "gemini_key"));
            h.setDoOutput(true);
            JSONObject body = new JSONObject().put("contents", new JSONArray().put(
                new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", prompt)))));
            try (OutputStream o = h.getOutputStream()) { o.write(body.toString().getBytes("UTF-8")); }
            int code = h.getResponseCode();
            if (code != 200) throw new Exception("HTTP " + code);
            try (InputStream in = h.getInputStream(); Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A")) {
                text = new JSONObject(s.next()).getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text").trim();
            }
            ok = true;
        } catch (Exception e) {
            text = String.valueOf(e.getMessage());
        }
        String js = "window.onGemini(" + ok + "," + JSONObject.quote(text) + ")";
        runOnUiThread(() -> web.evaluateJavascript(js, null));
    }
}
