package com.myra.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LinearLayout root;
    private OrbView orb;
    private boolean listening = false;
    private int cyan = Color.rgb(0,230,255);

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(2,8,12));
        getWindow().setNavigationBarColor(Color.rgb(2,8,12));
        buildHome();
    }

    private void buildHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(18));
        root.setBackgroundColor(Color.rgb(2,8,12));
        scroll.addView(root);
        setContentView(scroll);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(10), 0, dp(12));
        TextView logo = text("◉", 30, cyan, true);
        header.addView(logo, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout titleBox = new LinearLayout(this); titleBox.setOrientation(LinearLayout.VERTICAL);
        TextView title = text("MYRA AI", 24, Color.WHITE, true);
        TextView sub = text("Your Personal Intelligence", 12, Color.rgb(170,200,215), false);
        titleBox.addView(title); titleBox.addView(sub);
        header.addView(titleBox, new LinearLayout.LayoutParams(0, -2, 1));
        TextView online = text("● ONLINE", 12, Color.rgb(0,255,125), true);
        online.setPadding(dp(12), dp(8), dp(12), dp(8)); online.setBackground(panel(Color.rgb(0,35,24), Color.rgb(0,225,120), 18));
        header.addView(online);
        root.addView(header);

        orb = new OrbView(this);
        LinearLayout.LayoutParams orbLp = new LinearLayout.LayoutParams(-1, dp(300));
        orbLp.topMargin = dp(2); orbLp.bottomMargin = dp(8);
        root.addView(orb, orbLp);

        String[] labels = {"MEMORY", "CHAT", "SOUL", "SETTINGS"};
        String[] icons = {"◈", "▣", "✿", "⚙"};
        int[] colors = {Color.rgb(0,190,255), Color.rgb(255,190,35), Color.rgb(180,130,255), Color.rgb(0,245,120)};
        for (int i=0; i<labels.length; i++) {
            final String label = labels[i];
            LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            TextView b = text(icons[i] + "     " + labels[i], 16, Color.WHITE, true);
            b.setPadding(dp(18), dp(14), dp(18), dp(14)); b.setBackground(panel(Color.rgb(8,16,22), colors[i], 24));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(235), dp(58)); bp.bottomMargin=dp(10);
            row.addView(b, bp);
            TextView connector = text("〰", 24, colors[i], true); connector.setPadding(dp(8),0,0,0); row.addView(connector);
            b.setOnClickListener(v -> openModule(label));
            root.addView(row);
        }

        LinearLayout infoRow = new LinearLayout(this); infoRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView brief = text("▮ INTELLIGENCE BRIEF\n\n• AI ready for commands\n• Project context available\n• System online", 13, Color.WHITE, false);
        brief.setPadding(dp(14), dp(14), dp(10), dp(14)); brief.setBackground(panel(Color.rgb(6,17,25), cyan, 20));
        TextView log = text("SYSTEM LOG   ● Online\n\n〰 〰 〰 〰\n\nVoice engine ready", 13, Color.WHITE, false);
        log.setPadding(dp(14), dp(14), dp(10), dp(14)); log.setBackground(panel(Color.rgb(6,17,25), Color.rgb(0,220,180), 20));
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, dp(150), 1); half.setMargins(dp(3),dp(8),dp(3),dp(8));
        infoRow.addView(brief, half); infoRow.addView(log, half); root.addView(infoRow);

        LinearLayout activity = new LinearLayout(this); activity.setGravity(Gravity.CENTER_VERTICAL); activity.setPadding(dp(8),dp(8),dp(8),dp(8));
        TextView active = text("⚡  AI CORE ACTIVE\n━━━━━━━●━━━━━━━━", 15, Color.rgb(0,245,150), true);
        TextView more = text("  MORE  ›", 15, cyan, true); more.setPadding(dp(16),dp(12),dp(16),dp(12)); more.setBackground(panel(Color.rgb(4,19,25),cyan,18)); more.setOnClickListener(v -> Toast.makeText(this,"Modules: YouTube • Coding • GitHub • Cybersecurity",Toast.LENGTH_LONG).show());
        activity.addView(active,new LinearLayout.LayoutParams(0,-2,1)); activity.addView(more); root.addView(activity);

        LinearLayout nav = new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setPadding(dp(8),dp(12),dp(8),dp(8)); nav.setBackground(panel(Color.rgb(5,16,24),cyan,28));
        String[] navs={"⌂\nHome","☏\nChat","🎙","◷\nHistory","⚙\nSettings"};
        for(String n:navs){TextView item=text(n,14,Color.WHITE,true); item.setGravity(Gravity.CENTER); item.setPadding(dp(9),dp(7),dp(9),dp(7)); nav.addView(item,new LinearLayout.LayoutParams(0,dp(65),1)); item.setOnClickListener(v->{if(n.contains("🎙")){listening=!listening;orb.setListening(listening);Toast.makeText(this,listening?"Listening mode demo ON":"Listening mode OFF",Toast.LENGTH_SHORT).show();}else if(n.contains("Chat"))openModule("CHAT");else if(n.contains("Settings"))openModule("SETTINGS");else Toast.makeText(this,"MYRA AI",Toast.LENGTH_SHORT).show();});}
        LinearLayout.LayoutParams navLp=new LinearLayout.LayoutParams(-1,-2);navLp.topMargin=dp(12);root.addView(nav,navLp);
    }

    private void openModule(String name){
        Toast.makeText(this,name+" module preview — connect AI services to enable actions.",Toast.LENGTH_LONG).show();
        if(orb!=null)orb.setListening(name.equals("CHAT"));
    }
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable panel(int fill,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));d.setStroke(dp(1),stroke);return d;}
    private int stroke=Color.rgb(0,200,230);
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
}
