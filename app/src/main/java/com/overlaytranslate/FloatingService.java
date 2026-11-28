package com.overlaytranslate;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import android.widget.*;

public class FloatingService extends Service {
    WindowManager wm; View bubble; WindowManager.LayoutParams params;
    @Override public IBinder onBind(Intent i){return null;}
    @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        TextView v=new TextView(this);v.setText("文");v.setTextColor(-1);v.setTextSize(22);v.setGravity(Gravity.CENTER);v.setBackgroundColor(0xff6750a4);v.setElevation(12);
        bubble=v; int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
        params=new WindowManager.LayoutParams(58,58,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);params.gravity=Gravity.TOP|Gravity.START;params.x=24;params.y=180;
        wm.addView(bubble,params);
        final float[] down={0,0}; final int[] start={0,0}; final boolean[] moved={false};
        v.setOnTouchListener((view,event)->{switch(event.getAction()){
            case MotionEvent.ACTION_DOWN: down[0]=event.getRawX();down[1]=event.getRawY();start[0]=params.x;start[1]=params.y;moved[0]=false;return true;
            case MotionEvent.ACTION_MOVE: int dx=(int)(event.getRawX()-down[0]),dy=(int)(event.getRawY()-down[1]);if(Math.abs(dx)+Math.abs(dy)>8)moved[0]=true;params.x=start[0]+dx;params.y=start[1]+dy;wm.updateViewLayout(bubble,params);return true;
            case MotionEvent.ACTION_UP: if(!moved[0]){if(event.getEventTime()-event.getDownTime()>450)openDictionary();else TranslationAccessibilityService.enabled=!TranslationAccessibilityService.enabled; } return true;
        }return true;});
        v.setOnLongClickListener(view->{openDictionary();return true;});
    }
    void openDictionary(){Intent i=new Intent(this,DictionaryActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}
    @Override public void onDestroy(){if(bubble!=null)wm.removeView(bubble);super.onDestroy();}
}