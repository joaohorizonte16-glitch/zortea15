package br.com.zorteabrowser;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.KeyEvent;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private WebView web;
    private EditText address;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 12, 18, 12);
        root.setBackgroundColor(Color.rgb(16,20,29));

        TextView title = new TextView(this);
        title.setText("ZORTÉA BROWSER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(title, new LinearLayout.LayoutParams(-1, 52));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        address = new EditText(this);
        address.setSingleLine(true);
        address.setTextColor(Color.WHITE);
        address.setHintTextColor(Color.LTGRAY);
        address.setHint("Digite um endereço ou pesquise");
        address.setText("https://www.google.com");
        bar.addView(address, new LinearLayout.LayoutParams(0, 52, 1));
        Button go = button("IR");
        go.setOnClickListener(v -> navigate(address.getText().toString()));
        bar.addView(go);
        root.addView(bar);

        LinearLayout shortcuts = new LinearLayout(this);
        shortcuts.setOrientation(LinearLayout.HORIZONTAL);
        addShortcut(shortcuts, "YouTube", "https://www.youtube.com/tv");
        addShortcut(shortcuts, "Netflix", "https://www.netflix.com");
        addShortcut(shortcuts, "Premiere", "https://premiere.globo.com");
        addShortcut(shortcuts, "Pluto TV", "https://pluto.tv");
        root.addView(shortcuts);

        web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUserAgentString(settings.getUserAgentString());
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                address.setText(url);
                return false;
            }
            @Override public void onPageFinished(WebView view, String url) {
                address.setText(url);
            }
        });
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        address.setOnEditorActionListener((v, actionId, event) -> {
            navigate(address.getText().toString()); return true;
        });
        web.loadUrl("https://www.google.com");
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setFocusable(true);
        return b;
    }
    private void addShortcut(LinearLayout row, String label, String url) {
        Button b = button(label);
        b.setOnClickListener(v -> web.loadUrl(url));
        row.addView(b, new LinearLayout.LayoutParams(0, 56, 1));
    }
    private void navigate(String value) {
        String u = value.trim();
        if (!u.startsWith("http://") && !u.startsWith("https://")) {
            if (u.contains(".") && !u.contains(" ")) u = "https://" + u;
            else u = "https://www.google.com/search?q=" + Uri.encode(u);
        }
        web.loadUrl(u);
    }
    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
