package com.relay.actionchat;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** No content retrieval, no automatic tapping or playback. Each gesture requires a user tap. */
public final class ScrollService extends AccessibilityService {
    private final Set<String> allowed=new HashSet<>(Arrays.asList("com.google.android.youtube","com.android.chrome","org.mozilla.firefox","com.sec.android.app.sbrowser"));
    private WindowManager wm;
    private LinearLayout overlay;
    private String foreground="";
    private boolean dismissed=false, busy=false;
    @Override protected void onServiceConnected(){wm=(WindowManager)getSystemService(WINDOW_SERVICE);}
    @Override public void onAccessibilityEvent(AccessibilityEvent e){
        if(e==null||e.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||e.getPackageName()==null)return;
        String pkg=e.getPackageName().toString();
        if(pkg.equals(getPackageName())){
            if(e.getClassName()!=null&&e.getClassName().toString().equals(MainActivity.class.getName())){foreground=pkg;dismissed=false;removeOverlay();}
            return;
        }
        if(!pkg.equals(foreground)){foreground=pkg;dismissed=false;}
        if(allowed.contains(foreground)&&!dismissed)showOverlay();else removeOverlay();
    }
    private void showOverlay(){
        if(overlay!=null||wm==null)return;
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(4),dp(4),dp(4),dp(4));
        GradientDrawable background=new GradientDrawable();background.setColor(0xf2133440);background.setCornerRadius(dp(12));panel.setBackground(background);
        addButton(panel,"↑","Scroll up",()->scroll(false));
        addButton(panel,"↓","Scroll down",()->scroll(true));
        addButton(panel,"×","Hide scroll controls",()->{dismissed=true;removeOverlay();});
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
          WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.END|Gravity.CENTER_VERTICAL;p.x=dp(5);
        try{wm.addView(panel,p);overlay=panel;}catch(RuntimeException ex){overlay=null;}
    }
    private void addButton(LinearLayout panel,String text,String desc,Runnable run){
        Button button=new Button(this);button.setText(text);button.setTextSize(19);button.setContentDescription(desc);button.setMinWidth(dp(48));button.setMinHeight(dp(48));button.setAllCaps(false);
        panel.addView(button,new LinearLayout.LayoutParams(dp(52),dp(52)));button.setOnClickListener(v->run.run());
    }
    private void scroll(boolean down){
        if(busy||overlay==null||!allowed.contains(foreground))return;
        Point size=new Point();wm.getDefaultDisplay().getRealSize(size);
        float x=size.x*0.45f,y1=size.y*(down?0.72f:0.32f),y2=size.y*(down?0.32f:0.72f);
        Path path=new Path();path.moveTo(x,y1);path.lineTo(x,y2);
        GestureDescription g=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,350)).build();
        busy=true;boolean sent=dispatchGesture(g,new GestureResultCallback(){
            @Override public void onCompleted(GestureDescription g){busy=false;}
            @Override public void onCancelled(GestureDescription g){busy=false;}
        },null);if(!sent){busy=false;Toast.makeText(this,"Scroll unavailable.",Toast.LENGTH_SHORT).show();}
    }
    private void removeOverlay(){if(overlay!=null){try{wm.removeView(overlay);}catch(IllegalArgumentException ignored){}overlay=null;}}
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void onInterrupt(){busy=false;removeOverlay();}
    @Override public void onDestroy(){removeOverlay();super.onDestroy();}
}
