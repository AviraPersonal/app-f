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

        @JavascriptInterface
        public String searchYoutube(String query) {
            JSONArray results = new JSONArray();
            HttpURLConnection conn = null;
            try {
                String encoded = URLEncoder.encode(query + " karaoke", "UTF-8");
                URL url = new URL("https://www.youtube.com/results?search_query=" + encoded);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36");
                conn.setRequestProperty("Accept-Language", "id-ID,id;q=0.9,en-US;q=0.8,en;q=0.7");

                int code = conn.getResponseCode();
                if (code >= 200 && code < 300) {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
                    String html = sb.toString();
                    String marker = "var ytInitialData = ";
                    int start = html.indexOf(marker);
                    if (start == -1) {
                        marker = "window[\"ytInitialData\"] = ";
                        start = html.indexOf(marker);
                    }
                    if (start != -1) {
                        start += marker.length();
                        int end = html.indexOf(";</script>", start);
                        if (end != -1) {
                            JSONObject root = new JSONObject(html.substring(start, end).trim());
                            extractYtVideos(root, results, 0);
                        }
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
            return results.toString();
        }

        private void extractYtVideos(Object node, JSONArray out, int depth) {
            if (node == null || depth > 18 || out.length() >= 20) return;
            try {
                if (node instanceof JSONObject) {
                    JSONObject obj = (JSONObject) node;
                    if (obj.has("videoRenderer")) {
                        JSONObject vr = obj.getJSONObject("videoRenderer");
                        String vid = vr.optString("videoId", "");
                        String title = "";
                        JSONObject tObj = vr.optJSONObject("title");
                        if (tObj != null) {
                            JSONArray runs = tObj.optJSONArray("runs");
                            if (runs != null && runs.length() > 0) {
                                title = runs.getJSONObject(0).optString("text", "");
                            } else {
                                title = tObj.optString("simpleText", "");
                            }
                        }
                        String author = "";
                        JSONObject oObj = vr.optJSONObject("ownerText");
                        if (oObj != null && oObj.has("runs")) {
                            author = oObj.getJSONArray("runs").getJSONObject(0).optString("text", "");
                        }
                        String dur = "";
                        JSONObject lObj = vr.optJSONObject("lengthText");
                        if (lObj != null) dur = lObj.optString("simpleText", "");

                        if (!vid.isEmpty() && !title.isEmpty()) {
                            JSONObject item = new JSONObject();
                            item.put("id", vid);
                            item.put("title", title);
                            item.put("author", author);
                            item.put("duration", dur);
                            out.put(item);
                            return;
                        }
                    }
                    Iterator<String> keys = obj.keys();
                    while (keys.hasNext()) {
                        extractYtVideos(obj.opt(keys.next()), out, depth + 1);
                    }
                } else if (node instanceof JSONArray) {
                    JSONArray arr = (JSONArray) node;
                    for (int i = 0; i < arr.length(); i++) {
                        extractYtVideos(arr.opt(i), out, depth + 1);
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    public static class NativeWsBridge {
        private final WebView webView;
        private volatile Socket socket;
        private volatile OutputStream outStream;
        private volatile boolean running = false;
        private volatile String currentHost = "";
        private volatile int currentPort = 8081;

        public NativeWsBridge(WebView webView) {
            this.webView = webView;
        }

        @JavascriptInterface
        public void connect(String host, int port) {
            close();
            this.currentHost = host;
            this.currentPort = port;
            this.running = true;

            new Thread(() -> {
                while (running) {
                    try {
                        Socket s = new Socket();
                        s.connect(new InetSocketAddress(currentHost, currentPort), 3500);
                        s.setKeepAlive(true);
                        socket = s;

                        InputStream rawIn = s.getInputStream();
                        OutputStream rawOut = s.getOutputStream();
                        outStream = rawOut;

                        byte[] nonce = new byte[16];
                        new SecureRandom().nextBytes(nonce);
                        String wsKey = Base64.encodeToString(nonce, Base64.NO_WRAP);

                        String handshake =
                                "GET / HTTP/1.1\r\n" +
                                "Host: " + currentHost + ":" + currentPort + "\r\n" +
                                "Upgrade: websocket\r\n" +
                                "Connection: Upgrade\r\n" +
                                "Sec-WebSocket-Key: " + wsKey + "\r\n" +
                                "Sec-WebSocket-Version: 13\r\n\r\n";
                        rawOut.write(handshake.getBytes("UTF-8"));
                        rawOut.flush();

                        ByteArrayOutputStream headerBuf = new ByteArrayOutputStream();
                        int prev3 = 0, prev2 = 0, prev1 = 0, cur;
                        while ((cur = rawIn.read()) != -1) {
                            headerBuf.write(cur);
                            if (prev3 == '\r' && prev2 == '\n' && prev1 == '\r' && cur == '\n') break;
                            prev3 = prev2;
                            prev2 = prev1;
                            prev1 = cur;
                        }

                        String headerStr = headerBuf.toString("UTF-8");
                        if (!headerStr.contains("101")) {
                            notifyState(false, "WS gagal: " + headerStr.split("\r\n")[0]);
                            s.close();
                            Thread.sleep(4000);
                            continue;
                        }

                        notifyState(true, "WS terhubung ke " + currentHost + ":" + currentPort);

                        DataInputStream dis = new DataInputStream(rawIn);
                        ByteArrayOutputStream msgBuf = new ByteArrayOutputStream();

                        while (running && !s.isClosed()) {
                            int b0 = dis.readUnsignedByte();
                            boolean fin = (b0 & 0x80) != 0;
                            int opcode = b0 & 0x0F;

                            int b1 = dis.readUnsignedByte();
                            boolean masked = (b1 & 0x80) != 0;
                            long len = b1 & 0x7F;
                            if (len == 126) len = dis.readUnsignedShort();
                            else if (len == 127) len = dis.readLong();

                            byte[] mask = new byte[4];
                            if (masked) dis.readFully(mask);

                            byte[] payload = new byte[(int) len];
                            dis.readFully(payload);
                            if (masked) {
                                for (int i = 0; i < payload.length; i++) payload[i] ^= mask[i % 4];
                            }

                            if (opcode == 0x8) break;
                            else if (opcode == 0x9) sendFrame(0x8A, payload);
                            else if (opcode == 0x1 || opcode == 0x0) {
                                msgBuf.write(payload);
                                if (fin) {
                                    String text = msgBuf.toString("UTF-8");
                                    msgBuf.reset();
                                    notifyMessage(text);
                                }
                            }
                        }
                    } catch (Exception e) {
                        notifyState(false, "WS putus: " + (e.getMessage() != null ? e.getMessage() : "error"));
                    }

                    try { if (socket != null) socket.close(); } catch (Exception ignored) {}
                    if (running) {
                        try { Thread.sleep(4000); } catch (InterruptedException ignored) {}
                    }
                }
            }).start();
        }

        @JavascriptInterface
        public void send(String text) {
            new Thread(() -> {
                try { sendFrame(0x81, text.getBytes("UTF-8")); } catch (Exception ignored) {}
            }).start();
        }

        private synchronized void sendFrame(int firstByte, byte[] data) throws Exception {
            if (outStream == null) return;
            byte[] mask = new byte[4];
            new SecureRandom().nextBytes(mask);

            ByteArrayOutputStream frame = new ByteArrayOutputStream();
            frame.write(firstByte);
            int len = data.length;
            if (len <= 125) {
                frame.write(0x80 | len);
            } else if (len <= 65535) {
                frame.write(0x80 | 126);
                frame.write((len >> 8) & 0xFF);
                frame.write(len & 0xFF);
            } else {
                frame.write(0x80 | 127);
                for (int i = 7; i >= 0; i--) frame.write((int) (((long) len >> (8 * i)) & 0xFF));
            }
            frame.write(mask);
            for (int i = 0; i < data.length; i++) frame.write(data[i] ^ mask[i % 4]);
            outStream.write(frame.toByteArray());
            outStream.flush();
        }

        @JavascriptInterface
        public void close() {
            running = false;
            try { if (socket != null) socket.close(); } catch (Exception ignored) {}
            socket = null;
            outStream = null;
        }

        private void notifyState(boolean connected, String info) {
            final String js = "if(window.onNativeWsState)window.onNativeWsState(" + connected + "," + JSONObject.quote(info) + ");";
            webView.post(() -> webView.evaluateJavascript(js, null));
        }

        private void notifyMessage(String text) {
            final String js = "if(window.onNativeWsMessage)window.onNativeWsMessage(" + JSONObject.quote(text) + ");";
            webView.post(() -> webView.evaluateJavascript(js, null));
        }
    }
}
