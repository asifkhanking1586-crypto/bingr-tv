
package com.bingrtv.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Message;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.graphics.Color;
import android.widget.FrameLayout;

public class MainActivity extends Activity {

    private WebView webView;
    private FrameLayout rootLayout;
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;

    private final String TV_SCRIPT =
        "(function() {" +
        "if (window.bingrTVReady) return;" +
        "window.bingrTVReady = true;" +

        "var style = document.createElement('style');" +
        "style.innerHTML = " +
        "'*:focus { outline: 4px solid #e50914 !important; " +
        "outline-offset: 4px !important; } " +
        "a, button, [role=button], [onclick] { cursor:pointer; }';" +
        "document.head.appendChild(style);" +

        "function makeFocusable() {" +
        "document.querySelectorAll('a,button,[role=button],[onclick]')" +
        ".forEach(function(el) {" +
        "if (!el.hasAttribute('tabindex')) el.setAttribute('tabindex','0');" +
        "});" +
        "}" +

        "function turnAdsOff() {" +
        "var elements = document.querySelectorAll(" +
        "'button,[role=button],[role=switch],a,[tabindex]');" +
        "elements.forEach(function(el) {" +
        "var label = (el.innerText || el.getAttribute('aria-label') || '').trim();" +
        "if (/^ads on$/i.test(label) && !el.dataset.tvClicked) {" +
        "el.dataset.tvClicked = 'yes';" +
        "el.click();" +
        "setTimeout(function() { delete el.dataset.tvClicked; }, 3000);" +
        "}" +
        "});" +
        "}" +

        "function visible(el) {" +
        "var r = el.getBoundingClientRect();" +
        "return r.width > 0 && r.height > 0;" +
        "}" +

        "document.addEventListener('keydown', function(e) {" +
        "if (![37,38,39,40].includes(e.keyCode)) return;" +
        "if (['INPUT','TEXTAREA'].includes(document.activeElement.tagName)) return;" +
        "var current = document.activeElement;" +
        "var r = current.getBoundingClientRect();" +
        "var cx = r.left + r.width/2;" +
        "var cy = r.top + r.height/2;" +
        "var best = null, bestScore = Infinity;" +
        "var items = document.querySelectorAll(" +
        "'a,button,[role=button],[onclick],[tabindex]');" +
        "items.forEach(function(el) {" +
        "if (el === current || !visible(el)) return;" +
        "var b = el.getBoundingClientRect();" +
        "var x = b.left + b.width/2;" +
        "var y = b.top + b.height/2;" +
        "var dx = x-cx, dy = y-cy;" +
        "var primary, secondary;" +
        "if (e.keyCode === 37) { primary=-dx; secondary=Math.abs(dy); }" +
        "if (e.keyCode === 39) { primary=dx; secondary=Math.abs(dy); }" +
        "if (e.keyCode === 38) { primary=-dy; secondary=Math.abs(dx); }" +
        "if (e.keyCode === 40) { primary=dy; secondary=Math.abs(dx); }" +
        "if (primary <= 5) return;" +
        "var score = primary + secondary*2;" +
        "if (score < bestScore) { bestScore=score; best=el; }" +
        "});" +
        "if (best) {" +
        "e.preventDefault();" +
        "best.focus();" +
        "best.scrollIntoView({behavior:'smooth',block:'nearest',inline:'nearest'});" +
        "}" +
        "}, true);" +

        "makeFocusable();" +
        "turnAdsOff();" +
        "new MutationObserver(function() {" +
        "makeFocusable(); turnAdsOff();" +
        "}).observe(document.body,{childList:true,subtree:true,characterData:true});" +
        "setInterval(turnAdsOff,2000);" +
        "})();";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        hideSystemUI();

        rootLayout = new FrameLayout(this);
        rootLayout.setBackgroundColor(Color.BLACK);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        webView.setFocusable(true);
        webView.setFocusableInTouchMode(true);

        rootLayout.addView(webView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        setContentView(rootLayout);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(true);
        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        );

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onShowCustomView(
                View view,
                CustomViewCallback callback
            ) {
                if (customView != null) {
                    callback.onCustomViewHidden();
                    return;
                }

                customView = view;
                customViewCallback = callback;
                webView.setVisibility(View.GONE);

                rootLayout.addView(customView,
                    new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                );

                hideSystemUI();
            }

            @Override
            public void onHideCustomView() {
                exitFullscreen();
            }

            @Override
            public boolean onCreateWindow(
                WebView view,
                boolean isDialog,
                boolean isUserGesture,
                Message resultMsg
            ) {
                WebView popup = new WebView(MainActivity.this);
                WebSettings popupSettings = popup.getSettings();
                popupSettings.setJavaScriptEnabled(true);
                popupSettings.setDomStorageEnabled(true);
                popupSettings.setMediaPlaybackRequiresUserGesture(false);
                popup.setWebChromeClient(new WebChromeClient());
                popup.setWebViewClient(new WebViewClient());

                WebView.WebViewTransport transport =
                    (WebView.WebViewTransport) resultMsg.obj;

                transport.setWebView(popup);
                resultMsg.sendToTarget();
                return true;
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                view.evaluateJavascript(TV_SCRIPT, null);
            }
        });

        webView.loadUrl("https://bingr.st/home");
    }

    private void exitFullscreen() {
        if (customView == null) return;

        rootLayout.removeView(customView);
        customView = null;
        webView.setVisibility(View.VISIBLE);

        if (customViewCallback != null) {
            customViewCallback.onCustomViewHidden();
            customViewCallback = null;
        }

        hideSystemUI();
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    @Override
    public void onBackPressed() {
        if (customView != null) {
            exitFullscreen();
            return;
        }

        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (customView != null) {
                exitFullscreen();
                return true;
            }

            if (webView.canGoBack()) {
                webView.goBack();
                return true;
            }
        }

        return super.onKeyDown(keyCode, event);
    }
}
