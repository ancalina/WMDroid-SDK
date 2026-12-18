package me.ancal.wmdroid.sdk;

import android.app.Activity;
import android.graphics.PixelFormat;

/** Old-device presentation switches. The shell pushes them; views read them on the UI thread.
 * They imitate the limits of a 2008 Pocket PC (16-bit panel, list scrolling by whole rows), never its speed. */
public final class WmRetro {
    private WmRetro(){}
    static boolean lineScroll=true;
    private static boolean color16=true;
    private static boolean pixels=false;
    private static boolean lcd=false;

    /** Apply the shell's switches to this window and to every later scroll gesture. */
    public static void apply(Activity activity,boolean retro,boolean lineScroll,boolean color16){apply(activity,retro,lineScroll,color16,pixels,lcd);}
    public static void apply(Activity activity,boolean retro,boolean lineScroll,boolean color16,boolean pixels){apply(activity,retro,lineScroll,color16,pixels,lcd);}
    /** pixels: rasterise at logical VGA size, then enlarge without smoothing (blocky pixels, aliased text when font smoothing is off).
     * lcd: 2008 TFT panel tone (slightly lower contrast and saturation, cool whites). Both sharp effects need API 33. */
    public static void apply(Activity activity,boolean retro,boolean lineScroll,boolean color16,boolean pixels,boolean lcd){
        WmRetro.lineScroll=retro&&lineScroll;
        WmRetro.color16=retro&&color16;
        WmRetro.pixels=retro&&pixels;
        WmRetro.lcd=retro&&lcd;
        if(activity!=null)window(activity);
    }
    /** WM devices drove 65,536-colour (RGB565) panels; gradients band as they did.
     * Old Android honours an RGB565 window; HWUI on API 26+ renders 8888 regardless,
     * so API 33+ quantises the whole window with a shader instead. */
    public static void window(Activity activity){
        activity.getWindow().setFormat(color16?PixelFormat.RGB_565:PixelFormat.OPAQUE);
        if(android.os.Build.VERSION.SDK_INT>=33)Api33.effect(activity.getWindow().getDecorView(),0,0,0);
        WmViewport viewport=find(activity.getWindow().getDecorView());if(viewport!=null)viewport.applyPixels();
    }
    private static WmViewport find(android.view.View view){
        if(view instanceof WmViewport)return (WmViewport)view;
        if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=0;i<group.getChildCount();i++){WmViewport found=find(group.getChildAt(i));if(found!=null)return found;}}
        return null;
    }
    /** Window-root sampling grid for WmViewport's VGA layer: logical pixel (scale) origin at (left,top). */
    static void grid(android.view.View root,float scale,float left,float top){if(android.os.Build.VERSION.SDK_INT>=33)Api33.effect(root,scale,left,top);}
    private static final class Api33 {
        // Order: sample the VGA layer at pixel centres, quantise to RGB565, then the panel's tone.
        // At 2.25x every fourth block edge lands on a physical pixel centre; the bias keeps float error from dithering that row.
        private static final String RGB565="uniform shader content;uniform float quantise;uniform float lcd;uniform float scale;uniform float2 origin;"
            +"half4 main(float2 p){float2 s=p;bool grid=scale>0.0&&p.y>=origin.y;if(grid)s=origin+(floor((p-origin)/scale+0.001)+0.5)*scale;half4 c=content.eval(s);"
            +"if(quantise!=0.0)c=half4(floor(c.r*31.0+0.5)/31.0,floor(c.g*63.0+0.5)/63.0,floor(c.b*31.0+0.5)/31.0,c.a);"
            +"if(lcd==0.0)return c;"
            // A ~286 ppi panel shows no pixel grid at arm's length; only its tone differs from OLED.
            +"half l=dot(c.rgb,half3(0.299,0.587,0.114));half3 t=(0.02+0.96*mix(half3(l),c.rgb,0.92))*half3(0.975,0.99,1.0);"
            +"return half4(t,c.a);}";
        static void effect(android.view.View root,float scale,float left,float top){
            if(!color16&&!lcd&&scale<=0){root.setRenderEffect(null);return;}
            android.graphics.RuntimeShader shader=new android.graphics.RuntimeShader(RGB565);
            shader.setFloatUniform("quantise",color16?1:0);shader.setFloatUniform("lcd",lcd?1:0);shader.setFloatUniform("scale",scale);shader.setFloatUniform("origin",left,top);
            root.setRenderEffect(android.graphics.RenderEffect.createRuntimeShaderEffect(shader,"content"));
        }
    }
    public static boolean lineScroll(){return lineScroll;}
    public static boolean color16(){return color16;}
    public static boolean pixels(){return pixels;}
    public static boolean lcd(){return lcd;}
}
