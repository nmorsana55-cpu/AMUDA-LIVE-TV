
package com.amuda.livetv;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.view.View;

public class MainActivity extends Activity {

    private WebView webView;
    private boolean usingLocal = false;

    private static final String REMOTE_URL =
       private static final String REMOTE_URL =
    "https://cdn.jsdelivr.net/gh/nmorsana55-cpu/AMUDA-LIVE-TV@main/app/src/main/assets/www/index.html";

    private static final String LOCAL_URL =
        "file:///android_asset/www/index.html";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        );

        webView.setWebViewClient(new WebViewClient() {

            private void showLocalVersion() {
                if (!usingLocal) {
                    usingLocal = true;
                    webView.stopLoading();
                    webView.loadUrl(LOCAL_URL);
                }
            }

            @Override
            public void onReceivedError(
                WebView view,
                WebResourceRequest request,
                android.webkit.WebResourceError error
            ) {
                super.onReceivedError(view, request, error);

                if (request.isForMainFrame()) {
                    showLocalVersion();
                }
            }

            @Override
            public void onReceivedHttpError(
                WebView view,
                WebResourceRequest request,
                android.webkit.WebResourceResponse response
            ) {
                super.onReceivedHttpError(view, request, response);

                if (request.isForMainFrame() &&
                    response.getStatusCode() >= 400) {
                    showLocalVersion();
                }
            }
        });

        webView.loadUrl(
            REMOTE_URL,
            java.util.Collections.singletonMap(
                "Cache-Control", "no-cache"
            )
        );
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
