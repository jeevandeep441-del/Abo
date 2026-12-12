package com.abo.mlbb;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class FloatingService extends Service {
    private WindowManager windowManager;
    private View floatingView;
    private LinearLayout mainOverlayContainer;
    private Button bubbleBtn;
    private TextToSpeech tts;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        // 1. Voice Assistant (Text to Speech) Setup with Settings
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.ERROR) {
                SharedPreferences prefs = getSharedPreferences("AboSettings", MODE_PRIVATE);
                String gender = prefs.getString("VOICE_GENDER", "female");
                String language = prefs.getString("VOICE_LANGUAGE", "en");

                // Language set karna
                if (language.equals("hi")) {
                    tts.setLanguage(new Locale("hi", "IN"));
                } else {
                    tts.setLanguage(Locale.US);
                }

                // Gender set karna (Pitch change karke)
                if (gender.equals("male")) {
                    tts.setPitch(0.8f); // Male ki awaaz thodi heavy hoti hai
                } else {
                    tts.setPitch(1.2f); // Female ki awaaz thodi sharp hoti hai
                }
            }
        });

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        floatingView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, null);

        mainOverlayContainer = floatingView.findViewById(R.id.mainOverlayContainer);
        bubbleBtn = floatingView.findViewById(R.id.bubbleBtn);
        WebView webView = floatingView.findViewById(R.id.webView);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        
        webView.addJavascriptInterface(new WebAppInterface(), "AndroidApp");
        
        webView.loadUrl("file:///android_asset/overlay.html");
        webView.setWebViewClient(new WebViewClient());

        bubbleBtn.setOnClickListener(v -> {
            mainOverlayContainer.setVisibility(View.VISIBLE);
            bubbleBtn.setVisibility(View.GONE);
        });

        int layoutFlag;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            layoutFlag = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            layoutFlag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, 
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.CENTER; 
        windowManager.addView(floatingView, params);
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void hideOverlay() {
            new android.os.Handler(getMainLooper()).post(() -> {
                mainOverlayContainer.setVisibility(View.GONE);
                bubbleBtn.setVisibility(View.VISIBLE);
            });
        }

        @JavascriptInterface
        public void speak(String text) {
            if (tts != null) {
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (floatingView != null) windowManager.removeView(floatingView);
    }
}
