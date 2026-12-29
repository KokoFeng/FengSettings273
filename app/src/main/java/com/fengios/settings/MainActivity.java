package com.fengios.settings;
import android.app.Activity; import android.content.Intent; import android.net.Uri;
import android.os.*; import android.webkit.*;
public class MainActivity extends Activity {
  WebView w; ValueCallback<Uri[]> cb;
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this); setContentView(w);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.addJavascriptInterface(this, "A");
    w.setWebChromeClient(new WebChromeClient() {
      public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> c, FileChooserParams p) {
        cb = c; startActivityForResult(p.createIntent(), 1); return true; }
    });
    w.loadUrl("file:///android_asset/index.html");
  }
  protected void onActivityResult(int q, int r, Intent d) {
    if (cb != null) cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r, d)); cb = null; }
  @JavascriptInterface public void open(String a) {
    try { startActivity(new Intent(a)); }
    catch (Exception e) { startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS)); } }
  @JavascriptInterface public void url(String u) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); }
  @JavascriptInterface public String info() { return Build.MODEL + "|" + Build.MANUFACTURER + "|" + Build.VERSION.RELEASE; }
  @JavascriptInterface public boolean air() { return android.provider.Settings.Global.getInt(getContentResolver(), "airplane_mode_on", 0) == 1; }
  @JavascriptInterface public int batt() { return ((BatteryManager) getSystemService(BATTERY_SERVICE)).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY); }
  protected void onResume() { super.onResume(); w.evaluateJavascript("window.draw&&draw()", null); }
  public void onBackPressed() { w.evaluateJavascript("back()", r -> { if (!"true".equals(r)) finish(); }); }
}
