package id.prosolutionbatam.iplayktvremote;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private TextView nativeBanner;
    private NativeWsBridge wsBridge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        root.setBackgroundColor(Color.parseColor("#121020"));
        root.setFitsSystemWindows(true);

        nativeBanner = new TextView(this);
        nativeBanner.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        nativeBanner.setBackgroundColor(Color.parseColor("#312e81"));
        nativeBanner.setTextColor(Color.WHITE);
        nativeBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        nativeBanner.setPadding(24, 18, 24, 18);
        nativeBanner.setText("Memuat antarmuka iPLAY...");
        root.addView(nativeBanner);

        webView = new WebView(this);
        webView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f));
        webView.setBackgroundColor(Color.parseColor("#121020"));
        root.addView(webView);
        setContentView(root);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);

        wsBridge = new NativeWsBridge(webView);
        webView.addJavascriptInterface(new NativeHttpBridge(), "NativeHttp");
        webView.addJavascriptInterface(wsBridge, "NativeWs");
        webView.addJavascriptInterface(new NativeUiBridge(), "NativeUi");

        webView.setWebViewClient(new WebViewClient() {
            @SuppressWarnings("deprecation")
            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                nativeBanner.setBackgroundColor(Color.parseColor("#991b1b"));
                nativeBanner.setText("WebView Error: " + description);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(PermissionRequest request) {
                request.grant(request.getResources());
            }
        });

        int assetSize = getAssetByteSize("index.html");
        if (assetSize > 1500) {
            nativeBanner.setText("Menjalankan iPLAY (" + assetSize + " bytes)...");
            webView.loadUrl("file:///android_asset/index.html");
        } else {
            String files = "kosong";
            try {
                String[] list = getAssets().list("");
                if (list != null) files = Arrays.toString(list);
            } catch (Exception ignored) {}
            nativeBanner.setBackgroundColor(Color.parseColor("#991b1b"));
            nativeBanner.setText("ERROR: index.html berukuran " + assetSize + " bytes. Isi folder assets: " + files);
        }
    }

    private int getAssetByteSize(String path) {
        try (InputStream is = getAssets().open(path);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
            return bos.size();
        } catch (Exception e) {
            return -1;
        }
    }

    public class NativeUiBridge {
        @JavascriptInterface
        public void hideBanner() {
            runOnUiThread(() -> nativeBanner.setVisibility(View.GONE));
        }
    }

    @Override
    protected void onDestroy() {
        if (wsBridge != null) wsBridge.close();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    public static class NativeHttpBridge {
        @JavascriptInterface
        public String request(String method, String urlString, String jsonBody) {
            JSONObject result = new JSONObject();
            HttpURLConnection conn = null;
            try {
                URL url = new URL(urlString);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod(method);
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(4500);
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty("Connection", "keep-alive");

                if ("POST".equalsIgnoreCase(method) && jsonBody != null) {
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    byte[] out = jsonBody.getBytes("UTF-8");
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(out);
                    }
                }

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                StringBuilder sb = new StringBuilder();
                if (is != null) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
                }

                result.put("ok", code >= 200 && code < 300);
                result.put("status", code);
                result.put("body", sb.toString());
            } catch (Exception e) {
                try {
                    result.put("ok", false);
                    result.put("status", 0);
                    result.put("body", e.getMessage() != null ? e.getMessage() : "Connection error");
                } catch (Exception ignored) {}
            } finally {
                if (conn != null) conn.disconnect();
            }
            return result.toString();
        }

        @
