package br.com.dpsw.operacaomundo;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.*;
import android.view.View;
import androidx.core.content.FileProvider;
import androidx.exifinterface.media.ExifInterface;
import java.io.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private SharedPreferences prefs;
    private File cameraFile;
    private volatile boolean admin = false;
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs=getSharedPreferences("world",MODE_PRIVATE);
        if(saved!=null && saved.getString("camera")!=null) cameraFile=new File(saved.getString("camera"));
        getWindow().setStatusBarColor(0xff102c29); getWindow().setNavigationBarColor(0xff102c29);
        web=new WebView(this); web.setBackgroundColor(0xfff5f4ef);
        WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setAllowFileAccessFromFileURLs(false); s.setAllowUniversalAccessFromFileURLs(false);
        web.addJavascriptInterface(new Bridge(),"Native");
        web.setWebViewClient(new WebViewClient(){ @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){return true;} @Override public boolean shouldOverrideUrlLoading(WebView v,String url){return true;} });
        setContentView(web); web.loadUrl("file:///android_asset/index.html");
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);if(cameraFile!=null)out.putString("camera",cameraFile.getAbsolutePath());}
    @Override protected void onStop(){super.onStop();admin=false;emit("window.lockParents && window.lockParents()");}
    @Override public void onBackPressed(){emit("window.goBack && window.goBack()");}
    void emit(String js){runOnUiThread(()->{if(web!=null)web.evaluateJavascript(js,null);});}
    void error(String message){emit("window.photoError("+JSONObject.quote(message)+")");}
    String hash(String password,byte[] salt)throws Exception {PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,150000,256);try{return Base64.encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(),Base64.NO_WRAP);}finally{spec.clearPassword();}}
    class Bridge {
        @JavascriptInterface public boolean openScanner(){return getIntent().getBooleanExtra("photos",false);}
        @JavascriptInterface public String catalog(){try(InputStream in=getAssets().open("catalog.json");ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return out.toString("UTF-8");}catch(Exception e){return "[]";}}
        @JavascriptInterface public String readState(){return prefs.getString("state_v2","");}
        @JavascriptInterface public boolean saveState(String json){if(json==null||json.length()>2000000)return false;try{new JSONObject(json);return prefs.edit().putString("state_v2",json).commit();}catch(Exception e){return false;}}
        @JavascriptInterface public boolean hasPassword(){return prefs.contains("password_hash");}
        @JavascriptInterface public boolean setPassword(String password){if(hasPassword()||password==null||password.length()<6||password.length()>128)return false;try{byte[] salt=new byte[24];new SecureRandom().nextBytes(salt);return prefs.edit().putString("salt",Base64.encodeToString(salt,Base64.NO_WRAP)).putString("password_hash",hash(password,salt)).commit();}catch(Exception e){return false;}}
        @JavascriptInterface public boolean login(String password){try{if(password==null||password.length()>128)return false;String salt=prefs.getString("salt","");String h=prefs.getString("password_hash","");admin=MessageDigest.isEqual(hash(password,Base64.decode(salt,Base64.NO_WRAP)).getBytes(java.nio.charset.StandardCharsets.UTF_8),h.getBytes(java.nio.charset.StandardCharsets.UTF_8))&&!h.isEmpty();return admin;}catch(Exception e){return false;}}
        @JavascriptInterface public boolean isAdmin(){return admin;}
        @JavascriptInterface public void logout(){admin=false;}
        @JavascriptInterface public boolean changePassword(String password){if(!admin||password==null||password.length()<6||password.length()>128)return false;try{byte[] salt=new byte[24];new SecureRandom().nextBytes(salt);return prefs.edit().putString("salt",Base64.encodeToString(salt,Base64.NO_WRAP)).putString("password_hash",hash(password,salt)).commit();}catch(Exception e){return false;}}
        @JavascriptInterface public void camera(){runOnUiThread(()->openCamera());}
        @JavascriptInterface public void gallery(){runOnUiThread(()->{try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,12);}catch(Exception e){error("Não foi possível abrir a galeria.");}});}
        @JavascriptInterface public boolean savePhoto(String id,String data){if(!id.matches("[a-zA-Z0-9_-]{1,80}")||data==null||data.length()>15000000)return false;File f=new File(getFilesDir(),id+".jpg");try{byte[] b=Base64.decode(data.substring(data.indexOf(',')+1),Base64.DEFAULT);try(FileOutputStream out=new FileOutputStream(f)){out.write(b);}return true;}catch(Exception e){f.delete();return false;}}
        @JavascriptInterface public String photo(String id){if(!id.matches("[a-zA-Z0-9_-]{1,80}"))return "";File f=new File(getFilesDir(),id+".jpg");try(FileInputStream in=new FileInputStream(f);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return "data:image/jpeg;base64,"+Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);}catch(Exception e){return "";}}
        @JavascriptInterface public void reminder(boolean enabled){runOnUiThread(()->{prefs.edit().putBoolean("reminder",enabled).apply();if(enabled){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},31);DailyReminder.schedule(MainActivity.this);}else DailyReminder.cancel(MainActivity.this);});}
    }
    void openCamera(){try{File dir=new File(getCacheDir(),"camera");dir.mkdirs();cameraFile=File.createTempFile("map-",".jpg",dir);Uri u=FileProvider.getUriForFile(this,getPackageName()+".files",cameraFile);Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);i.putExtra(MediaStore.EXTRA_OUTPUT,u);i.setClipData(ClipData.newRawUri("foto",u));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);startActivityForResult(i,11);}catch(Exception e){error("Câmera indisponível. Importe uma foto da galeria.");}}
    @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req!=11&&req!=12)return;if(result!=RESULT_OK){if(cameraFile!=null){cameraFile.delete();cameraFile=null;}error("Captura cancelada.");return;}final File f=cameraFile;cameraFile=null;final Uri uri=req==11&&f!=null?Uri.fromFile(f):data==null?null:data.getData();if(uri==null){error("Imagem não encontrada.");return;}new Thread(()->{try{Bitmap b=load(uri);ByteArrayOutputStream out=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.JPEG,91,out);b.recycle();String value="data:image/jpeg;base64,"+Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);emit("window.receivePhoto("+JSONObject.quote(value)+")");}catch(Exception e){error("Não foi possível ler a foto. Tente outra imagem.");}finally{if(f!=null)f.delete();}}).start();}
    Bitmap load(Uri uri)throws Exception {BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;try(InputStream i=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(i,null,o);}int sample=1;while(Math.max(o.outWidth,o.outHeight)/sample>3000)sample*=2;o.inSampleSize=sample;o.inJustDecodeBounds=false;Bitmap b;try(InputStream i=getContentResolver().openInputStream(uri)){b=BitmapFactory.decodeStream(i,null,o);}if(b==null)throw new IOException();int orientation;try(InputStream i=getContentResolver().openInputStream(uri)){orientation=new ExifInterface(i).getAttributeInt(ExifInterface.TAG_ORIENTATION,1);}catch(Exception e){orientation=1;}Matrix m=new Matrix();switch(orientation){case 2:m.setScale(-1,1);break;case 3:m.setRotate(180);break;case 4:m.setScale(1,-1);break;case 5:m.setRotate(90);m.postScale(-1,1);break;case 6:m.setRotate(90);break;case 7:m.setRotate(-90);m.postScale(-1,1);break;case 8:m.setRotate(-90);break;}if(!m.isIdentity()){Bitmap x=Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),m,true);if(x!=b)b.recycle();b=x;}return b;}
}
