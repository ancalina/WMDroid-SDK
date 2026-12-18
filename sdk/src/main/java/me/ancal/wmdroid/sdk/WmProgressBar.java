package me.ancal.wmdroid.sdk;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** msctls_progress32 without PBS_SMOOTH: a black frame and blocks in the selection colour.
 * Block width is two thirds of the inner height, separated by a two-pixel gap (one VGA unit). */
public final class WmProgressBar extends View implements WmControls.RestyleListener {
    private final Paint paint=new Paint();private int max=100,value,fill;

    /** {@code fill} is the ARGB block colour, normally the theme selection colour. */
    public WmProgressBar(Context context,int fill){super(context);this.fill=fill;setFocusable(false);}
    /** Sets the range end; values are clamped to 0..max. Throws IllegalArgumentException when max is not positive. */
    public void setMax(int max){if(max<=0)throw new IllegalArgumentException("max must be positive");this.max=max;setProgress(value);}
    public int getMax(){return max;}
    public void setProgress(int progress){int next=Math.max(0,Math.min(max,progress));if(next==value)return;value=next;invalidate();}
    public int getProgress(){return value;}
    @Override public void onWmRestyle(android.graphics.Typeface regular,android.graphics.Typeface bold,int selection,int tabColor){fill=selection;invalidate();}
    @Override protected void onDraw(Canvas canvas){
        int w=getWidth(),h=getHeight(),b=WmMetrics.BORDER;if(w<=2*b||h<=2*b)return;
        paint.setColor(0xff000000);canvas.drawRect(0,0,w,h,paint);
        paint.setColor(isEnabled()?0xffffffff:0xffc0c0c0);canvas.drawRect(b,b,w-b,h-b,paint);
        int inner=w-4*b,block=Math.max(2,(h-4*b)*2/3),gap=2,end=2*b+Math.round(inner*(float)value/max);
        paint.setColor(fill);
        for(int x=2*b;x<end;x+=block+gap)canvas.drawRect(x,2*b,Math.min(x+block,end),h-2*b,paint);
    }
}
