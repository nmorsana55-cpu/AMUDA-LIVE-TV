package com.amuda.livetv;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.webkit.WebChromeClient;
import android.webkit.ConsoleMessage;
import android.webkit.WebResourceResponse;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;

public class MainActivity extends Activity {

    private WebView webView;
    private boolean usingLocal = false;

    private static final String REMOTE_URL =
        "https://nmorsana55-cpu.github.io/AMUDA-LIVE-TV/app/src/main/assets/www/index.html";

    private static final String LOCAL_URL =
        "file:///android_asset/www/index.html";

    // User-Agent حقيقي لمتصفح كروم لتجاوز حجب بعض القنوات
    private static final String USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; SM-G991B) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // إبقاء الشاشة مضاءة أثناء تشغيل الفيديو
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        webView = new WebView(this);
        setContentView(webView);

        // ✅ تفعيل الكوكيز (ضروري لبعض القنوات)
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        // ✅ WebChromeClient كامل لدعم الفيديو والصلاحيات
        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public boolean onConsoleMessage(ConsoleMessage message) {
                Log.e("AMUDA_WEBVIEW",
                    "Message: " + message.message() +
                    " | Line: " + message.lineNumber() +
                    " | Source: " + message.sourceId()
                );
                return true;
            }

            // ✅ السماح بطلبات الصلاحيات من الصفحة (كاميرا/ميكروفون)
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                request.grant(request.getResources());
            }
        });

        WebSettings settings = webView.getSettings();

        // ✅ الإعدادات الأساسية
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        // ✅ السماح بالمحتوى المختلط (HTTP داخل HTTPS) - مهم جداً للقنوات
        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        );

        // ✅ User-Agent حقيقي لتجاوز حجب WebView
        settings.setUserAgentString(USER_AGENT);

        // ✅ تفعيل الوصول للملفات (مهم للنسخة المحلية)
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);

        // ✅ إعدادات العرض والزوم
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);

        // ✅ تخزين مؤقت
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        // ✅ دعم الشاشة الكاملة من HTML5
        settings.setJavaScriptCanOpenWindowsAutomatically(true);

        webView.setWebViewClient(new WebViewClient() {

            private void showLocalVersion() {
                if (!usingLocal) {
                    usingLocal = true;
                    webView.stopLoading();
                    webView.loadUrl(LOCAL_URL);
                }
            }

            // ✅ التعامل مع الروابط الخارجية
            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view,
                WebResourceRequest request
            ) {
                String url = request.getUrl().toString();

                // إذا كان الرابط للقناة نفسها أو ملف محلي، افتحه داخل WebView
                if (url.startsWith("file://") ||
                    url.contains("nmorsana55-cpu.github.io")) {
                    return false;
                }

                // الروابط الأخرى (مثل m3u8, iframe) افتحها داخل WebView أيضاً
                // لأنها غالباً روابط بث
                return false;
            }

            @Override
            public void onReceivedError(
                WebView view,
                WebResourceRequest request,
                WebResourceError error
            ) {
                super.onReceivedError(view, request, error);
                Log.e("AMUDA_WEBVIEW",
                    "Network Error: " + error.getDescription() +
                    " | URL: " + request.getUrl()
                );

                if (request.isForMainFrame()) {
                    showLocalVersion();
                }
            }

            @Override
            public void onReceivedHttpError(
                WebView view,
                WebResourceRequest request,
                WebResourceResponse response
            ) {
                super.onReceivedHttpError(view, request, response);
                Log.e("AMUDA_WEBVIEW",
                    "HTTP Error: " + response.getStatusCode() +
                    " | URL: " + request.getUrl()
                );

                if (request.isForMainFrame() &&
                    response.getStatusCode() >= 400) {
                    showLocalVersion();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                Log.d("AMUDA_WEBVIEW", "Page finished: " + url);
            }
        });

        webView.loadUrl(
            REMOTE_URL,
            java.util.Collections.singletonMap(
                "Cache-Control", "no-cache"
            )
        );
    }

    // ✅ إيقاف/استئناف WebView عند الخروج/العودة
    @Override
    protected void onPause() {
        super.onPause();
        if (webView != null) {
            webView.onPause();
            CookieManager.getInstance().flush();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.loadUrl("about:blank");
            webView.destroy();
            webView = null;
        }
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
}
