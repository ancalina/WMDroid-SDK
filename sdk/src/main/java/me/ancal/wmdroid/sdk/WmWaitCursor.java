package me.ancal.wmdroid.sdk;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

/** Native busy wheel centred in its bounds, as SetCursor(IDC_WAIT) shows it.
 * Frames are shellres.192 bitmaps 4896-4911 (pack role status/wait/wait-NN.png, 64x64 VGA pixels).
 * Without a pack an authored four-colour wheel is drawn. The view never consumes touches. */
public final class WmWaitCursor extends View {
    static final int FRAMES=16,SIZE=64;
    // shortcut: frame period is not yet measured from gwes; replace with the native timer value when found.
    static final int FRAME_MS=100;
    private static String revision;
    private static Bitmap[] art;
    private static boolean missing;
    private static Paint fallback;
    private final long startedAt=SystemClock.uptimeMillis();
    private final Runnable tick=new Runnable(){public void run(){invalidate();postDelayed(this,FRAME_MS);}};

    public WmWaitCursor(Context context){super(context);setClickable(false);setFocusable(false);}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();removeCallbacks(tick);postDelayed(tick,FRAME_MS);}
    @Override protected void onDetachedFromWindow(){removeCallbacks(tick);super.onDetachedFromWindow();}
    @Override protected void onDraw(Canvas canvas){draw(canvas,this,startedAt);}

    /** Draw the frame for the time elapsed since startedAt, centred in view. */
    static void draw(Canvas canvas,View view,long startedAt){
        int frame=(int)(((SystemClock.uptimeMillis()-startedAt)/FRAME_MS)%FRAMES);
        float left=(view.getWidth()-SIZE)/2f,top=(view.getHeight()-SIZE)/2f;
        Bitmap bitmap=frame(view.getContext(),frame);
        if(bitmap!=null)canvas.drawBitmap(bitmap,left,top,null);
        else drawAuthored(canvas,left,top,frame);
    }
    private static Bitmap frame(Context context,int frame){
        String current=WmResources.revision(context);
        if(!current.equals(revision)){revision=current;art=new Bitmap[FRAMES];missing=false;}
        if(art[frame]==null&&!missing){
            try{art[frame]=WmResources.bitmap(context,String.format(java.util.Locale.ROOT,"status/wait/wait-%02d.png",frame+1),SIZE,SIZE);}
            catch(java.io.IOException|RuntimeException absent){missing=true;}
        }
        return art[frame];
    }
    private static void drawAuthored(Canvas canvas,float left,float top,int frame){
        if(fallback==null)fallback=new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint p=fallback;
        p.setStyle(Paint.Style.FILL);p.setColor(0xfff0f0f0);canvas.drawRect(left,top,left+SIZE,top+SIZE,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);p.setColor(0xff8b9494);canvas.drawRect(left+0.5f,top+0.5f,left+SIZE-0.5f,top+SIZE-0.5f,p);
        p.setStyle(Paint.Style.FILL);
        RectF wheel=new RectF(left+6,top+6,left+SIZE-6,top+SIZE-6);
        int[] colors={0xffe03030,0xff2f9a2f,0xfff5c000,0xff1f6fd0};
        float start=-90+frame*360f/FRAMES;
        for(int i=0;i<4;i++){p.setColor(colors[i]);canvas.drawArc(wheel,start+i*90,90,true,p);}
    }
}
