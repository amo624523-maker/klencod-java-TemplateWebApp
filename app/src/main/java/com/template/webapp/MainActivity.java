package com.template.webapp;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setDatabaseEnabled(true);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        // القيم الافتراضية في حال لم يوجد config.json
        String mode = "local";
        String targetUrl = "https://example.com";
        boolean allowZoom = false;

        try {
            InputStream is = getAssets().open("config.json");
            byte[] buffer = new byte[is.available()];
            is.read(buffer);
            is.close();
            String jsonStr = new String(buffer, StandardCharsets.UTF_8);
            JSONObject obj = new JSONObject(jsonStr);

            if (obj.has("mode")) mode = obj.getString("mode");
            if (obj.has("url")) targetUrl = obj.getString("url");
            if (obj.has("allowZoom")) allowZoom = obj.getBoolean("allowZoom");
        } catch (Exception e) {
            // إذا تعذرت قراءة config.json، سيعمل بالوضع المحلي الافتراضي
        }

        settings.setBuiltInZoomControls(allowZoom);
        settings.setDisplayZoomControls(false);

        if ("url".equalsIgnoreCase(mode) && targetUrl != null && !targetUrl.trim().isEmpty()) {
            webView.loadUrl(targetUrl.trim());
        } else {
            webView.loadUrl("file:///android_asset/index.html");
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
