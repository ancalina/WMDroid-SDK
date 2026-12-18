package me.ancal.wmdroid.sdk;

import android.content.Context;
import android.app.Activity;
import android.graphics.Canvas;
import android.view.WindowManager;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;

/** Shared Android surface for the ROM-based logical VGA coordinate contract.
 * The default logical width is480; smaller UI scales expand the logical width.
 * Uniform scaling fills the available physical width and height.
 * This is an Android adaptation, not a claim about native WinCE rendering.
 */
public class WmViewport extends ViewGroup {
    private int touchSoundLevel;
    private WmTouchFeedback touchFeedback;
    private String touchRevision;
    /** ROM Screen low word: 0 off, 1 soft, 2 loud. Applies immediately. */
    public final void setTouchSoundLevel(int level){
        if(level<0||level>2)throw new IllegalArgumentException("Touch sound level outside0..2");
        touchSoundLevel=level;
        if(level==0){releaseTouchFeedback();}else{
            String revision=WmResources.revision(getContext());if(!revision.equals(touchRevision))releaseTouchFeedback();
            if(getWindowToken()!=null&&touchFeedback==null){touchFeedback=new WmTouchFeedback(getContext());touchRevision=WmResources.revision(getContext());}
        }
    }
    public final int getTouchSoundLevel(){return touchSoundLevel;}
    private void releaseTouchFeedback(){if(touchFeedback!=null){touchFeedback.release();touchFeedback=null;}}
    @Override public boolean dispatchTouchEvent(MotionEvent event){
        if(trackShade(event))return true;
        int action=event.getActionMasked();boolean handled=super.dispatchTouchEvent(event);
        // Keep the rest of a top-bar gesture even when no child claimed its DOWN.
        if(action==MotionEvent.ACTION_DOWN&&shadeArmed&&!handled)return true;
        if(handled&&action==MotionEvent.ACTION_DOWN&&touchSoundLevel!=0&&touchFeedback!=null)touchFeedback.play(touchSoundLevel);
        return handled;
    }
    private int percent=100;
    private String screenMode="full";
    private android.view.Window appliedWindow;
    private boolean imeInsetsObserved;
    private ViewTreeObserver imeObserver;
    private final android.graphics.Rect visibleFrame=new android.graphics.Rect();
    private final int[] screenLocation=new int[2];
    private final ViewTreeObserver.OnGlobalLayoutListener legacyIme=()->{
        getWindowVisibleDisplayFrame(visibleFrame);if(visibleFrame.bottom<=0)return;
        getLocationOnScreen(screenLocation);
        int obscured=Math.max(0,screenLocation[1]+getHeight()-visibleFrame.bottom);
        // ponytail: pre30 has no public IME inset; ignore small system bars.
        // Floating keyboards need API30 visibility/insets for exact detection.
        imeBottom=obscured>100*getResources().getDisplayMetrics().density?obscured:0;applyBottom();
    };
    private int imeBottom,navigationBottom;
    private void applyBottom(){setInsets(getPaddingTop(),Math.max(imeBottom,navigationBottom));}
    public static int scalePercent(int value){return Math.max(50,Math.min(100,value));}
    public static String screenMode(String value){return "black".equals(value)||"status".equals(value)?value:"full";}
    public final int getLogicalWidth(){return Math.round(WmMetrics.WIDTH*100f/percent);}
    public final void setScalePercent(int value){int next=scalePercent(value);if(percent==next)return;onViewportBoundsChanged();percent=next;requestLayout();}
    public final void setTopInset(int pixels){setInsets(pixels,getPaddingBottom());}
    private void setInsets(int top,int bottom){top=Math.max(0,top);bottom=Math.max(0,bottom);if(getPaddingTop()==top&&getPaddingBottom()==bottom)return;onViewportBoundsChanged();setPadding(0,top,0,bottom);requestLayout();}
    /** Apply the same display policy to hosted and independent SDK windows. */
    public final void applyDisplay(Activity owner,int scale,String mode){
        // Rasterize logical pixels before the viewport scales the result.
        View logical=content();if(logical!=null)WmFonts.applySmoothingLayer(logical);
        setScalePercent(scale);String next=screenMode(mode);
        android.view.Window window=owner.getWindow();applyImePolicy(window);if(appliedWindow==window&&next.equals(screenMode))return;
        appliedWindow=window;screenMode=next;
        // Pre-Material themes leave bar backgrounds to the system, which ignores these colours.
        if(Build.VERSION.SDK_INT>=21){window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);window.setStatusBarColor(0xff000000);window.setNavigationBarColor(0);}
        if(Build.VERSION.SDK_INT>=29)window.setNavigationBarContrastEnforced(false);
        // The camera cutout band stays black; content starts below it in every mode.
        if(Build.VERSION.SDK_INT>=28){WindowManager.LayoutParams attributes=window.getAttributes();attributes.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;window.setAttributes(attributes);}
        if(Build.VERSION.SDK_INT>=30)window.setDecorFitsSystemWindows(false);
        applyBars(window);
        setTopInset(topInset(null));
        if(Build.VERSION.SDK_INT>=20)requestApplyInsets();
    }
    /** Hide only the status bar; the navigation bar and its gestures stay as Android has them.
     * No immersive mode: a system edge swipe shows the bar over the black band, and focus hides it again. */
    private void applyBars(android.view.Window window){
        boolean hidden=!"status".equals(screenMode);
        if(hidden)window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);else window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        int flags=hidden&&Build.VERSION.SDK_INT>=16?View.SYSTEM_UI_FLAG_FULLSCREEN:0;
        // API21+ reports bar insets, so the window may extend under both bars and pad itself.
        if(Build.VERSION.SDK_INT>=21)flags|=View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        window.getDecorView().setSystemUiVisibility(flags);
        if(Build.VERSION.SDK_INT>=30)Api30.bars(window,hidden);
    }
    private static final class Api30 {
        static void bars(android.view.Window window,boolean hidden){
            android.view.WindowInsetsController bars=window.getInsetsController();if(bars==null)return;
            // BEHAVIOR_DEFAULT (1; SHOW_BARS_BY_SWIPE on API30): a swipe reveals the bar normally, never transiently.
            bars.setSystemBarsBehavior(1);
            // Light buttons over the dark bar extension.
            bars.setSystemBarsAppearance(0,android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS|android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            bars.show(WindowInsets.Type.navigationBars());
            if(hidden)bars.hide(WindowInsets.Type.statusBars());else bars.show(WindowInsets.Type.statusBars());
        }
        static void showStatus(android.view.Window window){android.view.WindowInsetsController bars=window.getInsetsController();if(bars!=null)bars.show(WindowInsets.Type.statusBars());}
    }
    /** Black band above the logical window: the cutout always, the status bar height when shown or when "black" asks for it. */
    private int topInset(WindowInsets insets){
        int cutout=0;
        if(Build.VERSION.SDK_INT>=28){WindowInsets current=insets!=null?insets:getRootWindowInsets();if(current!=null&&current.getDisplayCutout()!=null)cutout=current.getDisplayCutout().getSafeInsetTop();}
        if("full".equals(screenMode))return cutout;
        // Before API16 an unhidden status bar already sits outside the window.
        if("status".equals(screenMode)&&Build.VERSION.SDK_INT<16)return 0;
        return Math.max(statusHeight(),cutout);
    }
    @Override public void onWindowFocusChanged(boolean focused){
        super.onWindowFocusChanged(focused);
        // Back from the shade or another window: hide a status bar the user revealed.
        if(focused&&appliedWindow!=null&&!"status".equals(screenMode))applyBars(appliedWindow);
    }
    // Swiping down on the top bar opens the notification shade in one gesture, as an unhidden bar would.
    private float shadeX,shadeY;
    private boolean shadeArmed,shadeOpened;
    private boolean trackShade(MotionEvent event){
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){
            shadeOpened=false;
            shadeArmed=appliedWindow!=null&&!"status".equals(screenMode)&&event.getY()<getPaddingTop()+WmMetrics.BAR*getScale();
            shadeX=event.getX();shadeY=event.getY();return false;
        }
        if(shadeOpened){if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)shadeOpened=false;return true;}
        if(!shadeArmed)return false;
        if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){shadeArmed=false;return false;}
        float down=event.getY()-shadeY,across=Math.abs(event.getX()-shadeX);
        if(action!=MotionEvent.ACTION_MOVE||down<3*ViewConfiguration.get(getContext()).getScaledTouchSlop()||down<2*across)return false;
        shadeArmed=false;openShade();shadeOpened=true;
        MotionEvent cancel=MotionEvent.obtain(event);cancel.setAction(MotionEvent.ACTION_CANCEL);
        try{super.dispatchTouchEvent(cancel);}finally{cancel.recycle();}
        return true;
    }
    private void openShade(){
        try{
            // StatusBarManager.expandNotificationsPanel: the public-SDK-unlisted call launchers use; needs EXPAND_STATUS_BAR.
            Object bar=getContext().getSystemService("statusbar");
            bar.getClass().getMethod("expandNotificationsPanel").invoke(bar);
        }catch(Exception|LinkageError unavailable){
            if(Build.VERSION.SDK_INT>=30&&appliedWindow!=null)Api30.showStatus(appliedWindow);
        }
    }
    private int statusHeight(){int id=getResources().getIdentifier("status_bar_height","dimen","android");return id==0?0:getResources().getDimensionPixelSize(id);}
    public WmViewport(Context context){
        super(context);setBackgroundColor(0xff000000);setClipChildren(false);setClipToPadding(false);
    }
    /** Exactly one logical window may occupy the viewport. */
    public final void setContent(View content){
        if(content==null)throw new IllegalArgumentException("Viewport content required");
        if(content()==content)return;
        removeAllViews();addView(content,new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT));
        WmFonts.applySmoothingLayer(content);applyPixels();
    }
    private View pixelView;
    private float pixelScale,pixelTop=-1;
    /** WmRetro.pixels(): the logical window renders into a VGA-sized layer. HWUI enlarges layers bilinearly
     * whatever the paint says, so API33+ samples that layer at logical pixel centres (blocky pixels).
     * Older releases keep the VGA raster, softly enlarged. */
    final void applyPixels(){
        View logical=content();boolean on=WmRetro.pixels()&&logical!=null;pixelTop=-1;
        if(pixelView!=null&&pixelView!=logical||!on&&pixelView!=null){
            View old=pixelView;pixelView=null;old.setLayerType(View.LAYER_TYPE_NONE,null);WmFonts.applySmoothingLayer(old);WmRetro.grid(getRootView(),0,0,0);
        }
        if(on&&pixelView==null){pixelView=logical;logical.setLayerType(View.LAYER_TYPE_HARDWARE,null);}
        updatePixelGrid();
    }
    private void updatePixelGrid(){
        if(Build.VERSION.SDK_INT<33||pixelView==null)return;
        float scale=getScale(),top=getPaddingTop();if(scale<=0||(scale==pixelScale&&top==pixelTop))return;
        pixelScale=scale;pixelTop=top;int[] at=new int[2];getLocationInWindow(at);
        // An effect on this parent would flatten the child's layer; the window root samples it instead.
        WmRetro.grid(getRootView(),scale,at[0],at[1]+top);
    }
    public final View content(){return getChildCount()==0?null:getChildAt(0);}
    @Override public void addView(View child,int index,ViewGroup.LayoutParams params){
        if(getChildCount()!=0)throw new IllegalStateException("Viewport accepts one logical window");
        super.addView(child,index,params);
    }
    /** Uniform physical pixels per logical VGA pixel; zero before a physical width exists. */
    public final float getScale(){return getWidth()/(float)getLogicalWidth();}
    public final int getUsableHeight(){return Math.max(0,getHeight()-getPaddingTop()-getPaddingBottom());}
    public final int getLogicalHeight(){View child=content();return child==null?0:child.getMeasuredHeight();}
    /** Physical bottom inset, applied exactly once before logical-height calculation. */
    public final void setBottomInset(int pixels){
        setInsets(getPaddingTop(),pixels);
    }
    /** Opt in for IME-aware layout: API30+ ADJUST_NOTHING and explicit insets;
     * earlier versions require ADJUST_RESIZE for the visible window frame.
     * applyDisplay configures the owning window policy.
     */
    public final void observeImeInsets(){
        imeInsetsObserved=true;attachLegacyIme();
        if(appliedWindow!=null)applyImePolicy(appliedWindow);
        if(Build.VERSION.SDK_INT>=21)setOnApplyWindowInsetsListener((view,insets)->{
            if(Build.VERSION.SDK_INT>=30){
                navigationBottom=insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                imeBottom=insets.getInsets(WindowInsets.Type.ime()).bottom;
            // Before API30 a FLAG_FULLSCREEN window gets no IME resize; the legacy frame observer measures it.
            }else navigationBottom=insets.getStableInsetBottom();
            setInsets(topInset(insets),Math.max(imeBottom,navigationBottom));return insets;
        });
    }
    private void applyImePolicy(android.view.Window window){
        if(!imeInsetsObserved)return;
        int current=window.getAttributes().softInputMode;
        int adjust=Build.VERSION.SDK_INT>=30?WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING:WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
        if((current&WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST)!=adjust)
            window.setSoftInputMode((current&~WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST)|adjust);
    }
    private void attachLegacyIme(){
        if(!imeInsetsObserved||Build.VERSION.SDK_INT>=30||getWindowToken()==null||imeObserver!=null)return;
        imeObserver=getViewTreeObserver();imeObserver.addOnGlobalLayoutListener(legacyIme);
    }
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();attachLegacyIme();setTouchSoundLevel(touchSoundLevel);}
    @Override protected void onDetachedFromWindow(){
        releaseTouchFeedback();
        if(imeObserver!=null&&imeObserver.isAlive())imeObserver.removeGlobalOnLayoutListener(legacyIme);
        imeObserver=null;imeBottom=0;applyBottom();super.onDetachedFromWindow();
    }
    /** Cancel host-owned coordinate-dependent feedback before a bounds change. */
    protected void onViewportBoundsChanged(){}
    @Override protected void onSizeChanged(int width,int height,int oldWidth,int oldHeight){
        super.onSizeChanged(width,height,oldWidth,oldHeight);onViewportBoundsChanged();
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        int width=MeasureSpec.getSize(widthSpec),height=MeasureSpec.getSize(heightSpec);setMeasuredDimension(width,height);
        View child=content();if(child==null)return;
        int logicalWidth=getLogicalWidth();float scale=width/(float)logicalWidth;
        int usable=Math.max(0,height-getPaddingTop()-getPaddingBottom());int logical=scale>0?Math.max(1,Math.round(usable/scale)):1;
        child.measure(MeasureSpec.makeMeasureSpec(logicalWidth,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(logical,MeasureSpec.EXACTLY));
    }
    @Override protected void dispatchDraw(Canvas canvas){
        int saved=canvas.save();canvas.clipRect(0,getPaddingTop(),getWidth(),Math.max(getPaddingTop(),getHeight()-getPaddingBottom()));super.dispatchDraw(canvas);canvas.restoreToCount(saved);
        if(navigationRow!=null&&getPaddingBottom()>0){navigationArea.set(0,getHeight()-getPaddingBottom(),getWidth(),getHeight());canvas.drawBitmap(navigationRow,null,navigationArea,null);}
    }
    private android.graphics.Bitmap navigationRow;
    private final android.graphics.Rect navigationArea=new android.graphics.Rect();
    /** One logical row stretched over the bottom system area, behind a transparent navigation bar; null keeps it black.
     * shortcut: the last bottom bar to lay out keeps the area after it detaches, fine while all bars share the theme. */
    public final void setNavigationRow(android.graphics.Bitmap row){navigationRow=row;invalidate();}
    @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom){
        View child=content();if(child==null)return;
        child.layout(0,getPaddingTop(),getLogicalWidth(),getPaddingTop()+child.getMeasuredHeight());float scale=getScale();
        child.setPivotX(0);child.setPivotY(0);child.setScaleX(scale);child.setScaleY(scale);child.setTranslationX(0);child.setTranslationY(0);
        // Hosts may add content directly and apply retro switches before attaching the viewport.
        if(WmRetro.pixels()!=(pixelView==child))applyPixels();else updatePixelGrid();
    }
}
