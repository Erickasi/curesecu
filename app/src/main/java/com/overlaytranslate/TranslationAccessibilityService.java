package com.overlaytranslate;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.*;
import android.graphics.Rect;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.content.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class TranslationAccessibilityService extends AccessibilityService {
    public static volatile boolean enabled=true;
    WindowManager wm; ExecutorService worker=Executors.newSingleThreadExecutor();
    Map<String,String> cache=new ConcurrentHashMap<>(); Map<String,View> overlays=new HashMap<>();
    long lastScan=0;
    @Override public void onServiceConnected(){wm=(WindowManager)getSystemService(WINDOW_SERVICE);}
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(!enabled||System.currentTimeMillis()-lastScan<650)return; lastScan=System.currentTimeMillis();
        AccessibilityNodeInfo root=getRootInActiveWindow(); if(root!=null) scan(root,0);
    }
    void scan(AccessibilityNodeInfo node,int depth){
        if(node==null||depth>18)return;
        CharSequence cs=node.getText(); if(cs!=null){String s=cs.toString().trim(); if(s.length()>1&&s.length()<180&&looksEnglish(s)){
            Rect r=new Rect();node.getBoundsInScreen(r); if(r.width()>0&&r.height()>0) translate(s,r);
        }}
        for(int i=0;i<node.getChildCount();i++)scan(node.getChild(i),depth+1);
    }
    boolean looksEnglish(String s){return s.matches(".*[A-Za-z].*")&&!s.matches(".*[\\p{IsHan}\\p{IsHiragana}\\p{IsKatakana}].*");}
    void translate(String original,Rect r){
        if(cache.containsKey(original)){show(original,cache.get(original),r);return;}
        String key=getSharedPreferences("app",0).getString("api_key","");
        // MainActivity stores the key in its default preferences; read the app's default shared preferences.
        key=getSharedPreferences("com.overlaytranslate_preferences",0).getString("api_key",key);
        if(key.isEmpty())return;
        worker.execute(()->{try{
            String result=google(original,key);cache.put(original,result);
            new Handler(Looper.getMainLooper()).post(()->show(original,result,r));
        }catch(Exception ignored){}});
    }
    String google(String text,String key)throws Exception{
        URL u=new URL("https://translation.googleapis.com/language/translate/v2?key="+URLEncoder.encode(key,"UTF-8"));
        HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setRequestMethod("POST");c.setDoOutput(true);c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setRequestProperty("Content-Type","application/x-www-form-urlencoded; charset=UTF-8");
        String body="q="+URLEncoder.encode(text,"UTF-8")+"&source=en&target=pt-BR&format=text";
        try(OutputStream os=c.getOutputStream()){os.write(body.getBytes("UTF-8"));}
        String response;try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[2048];int n;while((n=in.read(b))>0)out.write(b,0,n);response=out.toString("UTF-8");}
        c.disconnect();return new JSONObject(response).getJSONObject("data").getJSONArray("translations").getJSONObject(0).getString("translatedText");
    }
    String applyDictionary(String s){
        Map<String,?> dict=getSharedPreferences("dictionary",0).getAll();
        for(String from:dict.keySet()){String to=String.valueOf(dict.get(from));s=s.replaceAll("(?i)\\b"+java.util.regex.Pattern.quote(from)+"\\b",java.util.regex.Matcher.quoteReplacement(to));}
        return s;
    }
    void show(String original,String translated,Rect r){
        String value=applyDictionary(android.text.Html.fromHtml(translated,0).toString());
        String id=original+"@"+r.left+":"+r.top; View old=overlays.remove(id);if(old!=null)try{wm.removeView(old);}catch(Exception e){}
        TextView t=new TextView(this);t.setText(value);t.setTextColor(0xff171321);t.setTextSize(13);t.setPadding(5,2,5,2);t.setBackgroundColor(0xeef4efff);t.setMaxLines(4);
        int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(Math.max(45,r.width()),Math.max(24,r.height()),type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        p.gravity=android.view.Gravity.TOP|android.view.Gravity.LEFT;p.x=r.left;p.y=r.top;try{wm.addView(t,p);overlays.put(id,t);}catch(Exception ignored){}
    }
    @Override public void onInterrupt(){}
    @Override public void onDestroy(){for(View v:overlays.values())try{wm.removeView(v);}catch(Exception e){}worker.shutdownNow();super.onDestroy();}
}