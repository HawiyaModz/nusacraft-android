package com.nusacraft.game;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private static final int REQ_MIC = 7;
    private WebView web;
    private PermissionRequest pendingRequest;
    private long lastBack = 0;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0b1f22"));
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false); // suara game & voice langsung jalan
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        s.setUserAgentString(s.getUserAgentString() + " NusaCraftApp/1.0");

        web.addJavascriptInterface(new Object() {
            @JavascriptInterface public void changeServer() { runOnUiThread(() -> askServer()); }
            @JavascriptInterface public void retry() { runOnUiThread(() -> load()); }
        }, "AndroidApp");

        web.setWebViewClient(new WebViewClient() {
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) showError();
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(() -> {
                    boolean wantsMic = false;
                    for (String r : request.getResources()) if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)) wantsMic = true;
                    if (!sameHost(request.getOrigin())) { request.deny(); return; }
                    if (wantsMic && ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                        pendingRequest = request;
                        ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
                    } else {
                        request.grant(request.getResources());
                    }
                });
            }
        });

        immersive();
        if (serverUrl().contains("GANTI")) askServer(); else load();
    }

    private SharedPreferences prefs() { return getSharedPreferences("nusa", MODE_PRIVATE); }
    private String serverUrl() { return prefs().getString("url", getString(R.string.game_url)); }

    private boolean sameHost(Uri origin) {
        try { return origin != null && Uri.parse(serverUrl()).getHost().equalsIgnoreCase(origin.getHost()); }
        catch (Exception e) { return false; }
    }

    private void load() { web.loadUrl(serverUrl()); }

    private void askServer() {
        final EditText input = new EditText(this);
        input.setHint("https://alamat-servermu");
        input.setText(serverUrl().contains("GANTI") ? "https://" : serverUrl());
        new AlertDialog.Builder(this)
            .setTitle("Alamat server NusaCraft")
            .setMessage("Gunakan alamat HTTPS agar voice (mikrofon) bisa dipakai.")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("Simpan & Main", (d, w) -> {
                String u = input.getText().toString().trim();
                if (!u.startsWith("http")) u = "https://" + u;
                prefs().edit().putString("url", u).apply();
                load();
            })
            .show();
    }

    private void showError() {
        String html = "<html><body style='background:#0b1f22;color:#fff3d1;font-family:sans-serif;text-align:center;padding-top:12vh'>"
            + "<h2>Tidak bisa terhubung ke server</h2><p>Periksa internet atau alamat server.</p>"
            + "<button style='font-size:18px;padding:12px 24px;margin:8px' onclick='AndroidApp.retry()'>Coba Lagi</button>"
            + "<button style='font-size:18px;padding:12px 24px;margin:8px' onclick='AndroidApp.changeServer()'>Ganti Alamat Server</button></body></html>";
        web.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == REQ_MIC && pendingRequest != null) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) pendingRequest.grant(pendingRequest.getResources());
            else { pendingRequest.deny(); Toast.makeText(this, "Izin mikrofon ditolak, voice tidak aktif.", Toast.LENGTH_LONG).show(); }
            pendingRequest = null;
        }
    }

    @SuppressWarnings("deprecation")
    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) { super.onWindowFocusChanged(hasFocus); if (hasFocus) immersive(); }
    @Override protected void onPause() { super.onPause(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
    @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }

    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() {
        long now = System.currentTimeMillis();
        if (now - lastBack < 2000) super.onBackPressed();
        else { lastBack = now; Toast.makeText(this, "Tekan sekali lagi untuk keluar", Toast.LENGTH_SHORT).show(); }
    }
}
