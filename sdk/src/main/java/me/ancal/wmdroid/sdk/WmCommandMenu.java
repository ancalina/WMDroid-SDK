package me.ancal.wmdroid.sdk;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.SparseBooleanArray;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import java.util.ArrayList;

/** Logical-window command popup. Root uses the native command-centre anchor.
 * Child menus retain their parent and open beside its selected row, clamped to
 * the client area. Child placement/scroll metrics remain Android adaptations.
 */
public final class WmCommandMenu extends FrameLayout implements WmControls.BackHandler,WmControls.RestyleListener {
    private final WmCommandBar bar;
    private final boolean right;
    private final WmCalendarHeader toolbar;
    private final WmMonthCalendarHeader monthHeader;
    private final int toolbarCommand;
    private final View point;
    private final int pointX,pointY;
    private final FrameLayout frame;
    /** Root menu; use activeMenu() for the currently open child. */
    public final WmRadioMenu menu;
    private final Runnable onDismiss;
    private final WmRadioMenu.Selection action;
    private final String selectedSuffix;
    private Typeface font;
    private int selection;
    private boolean dismissed;
    private View previousFocus;
    private final SparseBooleanArray characterKeys=new SparseBooleanArray();
    private final ArrayList<Level> levels=new ArrayList<>();
    private static final class Level {
        final WmMenuItem[] entries;final WmRadioMenu body;final FrameLayout frame;final WmScrollView scroll;final int parentRow;
        int selected=-1;
        boolean initialReveal;
        Level(WmMenuItem[] entries,WmRadioMenu body,FrameLayout frame,WmScrollView scroll,int parentRow){this.entries=entries;this.body=body;this.frame=frame;this.scroll=scroll;this.parentRow=parentRow;}
    }
    /** Compatible flat API: callbacks receive the selected array index. */
    public WmCommandMenu(Context context,WmCommandBar bar,boolean right,Typeface font,String[] labels,int selected,String selectedSuffix,int selection,WmRadioMenu.Selection action,Runnable onDismiss){
        this(context,bar,right,font,legacy(labels,selected),selectedSuffix,selection,action,onDismiss);
    }
    /** Tree API: only enabled leaf commands dispatch, using WmMenuItem.id. */
    public WmCommandMenu(Context context,WmCommandBar bar,boolean right,Typeface font,WmMenuItem[] entries,String selectedSuffix,int selection,WmRadioMenu.Selection action,Runnable onDismiss){
        this(context,bar,right,null,null,0,null,0,0,font,entries,selectedSuffix,selection,action,onDismiss);
    }
    /** Tap-and-hold menu: top-left at (x,y) in anchor coordinates, flipped/clamped to stay on screen. */
    public WmCommandMenu(Context context,View anchor,int x,int y,Typeface font,WmMenuItem[] entries,String selectedSuffix,int selection,WmRadioMenu.Selection action,Runnable onDismiss){
        this(context,null,false,null,null,0,anchor,x,y,font,entries,selectedSuffix,selection,action,onDismiss);
    }
    /** Calendar toolbar command, hosted in the enclosing WmWindow.popupLayer(). */
    public WmCommandMenu(Context context,WmCalendarHeader toolbar,int command,Typeface font,String[] labels,int selected,String selectedSuffix,int selection,WmRadioMenu.Selection action,Runnable onDismiss){
        this(context,null,false,toolbar,null,command,null,0,0,font,legacy(labels,selected),selectedSuffix,selection,action,onDismiss);
    }
    WmCommandMenu(Context context,WmMonthCalendarHeader header,Typeface font,String[] labels,int selected,int selection,WmRadioMenu.Selection action,Runnable onDismiss){
        this(context,null,false,null,header,0,null,0,0,font,legacy(labels,selected),"",selection,action,onDismiss);
    }
    private WmCommandMenu(Context context,WmCommandBar bar,boolean right,WmCalendarHeader toolbar,WmMonthCalendarHeader monthHeader,int command,View point,int pointX,int pointY,Typeface font,WmMenuItem[] entries,String selectedSuffix,int selection,WmRadioMenu.Selection action,Runnable onDismiss){
        super(context);if(bar==null&&toolbar==null&&monthHeader==null&&point==null||action==null)throw new IllegalArgumentException("Command anchor/action required");
        if(toolbar!=null&&command!=WmCalendarHeader.YEAR_PICKER&&command!=WmCalendarHeader.MONTH_PICKER&&command!=WmCalendarHeader.WEEK_PICKER)throw new IllegalArgumentException("Invalid Calendar toolbar command");
        this.bar=bar;this.right=right;this.toolbar=toolbar;this.monthHeader=monthHeader;this.toolbarCommand=command;this.point=point;this.pointX=pointX;this.pointY=pointY;this.font=font;this.selectedSuffix=selectedSuffix;this.selection=selection;this.action=action;this.onDismiss=onDismiss;
        setFocusable(true);setFocusableInTouchMode(true);setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
        setOnClickListener(v->dismiss());Level root=addLevel(entries,-1);menu=root.body;frame=root.frame;
    }
    private static WmMenuItem[] legacy(String[] labels,int selected){
        if(labels==null||labels.length==0||selected < -1||selected>=labels.length)throw new IllegalArgumentException("Invalid command menu");
        WmMenuItem[] entries=new WmMenuItem[labels.length];for(int i=0;i<labels.length;i++)entries[i]=WmMenuItem.checked(i,labels[i],i==selected);return entries;
    }
    private Level addLevel(WmMenuItem[] entries,int parentRow){
        if(entries==null||entries.length==0)throw new IllegalArgumentException("Empty command menu");
        final int depth=levels.size();WmMenuItem[] copy=entries.clone();
        WmRadioMenu body=new WmRadioMenu(getContext(),font,copy,selectedSuffix,selection,index->choose(depth,copy,index,false));
        body.useCommandCaptions();
        FrameLayout panel=new FrameLayout(getContext());panel.setBackgroundDrawable(body.getBackground());panel.setOnClickListener(v->{});body.setBackgroundDrawable(null);
        WmScrollView scroll=new WmScrollView(getContext(),body);WmPaint paint=new WmPaint(getContext(),false,WmPaint.Role.MENU);
        paint.addView(scroll,new FrameLayout.LayoutParams(-1,-1));panel.addView(paint,new FrameLayout.LayoutParams(-1,-1));
        Level level=new Level(copy,body,panel,scroll,parentRow);levels.add(level);addView(panel,new FrameLayout.LayoutParams(-2,-2));return level;
    }
    private void initializeSelection(Level level,boolean first){
        int index=first?0:-1;
        // GWES 38708: the first default flag wins, before enabled/separator guards.
        for(int i=0;i<level.entries.length;i++)if(level.entries[i].defaultCommand){index=i;break;}
        level.selected=index;level.initialReveal=index>=0;level.body.setCommandSelected(index);
    }
    private void choose(int depth,WmMenuItem[] source,int index,boolean keyboard){
        if(dismissed||depth>=levels.size())return;Level parent=levels.get(depth);
        if(parent.entries!=source||index<0||index>=source.length)return;WmMenuItem item=parent.entries[index];
        if(!parent.body.isEnabled()||!item.enabled||item.separator)return;
        if(item.hasChildren()){
            // GWES 7BFEC: another DOWN on the selected open parent closes its child.
            if(!keyboard&&parent.selected==index&&depth+1<levels.size()&&levels.get(depth+1).parentRow==index){
                parent.selected=-1;trim(depth+1);return;
            }
            trim(depth+1);parent.selected=index;parent.body.setCommandSelected(index);initializeSelection(addLevel(item.children(),index),keyboard);requestLayout();
        }else{dismiss();action.choose(item.id);}
    }
    private void trim(int keep){
        for(int i=levels.size()-1;i>=keep;i--){Level child=levels.remove(i);removeView(child.frame);}
        if(!levels.isEmpty()){Level parent=levels.get(levels.size()-1);parent.body.setCommandSelected(parent.selected);}
        requestLayout();
    }
    public WmRadioMenu activeMenu(){return levels.get(levels.size()-1).body;}
    public int depth(){return levels.size();}
    WmScrollView rootScroll(){return levels.get(0).scroll;}
    /** Consume Back for one child; false lets the containing shell close the root. */
    @Override public boolean back(){if(dismissed||levels.size()<2)return false;trim(levels.size()-1);return true;}
    private boolean end(){
        if(dismissed)return false;dismissed=true;if(bar!=null){bar.key(right).setSelected(false);bar.key(right).setPressed(false);}
        for(Level level:levels)level.body.setSubmenuSelected(-1);return true;
    }
    public void dismiss(){
        if(!end())return;
        restoreFocus();
        if(getParent() instanceof ViewGroup)((ViewGroup)getParent()).removeView(this);
        if(onDismiss!=null)onDismiss.run();
    }
    private void restoreFocus(){View old=previousFocus;previousFocus=null;if(old!=null&&hasFocus()&&old.isShown())old.requestFocus();}
    private static boolean commandKey(int key){return key==KeyEvent.KEYCODE_DPAD_UP||key==KeyEvent.KEYCODE_DPAD_DOWN||key==KeyEvent.KEYCODE_DPAD_LEFT||key==KeyEvent.KEYCODE_DPAD_RIGHT||key==KeyEvent.KEYCODE_DPAD_CENTER||key==KeyEvent.KEYCODE_ESCAPE||WmControls.isEnterKey(key);}
    private boolean character(char value){
        if(dismissed||!isEnabled()||getWindowToken()==null||!isShown())return false;
        int depth=levels.size()-1;Level level=levels.get(depth);if(!level.body.isEnabled())return false;
        int first=-1,count=0;boolean matched=false;
        for(int offset=1;offset<=level.entries.length;offset++){
            int index=(level.selected+offset)%level.entries.length;WmMenuItem item=level.entries[index];
            // GWES 37180 compares the unit after the first '&', including '&&'.
            int marker=item.label.indexOf('&');
            if(item.separator||marker<0||marker+1>=item.label.length()||Character.toUpperCase(item.label.charAt(marker+1))!=Character.toUpperCase(value))continue;
            matched=true;if(!item.enabled)continue;if(first<0)first=index;count++;
        }
        if(count==1)choose(depth,level.entries,first,true);
        else if(count>1){level.selected=first;level.body.setCommandSelected(first);}
        else if(matched)dismiss();
        return true;
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event){
        int key=event.getKeyCode();
        if(!commandKey(key)){
            if(event.getAction()==KeyEvent.ACTION_UP&&characterKeys.get(key)){characterKeys.delete(key);return true;}
            if((event.getMetaState()&(KeyEvent.META_CTRL_MASK|KeyEvent.META_META_MASK))!=0)return false;
            if(event.getAction()==KeyEvent.ACTION_MULTIPLE){
                String text=WmCharacterSearch.characters(event);if(text==null)return super.dispatchKeyEvent(event);
                boolean handled=false;for(int i=0;i<text.length();i++){char value=text.charAt(i);if(value<32||!character(value))break;handled=true;}return handled;
            }
            if(event.getAction()==KeyEvent.ACTION_DOWN){
                int value=event.getUnicodeChar(event.getMetaState()&~KeyEvent.META_ALT_MASK);
                if(value>=32&&value<=0xffff&&character((char)value)){characterKeys.put(key,true);return true;}
            }
            return super.dispatchKeyEvent(event);
        }
        if(!event.hasNoModifiers())return false;
        if(dismissed||!isEnabled()||getWindowToken()==null||!isShown())return false;
        if(event.getAction()==KeyEvent.ACTION_UP)return true;
        if(event.getAction()!=KeyEvent.ACTION_DOWN)return false;
        Level level=levels.get(levels.size()-1);if(!level.body.isEnabled())return false;
        if(key==KeyEvent.KEYCODE_ESCAPE||key==KeyEvent.KEYCODE_DPAD_LEFT){
            if(!back()&&event.getRepeatCount()==0)dismiss();return true;
        }
        if(key==KeyEvent.KEYCODE_DPAD_UP||key==KeyEvent.KEYCODE_DPAD_DOWN){
            int step=key==KeyEvent.KEYCODE_DPAD_DOWN?1:-1,index=level.selected;
            for(int tried=0;tried<level.entries.length;tried++){
                index=index<0?(step>0?0:level.entries.length-1):(index+step+level.entries.length)%level.entries.length;
                // Popup +52 bit0 skips separators, but retains disabled candidates.
                if(!level.entries[index].separator){level.selected=index;level.body.setCommandSelected(index);break;}
            }
            return true;
        }
        int index=level.selected;if(index<0)return true;WmMenuItem item=level.entries[index];
        if(!item.enabled||item.separator||key==KeyEvent.KEYCODE_DPAD_RIGHT&&!item.hasChildren())return true;
        choose(levels.size()-1,level.entries,index,true);
        return true;
    }
    @Override public boolean dispatchTouchEvent(MotionEvent event){
        // Keep an open parent until its row handles DOWN; other ancestor touches trim.
        if(event.getActionMasked()==MotionEvent.ACTION_DOWN&&!dismissed){
            for(int i=levels.size()-1;i>=0;i--){
                Level parent=levels.get(i);FrameLayout panel=parent.frame;
                if(event.getX()>=panel.getLeft()&&event.getX()<panel.getRight()&&event.getY()>=panel.getTop()&&event.getY()<panel.getBottom()){
                    if(i+1<levels.size()){
                        int index=levels.get(i+1).parentRow;View row=parent.body.row(index);
                        Rect bounds=new Rect(0,0,row.getWidth(),row.getHeight());offsetDescendantRectToMyCoords(row,bounds);
                        if(parent.selected!=index||!parent.body.isEnabled()||!row.isEnabled()||!bounds.contains((int)event.getX(),(int)event.getY()))trim(i+1);
                    }
                    break;
                }
            }
        }
        return super.dispatchTouchEvent(event);
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        int width=MeasureSpec.getSize(widthSpec),height=MeasureSpec.getSize(heightSpec);setMeasuredDimension(width,height);
        int available=Math.max(0,bar!=null?height-2*WmMetrics.BAR:height);
        for(Level level:levels){
            int menuWidth=Math.min(width,Math.max(48,level.body.menuWidth()));level.body.measure(MeasureSpec.makeMeasureSpec(menuWidth,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
            int naturalHeight=level.body.getMeasuredHeight();if(naturalHeight>available)menuWidth=Math.min(width,menuWidth+26);
            level.frame.measure(MeasureSpec.makeMeasureSpec(menuWidth,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.min(naturalHeight,available),MeasureSpec.EXACTLY));
        }
    }
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        int bottom=bar!=null?getHeight()-WmMetrics.BAR:getHeight();
        int left,top;
        if(bar!=null){
            int anchor=right?getWidth()-WmCommandBar.KEY_WIDTH/2:WmCommandBar.KEY_WIDTH/2;
            left=Math.max(0,Math.min(getWidth()-frame.getMeasuredWidth(),anchor-frame.getMeasuredWidth()/2));top=bottom-frame.getMeasuredHeight();
        }else if(point!=null){
            Rect at=new Rect(pointX,pointY,pointX,pointY);((ViewGroup)getParent()).offsetDescendantRectToMyCoords(point,at);
            int width=frame.getMeasuredWidth(),height=frame.getMeasuredHeight();
            // TrackPopupMenu: flip left/up when the menu would leave the client area.
            left=at.left+width<=getWidth()?at.left:at.left-width;left=Math.max(0,Math.min(getWidth()-width,left));
            top=at.top+height<=bottom?at.top:at.top-height;top=Math.max(0,Math.min(bottom-height,top));
        }else{
            View header=toolbar!=null?toolbar:monthHeader;
            ViewGroup owner=(ViewGroup)getParent();
            for(android.view.ViewParent parent=header.getParent();parent instanceof View;parent=parent.getParent())if(parent instanceof WmWindow){owner=(WmWindow)parent;break;}
            Rect anchor;
            if(toolbar!=null){anchor=toolbar.commandBounds(toolbarCommand);anchor.left=anchor.right+WmMetrics.EDGE;anchor.top=toolbar.getHeight()-WmMetrics.BORDER;anchor.right=anchor.left;anchor.bottom=anchor.top;}
            else{anchor=new Rect(monthHeader.monthMenuX()-20,0,monthHeader.monthMenuX()-20,0);}
            // Map through the logical tree; screen coordinates would apply viewport scaling twice.
            owner.offsetDescendantRectToMyCoords(header,anchor);
            left=Math.max(0,Math.min(getWidth()-frame.getMeasuredWidth(),anchor.left-frame.getMeasuredWidth()));
            // SysMonthCal32's saved native branch anchors at screen Y=0.
            top=toolbar==null?0:Math.max(0,Math.min(getHeight()-frame.getMeasuredHeight(),anchor.top));
        }
        frame.layout(left,top,left+frame.getMeasuredWidth(),top+frame.getMeasuredHeight());
        for(int i=1;i<levels.size();i++){
            Level child=levels.get(i),parent=levels.get(i-1);View row=parent.body.row(child.parentRow);Rect bounds=new Rect(0,0,row.getWidth(),row.getHeight());offsetDescendantRectToMyCoords(row,bounds);
            int width=child.frame.getMeasuredWidth(),height=child.frame.getMeasuredHeight();
            int x=parent.frame.getRight()-2;if(x+width>getWidth())x=parent.frame.getLeft()-width+2;x=Math.max(0,Math.min(getWidth()-width,x));
            int y=Math.max((bar!=null?Math.min(WmMetrics.BAR,bottom-height):0),Math.min(bottom-height,bounds.top-2));
            child.frame.layout(x,y,x+width,y+height);
        }
        // Initial selection precedes row geometry. Reveal once, without snapping later scrolls.
        for(Level level:levels)if(level.initialReveal){level.initialReveal=false;level.body.setCommandSelected(level.selected);}
    }
    /** Stores font/selection and requests measurement; update existing child rows
     * through WmControls.restyleTree on the complete command menu. */
    @Override public void onWmRestyle(Typeface regular,Typeface bold,int selection,int tabColor){this.font=regular;this.selection=selection;requestLayout();}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();if(!dismissed){previousFocus=getRootView().findFocus();initializeSelection(levels.get(0),!isInTouchMode());if(bar!=null)bar.key(right).setSelected(true);requestFocus();}}
    @Override protected void onDetachedFromWindow(){boolean notify=end();restoreFocus();super.onDetachedFromWindow();if(notify&&onDismiss!=null)onDismiss.run();}
}
