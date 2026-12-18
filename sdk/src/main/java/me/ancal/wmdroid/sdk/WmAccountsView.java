package me.ancal.wmdroid.sdk;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/** WM6.1 Messaging account picker: icon, account name with unread count, and an
 * optional second line (outres 31795/31796 setup row). Owner supplies rows. */
public final class WmAccountsView extends View implements WmControls.RestyleListener {
    public static final class Account {
        public final String name,detail;public final Bitmap icon;public final int unread;
        public Account(String name,String detail,Bitmap icon,int unread){if(name==null)throw new IllegalArgumentException("Account name required");this.name=name;this.detail=detail==null?"":detail;this.icon=icon;this.unread=unread;}
    }
    public interface Listener {void open(int index);}
    private final Listener listener;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private Account[] accounts=new Account[0];
    private Typeface regular;
    private int selection,selected,down=-1,line;
    private float downX,downY;

    public WmAccountsView(Context context,Typeface regular,int selection,Listener listener){
        super(context);if(regular==null||listener==null)throw new IllegalArgumentException("Accounts font and listener required");this.listener=listener;setSoundEffectsEnabled(false);setFocusable(true);
        onWmRestyle(regular,regular,selection,WmPalette.face(selection));
    }
    public void setAccounts(Account[] values){if(values==null)throw new IllegalArgumentException("Accounts required");accounts=values.clone();selected=Math.max(0,Math.min(selected,accounts.length-1));invalidate();}
    public int selected(){return accounts.length==0?-1:selected;}
    private int height(Account account){return (account.detail.isEmpty()?1:2)*line+2*WmMetrics.INSET;}
    @Override public void onWmRestyle(Typeface regular,Typeface bold,int selection,int tabColor){
        this.regular=regular;this.selection=selection;paint.setTypeface(regular);paint.setTextSize(WmMetrics.FONT);Paint.FontMetrics fm=paint.getFontMetrics();line=(int)Math.ceil(fm.descent-fm.ascent);
        setBackgroundDrawable(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.WHITE,WmPalette.face(selection)}));invalidate();
    }
    @Override protected void onDraw(Canvas canvas){
        Paint.FontMetrics fm=paint.getFontMetrics();int top=0;
        for(int i=0;i<accounts.length;i++){
            Account account=accounts[i];int h=height(account);boolean active=i==selected;
            if(active){paint.setColor(selection);canvas.drawRect(0,top,getWidth(),top+h,paint);}
            if(account.icon!=null)canvas.drawBitmap(account.icon,8,top+(account.detail.isEmpty()?(h-32)/2:WmMetrics.INSET),paint);
            paint.setColor(active?Color.WHITE:Color.BLACK);float y=top+WmMetrics.INSET-fm.ascent;
            WmFonts.draw(canvas,account.unread>0?account.name+" ("+account.unread+")":account.name,52,y,paint);
            if(!account.detail.isEmpty())WmFonts.draw(canvas,account.detail,52,y+line,paint);
            top+=h;
        }
    }
    private int hit(float y){int top=0;for(int i=0;i<accounts.length;i++){int h=height(accounts[i]);if(y>=top&&y<top+h)return i;top+=h;}return -1;}
    @Override public boolean onTouchEvent(MotionEvent event){
        int action=event.getActionMasked(),slop=ViewConfiguration.get(getContext()).getScaledTouchSlop();
        if(action==MotionEvent.ACTION_DOWN){downX=event.getX();downY=event.getY();down=hit(downY);if(down>=0){selected=down;invalidate();}return down>=0;}
        if(down<0)return false;
        if(action==MotionEvent.ACTION_MOVE){if(Math.abs(event.getX()-downX)>slop||Math.abs(event.getY()-downY)>slop){down=-1;invalidate();}return true;}
        if(action==MotionEvent.ACTION_UP){int target=down;down=-1;invalidate();if(hit(event.getY())==target){performClick();listener.open(target);}return true;}
        down=-1;invalidate();return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
