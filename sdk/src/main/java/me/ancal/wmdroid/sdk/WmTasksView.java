package me.ancal.wmdroid.sdk;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

/** WM6.1 Tasks list client: optional entry bar (outres 5018), then rows of
 * completion box, priority mark, subject and optional due date. The owner keeps
 * storage, sort and filter; rows carry the owner's index back. */
public final class WmTasksView extends LinearLayout implements WmControls.RestyleListener,WmControls.LanguageListener {
    public static final class Entry {
        public final int index,priority;public final String title,due;public final boolean done,overdue;
        /** priority: 1 high, 0 normal, -1 low; due may be empty. */
        public Entry(int index,String title,int priority,boolean done,String due,boolean overdue){
            if(title==null)throw new IllegalArgumentException("Task title required");
            this.index=index;this.title=title;this.priority=Integer.signum(priority);this.done=done;this.due=due==null?"":due;this.overdue=overdue;
        }
    }
    /** Calendar toolbar short date (ko: yy-MM-dd) for an ISO yyyy-MM-dd value; empty when absent or malformed. */
    public static String shortDate(java.util.Locale locale,String iso){
        if(iso==null||!iso.matches("\\d{4}-\\d{2}-\\d{2}"))return "";
        java.util.Calendar day=new java.util.GregorianCalendar();day.clear();day.set(Integer.parseInt(iso.substring(0,4)),Integer.parseInt(iso.substring(5,7))-1,Integer.parseInt(iso.substring(8,10)),12,0,0);
        return WmDateFormats.pickerDate(locale).format(day.getTime());
    }
    public interface Listener {void toggle(Entry entry,boolean done);void open(Entry entry);void add(String subject);
        /** Tap-and-hold on a row: (x,y) in anchor coordinates. */
        void hold(Entry entry,View anchor,int x,int y);}
    private static final String HINT=" 여기를 눌러 새 작업 추가";
    private static final int BOX=22;
    private final Listener listener;
    private final FrameLayout header;
    private final EditText entryBar;
    private final Rows rows;
    private final WmScrollView scroll;
    private Entry[] entries=new Entry[0];
    private Entry selected;
    private Typeface regular,bold;
    private int selection,rowHeight;
    private boolean showDates;
    private String language="ko";

    public WmTasksView(Context context,Typeface regular,Typeface bold,int selection,Listener listener){
        super(context);if(regular==null||bold==null||listener==null)throw new IllegalArgumentException("Tasks fonts and listener required");
        this.regular=regular;this.bold=bold;this.selection=selection;this.listener=listener;setOrientation(VERTICAL);
        header=new FrameLayout(context);addView(header,new LayoutParams(-1,54));
        entryBar=new EditText(context);WmControls.input(entryBar,regular);entryBar.setSingleLine(true);entryBar.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,24);entryBar.setHintTextColor(Color.BLACK);
        entryBar.setImeOptions(EditorInfo.IME_ACTION_DONE);
        entryBar.setOnEditorActionListener((view,action,event)->{
            if(action!=EditorInfo.IME_ACTION_DONE&&(event==null||event.getKeyCode()!=KeyEvent.KEYCODE_ENTER||event.getAction()!=KeyEvent.ACTION_DOWN))return false;
            String subject=entryBar.getText().toString().trim();if(!subject.isEmpty()){entryBar.setText("");listener.add(subject);}return true;
        });
        FrameLayout.LayoutParams edit=new FrameLayout.LayoutParams(-1,40);edit.leftMargin=6;edit.rightMargin=6;edit.topMargin=6;header.addView(entryBar,edit);
        header.setVisibility(GONE);
        rows=new Rows(context);scroll=new WmScrollView(context,rows,1,WmPalette.face(selection));addView(scroll,new LayoutParams(-1,0,1));
        onWmRestyle(regular,bold,selection,WmPalette.face(selection));
    }
    /** Native Tasks options 24031/24032. */
    public void setOptions(boolean showDates,boolean entryBarVisible){this.showDates=showDates;header.setVisibility(entryBarVisible?VISIBLE:GONE);rows.invalidate();}
    public Entry selected(){return selected;}
    public void setEntries(Entry[] values){
        if(values==null)throw new IllegalArgumentException("Tasks required");Entry[] copy=values.clone();Entry retained=null;
        for(Entry entry:copy){if(entry==null)throw new IllegalArgumentException("Null task");if(selected!=null&&entry.index==selected.index)retained=entry;}
        entries=copy;selected=retained;scroll.setContentHeight(Math.max(1,entries.length*rowHeight));rows.requestLayout();rows.invalidate();
    }
    @Override public void onWmLanguageChanged(String language){this.language=language;WmControls.bindHint(entryBar,language,HINT);WmControls.bindDescription(entryBar,language,HINT);}
    @Override public void onWmRestyle(Typeface regular,Typeface bold,int selection,int tabColor){
        if(regular==null||bold==null)throw new IllegalArgumentException("Tasks fonts required");this.regular=regular;this.bold=bold;this.selection=selection;int face=WmPalette.face(selection);
        header.setBackgroundColor(face);GradientDrawable box=new GradientDrawable();box.setColor(Color.WHITE);box.setStroke(2,Color.BLACK);entryBar.setBackgroundDrawable(box);entryBar.setTypeface(regular);WmFonts.attach(entryBar,regular);
        onWmLanguageChanged(language);
        // Same white-to-face list body as the captured Contacts and Calendar clients.
        scroll.setBackgroundDrawable(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.WHITE,face}));
        rows.paint.setTypeface(regular);rows.paint.setTextSize(WmMetrics.FONT);Paint.FontMetrics fm=rows.paint.getFontMetrics();
        rowHeight=(int)Math.ceil(fm.descent-fm.ascent)+WmMetrics.BORDER+2*WmMetrics.EDGE;scroll.setContentHeight(Math.max(1,entries.length*rowHeight));rows.invalidate();
    }
    private android.graphics.Bitmap high,low;private String iconRevision;
    /** outres.192 icons 10003/10004: the native Tasks priority column. */
    private android.graphics.Bitmap priorityIcon(boolean isHigh){
        if(iconRevision==null)try{WmResources.prepare(getContext());}catch(java.io.IOException absent){}
        String revision=WmResources.revision(getContext());
        if(!revision.equals(iconRevision)){high=WmResources.iconBitmap(getContext(),"tasks/priority-high.png",32,32,"❗");low=WmResources.iconBitmap(getContext(),"tasks/priority-low.png",32,32,"⬇");iconRevision=revision;}
        return isHigh?high:low;
    }
    private final class Rows extends View {
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);final Path check=new Path();
        float downX,downY;Entry down;
        // Hold selects without opening, then asks for the tap-and-hold menu.
        final Runnable hold=()->{if(down!=null){Entry held=down;selected=held;down=null;invalidate();performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);listener.hold(held,this,(int)downX,(int)downY);}};
        Rows(Context context){super(context);setSoundEffectsEnabled(false);}
        @Override protected void onMeasure(int width,int height){setMeasuredDimension(MeasureSpec.getSize(width),resolveSize(Math.max(1,entries.length*rowHeight),height));}
        @Override protected void onDraw(Canvas canvas){
            Paint.FontMetrics fm=paint.getFontMetrics();int width=getWidth();
            for(int i=0;i<entries.length;i++){
                Entry entry=entries[i];int top=i*rowHeight,mid=top+rowHeight/2;boolean active=entry==selected;
                if(active){paint.setColor(selection);canvas.drawRect(0,top,width,top+rowHeight,paint);}
                int left=6,boxTop=mid-BOX/2;paint.setColor(Color.WHITE);canvas.drawRect(left,boxTop,left+BOX,boxTop+BOX,paint);
                paint.setColor(Color.BLACK);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);canvas.drawRect(left+1,boxTop+1,left+BOX-1,boxTop+BOX-1,paint);
                if(entry.done){check.reset();check.moveTo(left+5,mid);check.lineTo(left+9,mid+5);check.lineTo(left+17,mid-6);paint.setStrokeWidth(3);canvas.drawPath(check,paint);}
                paint.setStyle(Paint.Style.FILL);float baseline=mid-(fm.ascent+fm.descent)/2f;
                if(entry.priority!=0)canvas.drawBitmap(priorityIcon(entry.priority>0),left+BOX+2,mid-16,paint);
                paint.setColor(active?Color.WHITE:entry.overdue&&!entry.done?Color.RED:Color.BLACK);
                float right=width-6;if(showDates&&!entry.due.isEmpty()){float w=WmFonts.measure(paint,entry.due);WmFonts.draw(canvas,entry.due,right-w,baseline,paint);right-=w+10;}
                int saved=canvas.save();canvas.clipRect(left+BOX+34,top,Math.max(left+BOX+34,right),top+rowHeight);WmFonts.draw(canvas,entry.title,left+BOX+36,baseline,paint);canvas.restoreToCount(saved);
            }
        }
        private Entry hit(float y){int index=(int)(y/Math.max(1,rowHeight));return y<0||index>=entries.length?null:entries[index];}
        @Override public boolean onTouchEvent(MotionEvent event){
            int action=event.getActionMasked(),slop=ViewConfiguration.get(getContext()).getScaledTouchSlop();
            if(action==MotionEvent.ACTION_DOWN){downX=event.getX();downY=event.getY();down=hit(downY);if(down!=null)postDelayed(hold,ViewConfiguration.getLongPressTimeout());return down!=null;}
            if(down==null){removeCallbacks(hold);return action!=MotionEvent.ACTION_DOWN;}
            if(action==MotionEvent.ACTION_MOVE){if(Math.abs(event.getX()-downX)>slop||Math.abs(event.getY()-downY)>slop){down=null;removeCallbacks(hold);}return true;}
            if(action==MotionEvent.ACTION_UP){removeCallbacks(hold);Entry target=down;down=null;if(hit(event.getY())!=target)return true;performClick();
                if(downX<6+BOX+8)listener.toggle(target,!target.done);else{selected=target;invalidate();listener.open(target);}return true;}
            removeCallbacks(hold);down=null;return true;
        }
        @Override public boolean performClick(){super.performClick();return true;}
    }
}
