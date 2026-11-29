package com.myra.ai;

import android.content.Context;
import android.view.View;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;

public class OrbView extends View {
    private Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private float phase=0; private boolean listening=false;
    private Handler handler=new Handler(Looper.getMainLooper());
    private Runnable frame=new Runnable(){public void run(){phase+=listening?0.10f:0.035f;invalidate();handler.postDelayed(this,32);}};
    public OrbView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);handler.post(frame);}
    public void setListening(boolean b){listening=b;invalidate();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();float cx=w*.67f,cy=h*.52f;float radius=Math.min(w,h)*.27f;
        // subtle background dust
        for(int i=0;i<34;i++){float x=(float)(w*(.1+((i*37)%91)/100.0));float y=(float)(h*(.08+((i*23)%84)/100.0));p.setColor(Color.argb(60+(int)(80*Math.abs(Math.sin(phase+i))),0,220,255));p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,1.3f,p);}
        // orbital glow and rotating arcs
        p.setColor(Color.argb(listening?55:32,0,210,255));p.setStyle(Paint.Style.FILL);c.drawCircle(cx,cy,radius*1.35f,p);
        p.setColor(Color.argb(190,0,220,255));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.3f);
        c.save();c.rotate((float)Math.toDegrees(phase),cx,cy);c.drawOval(new RectF(cx-radius*1.5f,cy-radius*.55f,cx+radius*1.5f,cy+radius*.55f),p);c.restore();
        p.setColor(Color.argb(160,50,150,255));p.setStrokeWidth(1.4f);c.save();c.rotate((float)Math.toDegrees(-phase*1.3),cx,cy);c.drawOval(new RectF(cx-radius*1.0f,cy-radius*1.45f,cx+radius*1.0f,cy+radius*1.45f),p);c.restore();
        // core
        p.setStyle(Paint.Style.FILL);p.setColor(Color.argb(listening?105:75,0,170,255));c.drawCircle(cx,cy,radius*.92f,p);
        p.setColor(Color.argb(210,0,230,255));c.drawCircle(cx,cy,radius*.58f,p);
        p.setColor(Color.WHITE);c.drawCircle(cx,cy,radius*(listening?.19f:.13f)*(1+.16f*(float)Math.sin(phase*4)),p);
        // animated nodes
        for(int i=0;i<6;i++){float a=phase*(listening?2.4f:1f)+i*1.047f;float x=cx+(float)Math.cos(a)*radius*1.35f;float y=cy+(float)Math.sin(a)*radius*1.35f;p.setColor(Color.rgb(0,255,220));c.drawCircle(x,y,dp(3),p);}
        // base platform
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(Color.argb(140,0,220,255));c.drawOval(new RectF(cx-radius*1.15f,cy+radius*1.45f,cx+radius*1.15f,cy+radius*1.8f),p);
        p.setStyle(Paint.Style.FILL);p.setColor(Color.argb(60,0,200,255));c.drawOval(new RectF(cx-radius*.85f,cy+radius*1.5f,cx+radius*.85f,cy+radius*1.75f),p);
    }
    private float dp(float x){return x*getResources().getDisplayMetrics().density;}
}
