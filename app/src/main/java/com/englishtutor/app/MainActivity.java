package com.englishtutor.app;

import android.app.Activity;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.webkit.*;
import android.view.ViewGroup;
import androidx.core.content.FileProvider;
import androidx.webkit.WebViewAssetLoader;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class MainActivity extends Activity {
 private WebView web; private SQLiteDatabase db; private ValueCallback<Uri[]> chooser;
 private Uri cameraUri; private File cameraFile; private String backupText; private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private static final String ORIGIN="https://appassets.androidplatform.net/assets/";
 @Override public void onCreate(Bundle b){ super.onCreate(b);
  db = openOrCreateDatabase("tutor.db", MODE_PRIVATE, null);

  try (Cursor cursor = db.rawQuery("PRAGMA secure_delete=ON", null)) {
   cursor.moveToFirst();
  }

  db.execSQL("CREATE TABLE IF NOT EXISTS state(id INTEGER PRIMARY KEY CHECK(id=1), json TEXT NOT NULL)");
  File dir=new File(getCacheDir(),"camera"); if(dir.exists()){File[] fs=dir.listFiles();if(fs!=null)for(File f:fs)f.delete();}
  web=new WebView(this);
  android.widget.FrameLayout frame=new android.widget.FrameLayout(this);
  frame.addView(web,new android.widget.FrameLayout.LayoutParams(-1,-1));
  androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(),false);
  setContentView(frame);
  androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(frame,(v,insets)->{
   androidx.core.graphics.Insets bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()|androidx.core.view.WindowInsetsCompat.Type.displayCutout()|androidx.core.view.WindowInsetsCompat.Type.ime());
   v.setPadding(bars.left,bars.top,bars.right,bars.bottom);
   return androidx.core.view.WindowInsetsCompat.CONSUMED;
  });
  androidx.core.view.ViewCompat.requestApplyInsets(frame);
  WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setJavaScriptCanOpenWindowsAutomatically(false); s.setSupportMultipleWindows(false);s.setBlockNetworkLoads(false); WebView.setWebContentsDebuggingEnabled(false);
  WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
  web.setWebViewClient(new WebViewClient(){ @Override public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest r){if(r.getUrl().toString().startsWith(ORIGIN)){WebResourceResponse response=loader.shouldInterceptRequest(r.getUrl());if(response!=null)return response;}return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));} @Override public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return !r.getUrl().toString().equals(ORIGIN+"index.html");}});
  web.setWebChromeClient(new WebChromeClient(){ @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb,FileChooserParams params){if(chooser!=null)chooser.onReceiveValue(null);chooser=cb; cameraUri=null;cameraFile=null;try{if(params.isCaptureEnabled()){File folder=new File(getCacheDir(),"camera");folder.mkdirs();cameraFile=File.createTempFile("paper-",".jpg",folder);cameraUri=FileProvider.getUriForFile(MainActivity.this,getPackageName()+".files",cameraFile);Intent cam=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);cam.putExtra(MediaStore.EXTRA_OUTPUT,cameraUri);cam.setClipData(ClipData.newRawUri("photo",cameraUri));cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivityForResult(cam,101);}else{Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.setType(params.getAcceptTypes().length>0&&params.getAcceptTypes()[0].contains("json")?"application/json":"image/*");pick.addCategory(Intent.CATEGORY_OPENABLE);pick.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,params.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);if(params.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE)pick.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/jpeg","image/png","image/webp"});startActivityForResult(pick,101);}return true;}catch(Exception ex){chooser.onReceiveValue(null);chooser=null;return true;}}});
  web.addJavascriptInterface(new Bridge(),"TutorNative");web.loadUrl(ORIGIN+"index.html"); }
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==101&&chooser!=null){Uri[] out=null;if(result==RESULT_OK){if(cameraUri!=null)out=new Uri[]{cameraUri};else if(data!=null&&data.getClipData()!=null){android.content.ClipData clip=data.getClipData();out=new Uri[clip.getItemCount()];for(int i=0;i<clip.getItemCount();i++)out[i]=clip.getItemAt(i).getUri();}else out=WebChromeClient.FileChooserParams.parseResult(result,data);}if(cameraUri!=null)revokeUriPermission(cameraUri,Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);chooser.onReceiveValue(out);chooser=null;cameraUri=null;}else if(request==102){boolean ok=false;if(result==RESULT_OK&&data!=null&&backupText!=null)try(OutputStream o=getContentResolver().openOutputStream(data.getData(),"wt")){if(o!=null){o.write(backupText.getBytes(StandardCharsets.UTF_8));ok=true;}}catch(Exception ignored){}backupText=null;android.widget.Toast.makeText(this,ok?"已导出":"未导出",android.widget.Toast.LENGTH_SHORT).show();}}
 private void reply(String id,boolean ok,String payload){runOnUiThread(()->{if(web!=null)web.evaluateJavascript("window.nativeReply("+JSONObject.quote(id)+","+ok+","+JSONObject.quote(payload)+")",null);});}
 public class Bridge {
  @JavascriptInterface public String load(){try(Cursor c=db.rawQuery("SELECT json FROM state WHERE id=1",null)){return c.moveToFirst()?c.getString(0):"";}}
  @JavascriptInterface public boolean save(String value){try{if(value.length()>20_000_000)return false;new JSONObject(value);ContentValues row=new ContentValues();row.put("id",1);row.put("json",value);return db.replaceOrThrow("state",null,row)!=-1;}catch(Exception e){return false;}}
  @JavascriptInterface public void export(String text){runOnUiThread(()->{backupText=text;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"wrong_questions.json");try{startActivityForResult(i,102);}catch(Exception e){backupText=null;}});}
  @JavascriptInterface public void post(String id,String address,String key,String body){worker.execute(()->{HttpsURLConnection c=null;try{URI u=new URI(address);if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null||u.getQuery()!=null||u.getFragment()!=null||(u.getPort()!=-1&&u.getPort()!=443))throw new IOException();for(InetAddress a:InetAddress.getAllByName(u.getHost())){byte[] ip=a.getAddress();if(a.isAnyLocalAddress()||a.isLoopbackAddress()||a.isLinkLocalAddress()||a.isSiteLocalAddress()||a.isMulticastAddress()||(ip.length==16&&(ip[0]&0xfe)==0xfc))throw new IOException();}if(key.isEmpty()||key.length()>4096||key.contains("\n")||key.contains("\r")||body.length()>45_000_000)throw new IOException();c=(HttpsURLConnection)u.toURL().openConnection(Proxy.NO_PROXY);c.setInstanceFollowRedirects(false);c.setConnectTimeout(20000);c.setReadTimeout(150000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Authorization","Bearer "+key);c.setRequestProperty("Content-Type","application/json");byte[] bytes=body.getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(bytes.length);try(OutputStream out=c.getOutputStream()){out.write(bytes);}int status=c.getResponseCode();if(status!=200){String detail="";try(InputStream error=c.getErrorStream();ByteArrayOutputStream buf=new ByteArrayOutputStream()){if(error!=null){byte[] chunk=new byte[1024];int count;while(buf.size()<16384&&(count=error.read(chunk,0,Math.min(chunk.length,16384-buf.size())))!=-1)buf.write(chunk,0,count);JSONObject json=new JSONObject(buf.toString("UTF-8"));JSONObject info=json.optJSONObject("error");detail=info!=null?info.optString("message",""):json.optString("message","");}}catch(Exception ignored){}detail=detail.replace(key,"[密钥已隐藏]").replaceAll("data:image/[^\\s\"]+","[图片已隐藏]");if(detail.length()>1200)detail=detail.substring(0,1200);reply(id,false,"AI API HTTP "+status+(detail.isEmpty()?"，服务端未提供可读错误详情，请检查模型名称和输出模式":"："+detail));return;}try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(out.size()+n>8_000_000)throw new IOException();out.write(buf,0,n);}reply(id,true,out.toString("UTF-8"));}}catch(Exception e){reply(id,false,"API 网络连接失败、地址无效或返回超限");}finally{if(c!=null)c.disconnect();}});}
 }
 @Override protected void onDestroy(){if(chooser!=null){chooser.onReceiveValue(null);chooser=null;}worker.shutdownNow();if(web!=null){web.removeJavascriptInterface("TutorNative");((ViewGroup)web.getParent()).removeView(web);web.destroy();web=null;}if(db!=null)db.close();super.onDestroy();}
}
