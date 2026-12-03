package br.com.urbs.mobile;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.*;
public class MainActivity extends Activity {
 private static final String DEFAULT_URL="http://10.51.113.152/TCC-Project1-NOVO-20261203-141021/urbs/public/";
 private WebView web; private String server; private TextView status;
 private ValueCallback<Uri[]> fileCallback; private GeolocationPermissions.Callback geoCallback; private String geoOrigin;
 @Override public void onCreate(Bundle saved){super.onCreate(saved);
 getWindow().setStatusBarColor(0xff10271c);getWindow().setNavigationBarColor(0xff10271c);
 server=getPreferences(MODE_PRIVATE).getString("server",DEFAULT_URL);
 LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);layout.setBackgroundColor(0xff10271c);
 LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);
 TextView logo=new TextView(this);logo.setText("urbs.");logo.setTextColor(0xffc7f36b);logo.setTextSize(23);logo.setPadding(20,8,8,8);bar.addView(logo,new LinearLayout.LayoutParams(0,-2,1));
 Button edit=new Button(this);edit.setText("Servidor");edit.setOnClickListener(v->editServer());bar.addView(edit);
 Button refresh=new Button(this);refresh.setText("Atualizar");refresh.setOnClickListener(v->{web.clearCache(true);web.reload();});bar.addView(refresh);layout.addView(bar);
 status=new TextView(this);status.setTextColor(0xfff2f0e8);status.setPadding(16,8,16,8);status.setVisibility(View.GONE);layout.addView(status);
 web=new WebView(this);layout.addView(web,new LinearLayout.LayoutParams(-1,0,1));setContentView(layout);
 WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDefaultTextEncodingName("UTF-8");s.setCacheMode(WebSettings.LOAD_NO_CACHE);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setGeolocationEnabled(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
 CookieManager.getInstance().setAcceptCookie(true);
 web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest req){Uri u=req.getUrl();if(sameOrigin(u,Uri.parse(server)))return false;if("https".equals(u.getScheme())||"http".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}}return true;}
 @Override public void onPageStarted(WebView v,String u,android.graphics.Bitmap b){status.setVisibility(View.GONE);}
 @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()){status.setText("Não foi possível acessar o servidor. Confira a rede e o endereço.");status.setVisibility(View.VISIBLE);}}
 });
 web.setWebChromeClient(new WebChromeClient(){
 @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(fileCallback!=null)fileCallback.onReceiveValue(null);fileCallback=cb;try{startActivityForResult(p.createIntent(),41);}catch(Exception e){fileCallback.onReceiveValue(null);fileCallback=null;}return true;}
 @Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){if(!sameOrigin(Uri.parse(origin),Uri.parse(server))){cb.invoke(origin,false,false);return;}if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED||checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED){cb.invoke(origin,true,false);}else{geoOrigin=origin;geoCallback=cb;requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},42);}}
 });web.clearCache(true);web.loadUrl(server);}
 private boolean sameOrigin(Uri a,Uri b){return a.getScheme()!=null&&a.getScheme().equalsIgnoreCase(b.getScheme())&&a.getHost()!=null&&a.getHost().equalsIgnoreCase(b.getHost())&&port(a)==port(b);}
 private int port(Uri u){return u.getPort()!=-1?u.getPort():"https".equals(u.getScheme())?443:80;}
 private void editServer(){EditText input=new EditText(this);input.setSingleLine(true);input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);input.setText(server);AlertDialog d=new AlertDialog.Builder(this).setTitle("Editar endereço").setView(input).setNegativeButton("Cancelar",null).setPositiveButton("Salvar",null).create();d.setOnShowListener(x->d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String value=input.getText().toString().trim();Uri u=Uri.parse(value);if(!("http".equals(u.getScheme())||"https".equals(u.getScheme()))||u.getHost()==null||u.getUserInfo()!=null){input.setError("Informe uma URL HTTP ou HTTPS válida");return;}server=value.endsWith("/")?value:value+"/";getPreferences(MODE_PRIVATE).edit().putString("server",server).apply();web.clearCache(true);web.loadUrl(server);d.dismiss();}));d.show();}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==41&&fileCallback!=null){fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));fileCallback=null;}}
 @Override public void onRequestPermissionsResult(int req,String[] perms,int[] results){super.onRequestPermissionsResult(req,perms,results);if(req==42&&geoCallback!=null){boolean granted=checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED||checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;geoCallback.invoke(geoOrigin,granted,false);geoCallback=null;}}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){if(fileCallback!=null)fileCallback.onReceiveValue(null);web.destroy();super.onDestroy();}
}