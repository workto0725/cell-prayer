package io.github.workto0725.cellprayer;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.pm.PackageManager;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * 함께 기도 - 로컬 에셋(android_asset)을 그대로 띄우는 얇은 WebView 래퍼.
 * 기도제목 데이터는 WebView의 localStorage에 저장되므로 domStorageEnabled가 꺼지면 안 됩니다.
 */
public class MainActivity extends Activity {
    private static final String HOME = "https://workto0725.github.io/cell-prayer/";
    private static final String SITE_HOST = "workto0725.github.io";
    private static final String SITE_PATH = "/cell-prayer/";

    private WebView web;
    private OnBackInvokedCallback systemBackCallback;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 33) {
            systemBackCallback = () -> handleAppBack();
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, systemBackCallback);
        }
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
        int chrome = night ? Color.rgb(22, 23, 20) : Color.rgb(250, 247, 242);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(chrome);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            view.setPadding(safe.left, safe.top, safe.right, Math.max(safe.bottom, keyboard.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
        setContentView(root);
        ViewCompat.requestApplyInsets(root);

        web = new WebView(this);
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1f));
        web.setBackgroundColor(chrome);

        WebSettings st = web.getSettings();
        st.setJavaScriptEnabled(true);
        st.setDomStorageEnabled(true);          // localStorage(기도제목 저장) 필수
        st.setDatabaseEnabled(true);
        st.setAllowFileAccess(true);            // API 30+ 기본값이 false라서 명시
        st.setAllowContentAccess(false);
        st.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        st.setSupportZoom(false);
        st.setTextZoom(100);
        st.setCacheMode(android.webkit.WebSettings.LOAD_NO_CACHE);
        st.setMediaPlaybackRequiresUserGesture(true);

        web.addJavascriptInterface(new NotifyBridge(), "AndroidNotify");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                Uri u = req.getUrl();
                String scheme = u.getScheme() == null ? "" : u.getScheme().toLowerCase();
                if (scheme.equals("file") || scheme.equals("about") || scheme.equals("data")) return false;
                if (scheme.equals("https") && SITE_HOST.equalsIgnoreCase(u.getHost())
                        && u.getPath() != null && u.getPath().startsWith(SITE_PATH)) return false;
                // 로그인(카카오·네이버·구글·Supabase)은 앱 안에서 진행해야 세션이 앱에 남음
                String host = u.getHost() == null ? "" : u.getHost().toLowerCase();
                if (scheme.equals("https") && (host.endsWith(".supabase.co")
                        || host.equals("kauth.kakao.com") || host.equals("accounts.kakao.com")
                        || host.equals("nid.naver.com") || host.equals("accounts.google.com"))) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "링크를 열지 못했어요", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });

        if (state != null) {
            web.restoreState(state);
        } else {
            web.clearCache(true);
            web.loadUrl(HOME + "?v=" + System.currentTimeMillis());
        }
    }


    public class NotifyBridge {
        @JavascriptInterface
        public void show(String title, String body) {
            runOnUiThread(() -> {
                NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                if (Build.VERSION.SDK_INT >= 26) {
                    NotificationChannel ch = new NotificationChannel("prayer", "기도제목 알림", NotificationManager.IMPORTANCE_HIGH);
                    nm.createNotificationChannel(ch);
                }
                Intent intent = new Intent(MainActivity.this, MainActivity.class);
                PendingIntent pi = PendingIntent.getActivity(MainActivity.this, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                android.app.Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new android.app.Notification.Builder(MainActivity.this, "prayer")
                    : new android.app.Notification.Builder(MainActivity.this);
                b.setSmallIcon(android.R.drawable.ic_dialog_info)
                 .setContentTitle(title).setContentText(body)
                 .setStyle(new android.app.Notification.BigTextStyle().bigText(body))
                 .setAutoCancel(true).setContentIntent(pi);
                nm.notify((int) (System.currentTimeMillis() % 100000), b.build());
            });
        }
        @JavascriptInterface
        public boolean requestPermission() {
            if (Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1001);
                return false;
            }
            return true;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle b) {
        web.saveState(b);
        super.onSaveInstanceState(b);
    }

    @Override
    public void onBackPressed() {
        handleAppBack();
    }

    private void handleAppBack() {
        if (web == null) {
            super.onBackPressed();
            return;
        }
        Uri page = Uri.parse(web.getUrl() == null ? HOME : web.getUrl());
        boolean homePage = HOME.equals(web.getUrl()) || "file".equals(page.getScheme());
        if (!homePage && web.canGoBack()) {
            web.goBack();
            return;
        }
        // 열려 있는 입력창/패널이 있으면 먼저 닫고, 없으면 종료 확인.
        web.evaluateJavascript("(function(){"
            + "var panel=document.querySelector('#newPrayerPanel.open');"
            + "if(panel){panel.classList.remove('open');return 'closed';}"
            + "var g=document.querySelector('#newGroupPanel.open');"
            + "if(g){g.classList.remove('open');return 'closed';}"
            + "var s=document.querySelector('#sharePanel.open');"
            + "if(s){s.classList.remove('open');return 'closed';}"
            + "return 'exit';"
            + "})()", result -> {
            if ("\"exit\"".equals(result)) {
                new AlertDialog.Builder(this)
                    .setMessage("함께 기도을 종료할까요?")
                    .setNegativeButton("취소", (dialog, which) -> {})
                    .setPositiveButton("종료", (dialog, which) -> finish())
                    .show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (Build.VERSION.SDK_INT >= 33 && systemBackCallback != null) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(systemBackCallback);
            systemBackCallback = null;
        }
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
