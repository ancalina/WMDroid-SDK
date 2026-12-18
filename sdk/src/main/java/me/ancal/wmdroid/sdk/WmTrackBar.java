package me.ancal.wmdroid.sdk;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

/** Discrete GDI trackbar in logical VGA pixels: sunken channel, square thumb, ticks at tenths.
 * Values snap to the step for touch and arrow keys alike; Change runs only on a new value.
 */
public final class WmTrackBar extends View implements WmControls.RestyleListener,WmControls.LanguageListener {
    public interface Change {void set(int value);}
    private final Paint paint=new Paint();
    private final int min,max,step;
    private final String description;
    private final Change change;
    private int value,face;
    private String language;

    /** description is a Korean source key, formatted with the value (for example "화면 밝기 %d%%"). */
    public WmTrackBar(Context context,int min,int max,int step,int value,int accent,String description,String language,Change change){
        super(context);
        if(max<=min||step<=0||(max-min)%step!=0)throw new IllegalArgumentException("Range must be a whole number of steps");
        if(change==null)throw new IllegalArgumentException("Change required");
        this.min=min;this.max=max;this.step=step;this.description=description;this.language=language;this.change=change;
        face=WmPalette.face(accent);setFocusable(true);setValue(value);
    }
    public int getValue(){return value;}
    /** Sets without notifying, as a host restoring state would. */
    public void setValue(int next){value=snap(next);describe();invalidate();}
    @Override public void onWmRestyle(android.graphics.Typeface regular,android.graphics.Typeface bold,int selection,int tabColor){face=WmPalette.face(selection);invalidate();}
    @Override public void onWmLanguageChanged(String language){this.language=language;describe();}
    private int snap(int next){return min+Math.round((Math.max(min,Math.min(max,next))-min)/(float)step)*step;}
    private void describe(){
        if(description!=null)setContentDescription(String.format(WmStrings.locale(language),WmStrings.text(getContext(),language,description),value));
    }
    private void choose(int next){next=snap(next);if(next==value)return;setValue(next);change.set(next);}
    private void fill(Canvas canvas,int color,float l,float t,float r,float b){paint.setColor(color);canvas.drawRect(l,t,r,b,paint);}
    @Override protected void onDraw(Canvas canvas){
        float y=getHeight()/2f,l=18,r=getWidth()-18,x=l+(r-l)*(value-min)/(max-min);
        fill(canvas,0xff808080,l,y-3,r,y+3);fill(canvas,0xffffffff,l,y+1,r,y+3);
        for(int i=0;i<=10;i++)fill(canvas,0xff000000,l+(r-l)*i/10f,y+18,l+(r-l)*i/10f+2,y+24);
        fill(canvas,isEnabled()?face:0xffcccccc,x-12,y-14,x+12,y+14);
        fill(canvas,0xffffffff,x-12,y-14,x+10,y-12);fill(canvas,0xffffffff,x-12,y-14,x-10,y+12);
        fill(canvas,0xff000000,x+10,y-14,x+12,y+14);fill(canvas,0xff000000,x-12,y+12,x+12,y+14);
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        if(!isEnabled())return false;
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:case MotionEvent.ACTION_MOVE:case MotionEvent.ACTION_UP:
                getParent().requestDisallowInterceptTouchEvent(true);
                float at=Math.max(0,Math.min(1,(event.getX()-18)/(getWidth()-36)));choose(Math.round(min+at*(max-min)));
                if(event.getActionMasked()==MotionEvent.ACTION_UP)performClick();
                return true;
            default:return true;
        }
    }
    @Override public boolean onKeyDown(int key,KeyEvent event){
        if(isEnabled()&&(key==KeyEvent.KEYCODE_DPAD_LEFT||key==KeyEvent.KEYCODE_DPAD_RIGHT)){choose(value+(key==KeyEvent.KEYCODE_DPAD_RIGHT?step:-step));return true;}
        return super.onKeyDown(key,event);
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
