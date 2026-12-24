package com.relay.actionchat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.widget.*;

public class MainActivity extends Activity {
    private static final int BG=0xfffbfcfe, INK=0xff182335, MUTED=0xff64748b, TEAL=0xff005d62, SOFT=0xffe4f2f0;
    private LinearLayout root,messages;
    private ScrollView scroll;
    private EditText input;
    private TextView permissionStatus;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BG);
        root.setPadding(dp(16),dp(12),dp(16),dp(12));
        if(android.os.Build.VERSION.SDK_INT>=30){
            root.setOnApplyWindowInsetsListener((v,insets)-> {
                android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime());
                v.setPadding(dp(16)+bars.left,dp(12)+bars.top,dp(16)+bars.right,dp(12)+bars.bottom);return insets;
            });
        }
        setContentView(root);
        LinearLayout top=row();
        TextView logo=label("R",24,Color.WHITE,true);logo.setGravity(Gravity.CENTER);logo.setBackground(bg(TEAL,12));
        top.addView(logo,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout brand=new LinearLayout(this);brand.setOrientation(1);brand.setPadding(dp(11),0,0,0);
        brand.addView(label("relay.",25,INK,true));brand.addView(label("ACTION CHAT",11,MUTED,true));
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        Button fresh=button("New chat",false);fresh.setOnClickListener(v->welcome());top.addView(fresh);root.addView(top);
        permissionStatus=label("",13,MUTED,false);permissionStatus.setPadding(0,dp(14),0,0);root.addView(permissionStatus);
        Button settings=button("Scroll control settings",false);
        settings.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Optional scroll controls")
            .setMessage("Relay can display manual scroll buttons in YouTube and supported browsers. Each press sends one gesture. It does not read the screen or automatically select videos. Enable only if you want this feature.")
            .setNegativeButton("Cancel",null).setPositiveButton("Open settings",(d,w)->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))).show());
        root.addView(settings);
        scroll=new ScrollView(this);scroll.setFillViewport(true);
        messages=new LinearLayout(this);messages.setOrientation(1);messages.setPadding(0,dp(14),0,dp(14));scroll.addView(messages);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout compose=new LinearLayout(this);compose.setOrientation(1);compose.setPadding(dp(12),dp(8),dp(8),dp(8));compose.setBackground(bg(Color.WHITE,16));
        TextView fieldLabel=label("Command",12,MUTED,true);compose.addView(fieldLabel);
        input=new EditText(this);input.setSingleLine(false);input.setMaxLines(3);input.setTextColor(INK);input.setTextSize(16);input.setHint("Play Brown Rang");input.setImeOptions(EditorInfo.IME_ACTION_SEND);
        input.setContentDescription("Command");compose.addView(input,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout actions=row();TextView mode=label("Local commands · no AI API",12,MUTED,false);actions.addView(mode,new LinearLayout.LayoutParams(0,-2,1));Button send=button("Send",true);actions.addView(send);compose.addView(actions);root.addView(compose);
        send.setOnClickListener(v->submit());input.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_SEND){submit();return true;}return false;});
        welcome();handleLink(getIntent());
    }
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);handleLink(i);}
    @Override protected void onResume(){super.onResume();if(permissionStatus!=null)permissionStatus.setText(isScrollEnabled()?"Scroll controls enabled · tap overlay on supported app":"Scroll controls off · optional permission");}
    private boolean isScrollEnabled(){
        String all=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if(all==null)return false;
        ComponentName target=new ComponentName(this,ScrollService.class);
        for(String value:all.split(":"))if(target.equals(ComponentName.unflattenFromString(value)))return true;
        return false;
    }
    private void handleLink(Intent intent){
        Uri u=intent==null?null:intent.getData();
        if(u==null||!"relay".equals(u.getScheme())||!"search".equals(u.getHost()))return;
        String q=u.getQueryParameter("query");if(q==null||q.trim().isEmpty()||q.length()>500)return;
        final CommandParser.Action action=CommandParser.youtube(q);
        new AlertDialog.Builder(this).setTitle("Open YouTube search?").setMessage(action.query)
            .setNegativeButton("Cancel",null).setPositiveButton("Open",(d,w)->{addMessage("Website request: "+action.query,true);showAction(action,false);open(action);}).show();
    }
    private void welcome(){
        messages.removeAllViews();
        TextView heading=label("Tell me what to do.",29,INK,true);heading.setGravity(Gravity.CENTER);heading.setPadding(0,dp(26),0,dp(8));messages.addView(heading);
        TextView sub=label("Open apps and search with everyday commands.",15,MUTED,false);sub.setGravity(Gravity.CENTER);messages.addView(sub);
        for(String s:new String[]{"Play Brown Rang","Brown Rang bajao","Open YouTube search new song","Search Google for Android tutorials","Open Instagram"}){
            Button b=button(s,false);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);messages.addView(b,lp);b.setOnClickListener(v->{input.setText(s);input.setSelection(s.length());});
        }
    }
    private void submit(){
        String s=input.getText().toString().trim();if(s.isEmpty())return;
        if(messages.getChildCount()>0&&messages.getChildAt(0) instanceof TextView&&((TextView)messages.getChildAt(0)).getText().toString().equals("Tell me what to do."))messages.removeAllViews();
        input.setText("");addMessage(s,true);CommandParser.Action action=CommandParser.parse(s);
        if(action==null){addMessage("Try “Play Brown Rang”, “Open YouTube” or “Search Google for Android tutorials”.",false);return;}
        showAction(action,true);
    }
    private void showAction(CommandParser.Action a,boolean autoOpen){
        addMessage("Ready: "+a.destination+" · "+a.query+(a.destination.equals("YouTube")?". Select the video yourself in YouTube.":""),false);
        Button b=button("Open "+a.destination,true);messages.addView(b);b.setOnClickListener(v->open(a));if(autoOpen)open(a);
    }
    private void addMessage(String text,boolean user){
        TextView v=label(text,16,INK,false);v.setPadding(dp(13),dp(10),dp(13),dp(10));v.setBackground(bg(user?SOFT:Color.WHITE,13));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.gravity=user?Gravity.END:Gravity.START;p.topMargin=dp(10);messages.addView(v,p);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }
    private void open(CommandParser.Action a){
        Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse(a.url));
        if(a.destination.equals("YouTube")){i.setPackage("com.google.android.youtube");try{startActivity(i);return;}catch(ActivityNotFoundException ignored){i.setPackage(null);}}
        try{startActivity(i);}catch(ActivityNotFoundException e){Toast.makeText(this,"No supported app or browser installed.",Toast.LENGTH_LONG).show();}
    }
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private Button button(String s,boolean primary){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setMinimumHeight(dp(48));b.setTextColor(primary?Color.WHITE:TEAL);b.setBackground(bg(primary?TEAL:SOFT,10));b.setPadding(dp(12),dp(8),dp(12),dp(8));return b;}
}
