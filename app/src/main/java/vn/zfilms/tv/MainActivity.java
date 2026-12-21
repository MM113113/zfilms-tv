package vn.zfilms.tv;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final String BASE = "https://zfilms.io.vn";
    private static final int REQ_VOICE = 42;
    private WebView web;
    private FrameLayout root;
    private View customView;
    private WebChromeClient.CustomViewCallback customCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#14151c"));
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(Color.parseColor("#14151c"));
        bar.setPadding(24, 10, 24, 10);
        addTab(bar, "Phim", BASE + "/");
        addTab(bar, "Phim Lẻ", BASE + "/danh-sach/phim-le");
        addTab(bar, "Phim Bộ", BASE + "/danh-sach/phim-bo");
        addTab(bar, "TV Flix", BASE + "/tv");
        addTab(bar, "Đăng nhập", BASE + "/login");
        Button voice = new Button(this);
        voice.setText("🎤 Tìm bằng giọng nói");
        voice.setTextSize(16);
        voice.setFocusable(true);
        voice.setOnClickListener(v -> startVoiceSearch());
        bar.addView(voice, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(false);
        s.setUserAgentString(s.getUserAgentString() + " ZfilmsTV/1.0");
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        web.setFocusable(true);
        web.setFocusableInTouchMode(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return false;
            }
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                injectCleanup(view);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customView != null) { callback.onCustomViewHidden(); return; }
                customView = view;
                customCallback = callback;
                root.addView(customView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                customView.requestFocus();
            }
            @Override
            public void onHideCustomView() {
                if (customView != null) { root.removeView(customView); customView = null; }
                if (customCallback != null) { customCallback.onCustomViewHidden(); customCallback = null; }
                web.requestFocus();
            }
        });
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
        web.loadUrl(BASE + "/");
        web.requestFocus();
    }

    private void addTab(LinearLayout bar, String label, String url) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(16);
        b.setFocusable(true);
        b.setOnClickListener(v -> { web.loadUrl(url); web.requestFocus(); });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = 12;
        bar.addView(b, lp);
    }

    private void injectCleanup(WebView view) {
        String js = "(function(){"
                + "var hide=['/radio','/cinema','/library','/gioi-thieu','/chinh-sach-bao-mat','/dieu-khoan-su-dung','/ban-quyen','/upcoming'];"
                + "document.querySelectorAll('a[href]').forEach(function(a){"
                + "try{var p=new URL(a.href).pathname;if(hide.indexOf(p)>=0){var el=a.closest('li')||a;el.style.display='none';}}catch(e){}});"
                + "document.querySelectorAll('header,footer').forEach(function(e){e.style.display='none';});"
                + "var st=document.createElement('style');"
                + "st.innerHTML='body{padding-top:0!important} :focus{outline:3px solid #44ea86!important;outline-offset:2px}';"
                + "document.head.appendChild(st);"
                + "})();";
        view.evaluateJavascript(js, null);
    }

    private void startVoiceSearch() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Nói tên phim bạn muốn tìm");
        try {
            startActivityForResult(intent, REQ_VOICE);
        } catch (Exception e) {
            Toast.makeText(this, "TV chưa có ứng dụng nhận dạng giọng nói", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_VOICE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String query = results.get(0);
                try {
                    web.loadUrl(BASE + "/search?q=" + URLEncoder.encode(query, "UTF-8"));
                } catch (UnsupportedEncodingException e) {
                    web.loadUrl(BASE + "/search?q=" + query);
                }
                web.requestFocus();
            }
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (customView != null) {
                web.getWebChromeClient().onHideCustomView();
                return true;
            }
            if (web.canGoBack()) {
                web.goBack();
                return true;
            }
        }
        if (keyCode == KeyEvent.KEYCODE_SEARCH) {
            startVoiceSearch();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onPause() {
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }
}
