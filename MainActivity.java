package com.abo.mlbb;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        WebView webView = new WebView(this);
        setContentView(webView);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        
        webView.addJavascriptInterface(new WebAppInterface(), "Android");
        webView.setWebViewClient(new WebViewClient());
        
        webView.loadUrl("file:///android_asset/home.html");
    }

    public class WebAppInterface {
        
        // App Start karne ke liye
        @JavascriptInterface
        public void startOverlay(String apiKey, String username) {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(MainActivity.this)) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivityForResult(intent, 1001);
                    Toast.makeText(MainActivity.this, "Please allow overlay permission.", Toast.LENGTH_LONG).show();
                } else {
                    Intent intent = new Intent(MainActivity.this, FloatingService.class);
                    intent.putExtra("API_KEY", apiKey);
                    intent.putExtra("USERNAME", username);
                    startService(intent);
                    Toast.makeText(MainActivity.this, "Assistant Started!", Toast.LENGTH_SHORT).show();
                    finish(); 
                }
            });
        }

        // Settings (Voice Gender & Language) save karne ke liye
        @JavascriptInterface
        public void saveSettings(String gender, String language) {
            runOnUiThread(() -> {
                SharedPreferences prefs = getSharedPreferences("AboSettings", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("VOICE_GENDER", gender);
                editor.putString("VOICE_LANGUAGE", language);
                editor.apply();
                Toast.makeText(MainActivity.this, "Settings Saved: " + gender + ", " + language, Toast.LENGTH_SHORT).show();
            });
        }

        // Overlay Permission maangne ke liye
        @JavascriptInterface
        public void askOverlayPermission() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(MainActivity.this)) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivityForResult(intent, 1001);
                    Toast.makeText(MainActivity.this, "Please allow 'Display over other apps'.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(MainActivity.this, "Overlay Permission Already Granted!", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
