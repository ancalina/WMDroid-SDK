package me.ancal.wmdroid.sdk;

import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Editable;
import android.text.Spannable;
import android.text.TextWatcher;
import android.text.style.ReplacementSpan;
import android.text.style.UnderlineSpan;
import android.widget.TextView;
import java.util.WeakHashMap;

/** Native tab extent preprocessing differs from DrawText prefix display. */
final class WmTabCaption implements TextWatcher {
    // Values contain no view references; detached tabs can be collected.
    private static final WeakHashMap<TextView,WmTabCaption> WATCHERS=new WeakHashMap<>();
    private boolean show,busy;
    static void apply(TextView view){apply(view,view.getResources().getConfiguration());}
    static void apply(TextView view,Configuration config){
        boolean show=config.keyboard==Configuration.KEYBOARD_QWERTY&&config.hardKeyboardHidden==Configuration.HARDKEYBOARDHIDDEN_NO;
        WmTabCaption watcher=WATCHERS.get(view);
        if(watcher!=null&&watcher.show==show)return;
        if(watcher==null){watcher=new WmTabCaption();watcher.show=show;WATCHERS.put(view,watcher);view.addTextChangedListener(watcher);if(!(view.getText() instanceof Editable))view.setText(view.getText());}
        watcher.show=show;if(view.getText() instanceof Editable)watcher.afterTextChanged((Editable)view.getText());
    }
    static void clear(TextView view){WmTabCaption watcher=WATCHERS.remove(view);if(watcher!=null){view.removeTextChangedListener(watcher);if(view.getText() instanceof Spannable)clearSpans((Spannable)view.getText());}}
    private static void clearSpans(Spannable text){for(Hidden span:text.getSpans(0,text.length(),Hidden.class))text.removeSpan(span);for(Mnemonic span:text.getSpans(0,text.length(),Mnemonic.class))text.removeSpan(span);}
    static String extent(CharSequence caption){
        String raw=caption.toString();int nul=raw.indexOf(0);if(nul>=0)raw=raw.substring(0,nul);
        if(raw.length()>=128||raw.indexOf('&')<0&&raw.indexOf('\t')<0)return raw;
        StringBuilder out=new StringBuilder(raw.length());
        // 32A67CC preserves all but the last '&' in a contiguous run.
        for(int i=0;i<raw.length();i++){
            char c=raw.charAt(i);if(c=='\t')break;
            if(c!='&'||i+1<raw.length()&&raw.charAt(i+1)=='&')out.append(c);
        }
        return out.toString();
    }
    @Override public void beforeTextChanged(CharSequence text,int start,int count,int after){}
    @Override public void onTextChanged(CharSequence text,int start,int before,int count){}
    @Override public void afterTextChanged(Editable text){
        if(busy)return;busy=true;try{
            clearSpans(text);String raw=text.toString();int end=raw.indexOf(0),underline=-1;if(end<0)end=raw.length();else hide(text,end,raw.length());
            for(int p=0;p<end;){
                char c=raw.charAt(p);
                if(c=='&'){boolean escaped=p+1<end&&raw.charAt(p+1)=='&';hide(text,p,p+1);if(escaped)p+=2;else{if(show)underline=p+1;p++;}}
                else if(!show&&c=='('&&p+1<end&&raw.charAt(p+1)=='&'){int close=raw.indexOf(')',p+2);if(close>=0&&close<end){hide(text,p,close+1);p=close+1;}else p++;}
                else p++;
            }
            // shortcut: Android underline rasterization; replace after native pixel calibration.
            if(underline>=0&&underline<end)text.setSpan(new Mnemonic(),underline,underline+1,Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }finally{busy=false;}
    }
    private static void hide(Spannable text,int start,int end){if(start<end)text.setSpan(new Hidden(),start,end,Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);}
    // Length-changing transformations corrupt API16 TextLine indices. Keep source offsets.
    private static final class Hidden extends ReplacementSpan {
        @Override public int getSize(Paint paint,CharSequence text,int start,int end,Paint.FontMetricsInt metrics){return 0;}
        @Override public void draw(Canvas canvas,CharSequence text,int start,int end,float x,int top,int y,int bottom,Paint paint){}
    }
    private static final class Mnemonic extends UnderlineSpan {}
}
