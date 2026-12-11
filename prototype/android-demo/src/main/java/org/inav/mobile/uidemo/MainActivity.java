package org.inav.mobile.uidemo;

import android.app.Activity;
import android.os.Bundle;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.usb.UsbManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.webkit.WebView;
import android.webkit.WebSettings;

public final class MainActivity extends Activity {
    private WebView web;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setBlockNetworkLoads(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(20, 26, 32));
        Button diagnostics = new Button(this);
        diagnostics.setText("USB: проверка Android");
        diagnostics.setAllCaps(false);
        diagnostics.setTextColor(Color.rgb(237, 243, 247));
        diagnostics.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(41, 73, 63)));
        diagnostics.setOnClickListener(v -> showUsbStatus());
        root.addView(diagnostics, new LinearLayout.LayoutParams(-1, -2));
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
        web.loadUrl("file:///android_asset/index.html");
    }
    private void showUsbStatus() {
        boolean host = getPackageManager().hasSystemFeature(PackageManager.FEATURE_USB_HOST);
        UsbManager manager = (UsbManager) getSystemService(Context.USB_SERVICE);
        String count = "Недоступно";
        if (manager != null) {
            try {
                count = String.valueOf(manager.getDeviceList().size());
            } catch (RuntimeException ignored) {
                count = "Ошибка системной проверки";
            }
        }
        new AlertDialog.Builder(this)
            .setTitle("Диагностика USB Android")
            .setMessage("USB Host: " + (host ? "поддерживается" : "не заявлен") +
                "\nОбнаружено USB-устройств: " + count +
                "\n\nТолько сведения Android. Устройства не открываются, разрешения на доступ не запрашиваются, обмен данными отсутствует.")
            .setPositiveButton("Закрыть", null)
            .show();
    }
    @Override protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
