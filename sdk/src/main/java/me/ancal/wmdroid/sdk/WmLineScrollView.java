package me.ancal.wmdroid.sdk;

import android.content.Context;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/** ScrollView under the retro line policy (WmRetro.lineScroll): a drag moves by whole rows
 * (GWES list top index), release stops without a fling and keys jump without animation.
 * With the policy off it is a plain ScrollView.
 */
public class WmLineScrollView extends ScrollView {
    private boolean dragging;
    private float virtual;
    public WmLineScrollView(Context context){super(context);}
    /** Line height for content that is not a vertical list of rows. */
    protected int lineStep(){return WmControls.ROW_HEIGHT;}
    @Override public boolean dispatchTouchEvent(MotionEvent event){
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){dragging=WmRetro.lineScroll;virtual=getScrollY();}
        try{return super.dispatchTouchEvent(event);}
        finally{if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)dragging=false;}
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event){setSmoothScrollingEnabled(!WmRetro.lineScroll);return super.dispatchKeyEvent(event);}
    @Override public void fling(int velocity){if(!WmRetro.lineScroll)super.fling(velocity);}
    @Override protected void onOverScrolled(int x,int y,boolean clampedX,boolean clampedY){
        if(dragging){
            int max=Math.max(0,getChildCount()==0?0:getChildAt(0).getHeight()-getHeight());
            virtual=Math.max(0,Math.min(max,virtual+y-getScrollY()));
            y=rowEdge(virtual,max);
        }
        super.onOverScrolled(x,y,clampedX,clampedY);
    }
    /** Nearest list top index: a vertical list snaps to its rows' tops, other content to whole lines. */
    private int rowEdge(float y,int max){
        View contents=getChildCount()==0?null:getChildAt(0);
        if(contents instanceof LinearLayout&&((LinearLayout)contents).getOrientation()==LinearLayout.VERTICAL&&((LinearLayout)contents).getChildCount()>1){
            LinearLayout rows=(LinearLayout)contents;int best=max;float distance=Math.abs(max-y);
            for(int i=0;i<rows.getChildCount();i++){View row=rows.getChildAt(i);if(row.getVisibility()==GONE)continue;float d=Math.abs(row.getTop()-y);if(d<distance){distance=d;best=row.getTop();}}
            return Math.max(0,Math.min(max,best));
        }
        int step=Math.max(1,lineStep());
        return y>=max-step/2f?max:Math.round(y/step)*step;
    }
}
