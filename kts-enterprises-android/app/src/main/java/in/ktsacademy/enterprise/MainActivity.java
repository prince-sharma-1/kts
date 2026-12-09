package in.ktsacademy.enterprise;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public final class MainActivity extends Activity {
    private static final String HOME = "https://www.ktsacademy.in/kts%20group.html";
    private static final int PICK_FILE = 1;
    private static final long SPLASH_DURATION_MS = 5000;
    private static final long SPLASH_FADE_MS = 260;

    private WebView site;
    private View connectionError;
    private ProgressBar progress;
    private ValueCallback<Uri[]> fileSelection;
    private String retryUrl = HOME;
    private View startupSplash;
    private final Runnable dismissSplash = this::fadeOutSplash;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        configureInsets();

        FrameLayout content = new FrameLayout(this);
        content.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });

        site = new WebView(this);
        content.addView(site, new FrameLayout.LayoutParams(-1, -1));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        content.addView(progress, new FrameLayout.LayoutParams(-1, dp(4), Gravity.TOP));

        connectionError = createConnectionError();
        content.addView(connectionError, new FrameLayout.LayoutParams(-1, -1));

        WebSettings settings = site.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        // Open target="_blank" links in the existing view and apply the same routing rules.
        settings.setSupportMultipleWindows(false);

        site.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return request.isForMainFrame() && route(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return route(Uri.parse(url));
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                connectionError.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    retryUrl = request.getUrl().toString();
                    connectionError.setVisibility(View.VISIBLE);
                }
            }
        });

        site.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int value) {
                progress.setProgress(value);
                progress.setVisibility(value == 100 ? View.GONE : View.VISIBLE);
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                finishFileSelection(null);
                fileSelection = callback;
                try {
                    startActivityForResult(params.createIntent(), PICK_FILE);
                } catch (ActivityNotFoundException error) {
                    finishFileSelection(null);
                    showUnavailable();
                }
                return true;
            }
        });

        site.setDownloadListener((url, userAgent, disposition, mimeType, length) -> {
            Uri uri = Uri.parse(url);
            if ("https".equalsIgnoreCase(uri.getScheme())) openExternal(uri, Intent.ACTION_VIEW);
            else showUnavailable();
        });

        setContentView(content);
        content.requestApplyInsets();
        if (state == null && (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled())) {
            showStartupSplash(content);
        }
        if (state == null || site.restoreState(state) == null) site.loadUrl(HOME);
    }

    private void showStartupSplash(FrameLayout content) {
        LinearLayout splash = new LinearLayout(this);
        splash.setOrientation(LinearLayout.VERTICAL);
        splash.setGravity(Gravity.CENTER);
        splash.setPadding(dp(24), dp(24), dp(24), dp(24));
        splash.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[] {0xff153d32, 0xff102d26, 0xff081e19}));
        splash.setClickable(true);
        splash.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        ImageView mark = new ImageView(this);
        mark.setImageResource(R.drawable.kts_mark);
        mark.setCameraDistance(dp(580));
        mark.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(24));
            }
        });
        mark.setElevation(dp(16));
        splash.addView(mark, new LinearLayout.LayoutParams(dp(96), dp(96)));

        LinearLayout wordmark = new LinearLayout(this);
        wordmark.setOrientation(LinearLayout.VERTICAL);
        wordmark.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams wordmarkLayout = new LinearLayout.LayoutParams(-1, -2);
        wordmarkLayout.topMargin = dp(22);
        splash.addView(wordmark, wordmarkLayout);

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        wordmark.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView tagline = new TextView(this);
        tagline.setText(R.string.brand_tagline);
        tagline.setTextColor(0xffb9f5d6);
        tagline.setTextSize(13);
        tagline.setLetterSpacing(.09f);
        tagline.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams taglineLayout = new LinearLayout.LayoutParams(-1, -2);
        taglineLayout.topMargin = dp(5);
        wordmark.addView(tagline, taglineLayout);

        mark.setAlpha(0.45f);
        mark.setRotationY(-68f);
        mark.setRotationX(16f);
        mark.setScaleX(0.80f);
        mark.setScaleY(0.80f);
        wordmark.setAlpha(0f);
        wordmark.setTranslationY(dp(8));

        content.addView(splash, new FrameLayout.LayoutParams(-1, -1));
        startupSplash = splash;
        mark.animate().alpha(1f).rotationY(0f).rotationX(0f).scaleX(1f).scaleY(1f)
            .setDuration(1450)
            .setInterpolator(new DecelerateInterpolator()).start();
        wordmark.animate().alpha(1f).translationY(0f).setStartDelay(620).setDuration(650)
            .setInterpolator(new DecelerateInterpolator()).start();
        splash.postDelayed(dismissSplash, SPLASH_DURATION_MS - SPLASH_FADE_MS);
    }

    private void fadeOutSplash() {
        View splash = startupSplash;
        if (splash == null) return;
        startupSplash = null;
        FrameLayout content = (FrameLayout) splash.getParent();
        splash.animate().alpha(0f).setDuration(SPLASH_FADE_MS)
            .withEndAction(() -> content.removeView(splash)).start();
    }

    private void configureInsets() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    private View createConnectionError() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(24), dp(24), dp(24), dp(24));
        panel.setBackgroundColor(0xfff4f7fa);
        panel.setVisibility(View.GONE);

        TextView message = new TextView(this);
        message.setText("The KTS website couldn’t load. Check your connection and try again.");
        message.setTextSize(17);
        message.setGravity(Gravity.CENTER);
        panel.addView(message);

        Button retry = new Button(this);
        retry.setText("Try again");
        retry.setOnClickListener(view -> site.loadUrl(retryUrl));
        panel.addView(retry);
        return panel;
    }

    private boolean route(Uri uri) {
        String scheme = uri.getScheme();
        if ("https".equalsIgnoreCase(scheme)) {
            String path = uri.getPath();
            // The live group page still links to the former marketing URL.
            if (isKtsHost(uri.getHost()) && "/kts-digital-marketing/index.html".equals(path)) {
                site.loadUrl(uri.buildUpon().path("/kts-digital-marketing-index.html").build().toString());
                return true;
            }
            boolean pdf = path != null && path.toLowerCase(Locale.ROOT).endsWith(".pdf");
            if (isKtsHost(uri.getHost()) && !pdf) return false;
            openExternal(uri, Intent.ACTION_VIEW);
        } else if ("http".equalsIgnoreCase(scheme)) {
            if (isKtsHost(uri.getHost())) {
                routeSecureVersion(uri.buildUpon().scheme("https").build());
            } else {
                openExternal(uri, Intent.ACTION_VIEW);
            }
        } else if ("tel".equalsIgnoreCase(scheme)) {
            openExternal(uri, Intent.ACTION_DIAL);
        } else if ("mailto".equalsIgnoreCase(scheme) || "sms".equalsIgnoreCase(scheme)) {
            openExternal(uri, Intent.ACTION_SENDTO);
        } else if ("whatsapp".equalsIgnoreCase(scheme)) {
            openExternal(uri, Intent.ACTION_VIEW);
        }
        return true;
    }

    private void routeSecureVersion(Uri uri) {
        if (!route(uri)) site.loadUrl(uri.toString());
    }

    private boolean isKtsHost(String host) {
        return "www.ktsacademy.in".equalsIgnoreCase(host) || "ktsacademy.in".equalsIgnoreCase(host);
    }

    private void openExternal(Uri uri, String action) {
        try {
            startActivity(new Intent(action, uri));
        } catch (ActivityNotFoundException error) {
            showUnavailable();
        }
    }

    private void showUnavailable() {
        Toast.makeText(this, "No app is available to open this link or file.", Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_FILE) finishFileSelection(WebChromeClient.FileChooserParams.parseResult(result, data));
    }

    private void finishFileSelection(Uri[] result) {
        if (fileSelection != null) {
            fileSelection.onReceiveValue(result);
            fileSelection = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (site.canGoBack()) site.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        site.saveState(state);
        super.onSaveInstanceState(state);
    }

    @Override
    protected void onDestroy() {
        finishFileSelection(null);
        if (startupSplash != null) {
            startupSplash.removeCallbacks(dismissSplash);
            startupSplash = null;
        }
        ((FrameLayout) site.getParent()).removeView(site);
        site.destroy();
        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
