package com.nusacraft.game;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.Intent;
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
import android.webkit.WebResourceResponse;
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
    private boolean showingOffline = false;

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
            @JavascriptInterface public void contactAdmin() {
                runOnUiThread(() -> {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/6289668590244"))); }
                    catch (Exception e) { Toast.makeText(MainActivity.this, "WhatsApp tidak tersedia", Toast.LENGTH_SHORT).show(); }
                });
            }
        }, "AndroidApp");

        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView v, String url, android.graphics.Bitmap favicon) {
                showingOffline = false;
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) showMaintenance();
            }
            @Override public void onReceivedHttpError(WebView v, WebResourceRequest r, WebResourceResponse response) {
                if (r.isForMainFrame() && response != null && response.getStatusCode() >= 500) showMaintenance();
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

    private void load() {
        showingOffline = false;
        web.loadUrl(serverUrl());
    }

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

    private void showMaintenance() {
        if (showingOffline) return;
        showingOffline = true;
        String html = "<!doctype html><html><head><meta name='viewport' content='width=device-width, initial-scale=1, maximum-scale=1'>"
            + "<meta name='theme-color' content='#071b20'><style>"
            + "*{box-sizing:border-box}body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;"
            + "padding:26px;background:radial-gradient(circle at 50% 0%,#17434a 0,#0b252b 48%,#061519 100%);"
            + "color:#f6f1d9;font-family:Arial,sans-serif;text-align:center}"
            + ".card{width:100%;max-width:460px;padding:34px 24px;border:1px solid #ffffff20;border-radius:26px;"
            + "background:#102d33dd;box-shadow:0 22px 70px #0008}"
            + ".logo{width:76px;height:76px;margin:0 auto 22px;border-radius:24px;display:grid;place-items:center;"
            + "background:linear-gradient(145deg,#e9c879,#b8873c);color:#10252a;font-size:36px;font-weight:bold}"
            + "h1{font-size:26px;margin:0 0 12px}p{font-size:15px;line-height:1.65;color:#c3d5d2;margin:0 0 24px}"
            + ".status{display:inline-flex;align-items:center;gap:8px;margin-bottom:20px;padding:8px 13px;"
            + "border-radius:99px;background:#f0b45b1c;color:#f4c77c;font-size:12px;font-weight:bold;letter-spacing:.5px}"
            + ".dot{width:8px;height:8px;border-radius:50%;background:#eab45d;box-shadow:0 0 12px #eab45d}"
            + "button{width:100%;border:0;border-radius:14px;padding:15px;margin-top:10px;font-size:16px;font-weight:bold}"
            + ".retry{background:#e7c477;color:#17282b}.contact{background:#ffffff12;color:#f6f1d9;border:1px solid #ffffff25}"
            + ".foot{font-size:11px;color:#829d9c;margin-top:22px;margin-bottom:0}"
            + "</style></head><body><main class='card'><div class='logo'>N</div>"
            + "<div class='status'><span class='dot'></span> SERVER TIDAK TERSEDIA</div>"
            + "<h1>NusaCraft sedang istirahat</h1>"
            + "<p>Server game sedang maintenance atau belum dapat dijangkau. Tenang, data akun dan progres permainanmu tetap tersimpan di server.</p>"
            + "<button class='retry' onclick='retryNow()'>Coba Hubungkan Lagi</button>"
            + "<button class='contact' onclick='AndroidApp.contactAdmin()'>Kontak Darurat Admin</button>"
            + "<p class='foot'>NusaCraft • Koneksi akan diperiksa kembali otomatis.</p></main>"
            + "<script>function retryNow(){document.querySelector('.retry').innerText='Menghubungkan...';AndroidApp.retry();}"
            + "setTimeout(function(){if(window.AndroidApp)AndroidApp.retry()},15000);</script></body></html>";
        web.loadDataWithBaseURL("https://nusacraft.local/", html, "text/html", "UTF-8", null);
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
