#!/usr/bin/env python3
"""Run production Start scheduling methods against controlled UI/worker queues."""
import argparse
from pathlib import Path
import subprocess
import tempfile


def method(source, signature):
    start = source.index(signature)
    end = source.index('\n    }', start) + len('\n    }')
    return source[start:end].replace('android.graphics.drawable.Drawable', 'Drawable').replace('android.view.ViewGroup', 'ViewGroup')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--jdk', type=Path, required=True)
    args = parser.parse_args()
    source = (Path(__file__).resolve().parents[1] / 'sdk/src/main/java/me/ancal/wmdroid/sdk/WmApplet.java').read_text()
    # The retained worker must also prepare the menu before its first tap.
    assert 'if(startMenu!=null)refreshStartMenu(preparedStartBackground);\n        refreshStartBackground();' in source
    java = r'''import java.util.*;
public class StartBackgroundCheck {
static boolean worker;static int reads,menuReads;
static class Drawable {}
static class ColorDrawable extends Drawable {int color;ColorDrawable(int c){color=c;}}
static class Color {static int WHITE=-1,BLACK=0xff000000;}
static class WmMetrics {static int BAR=52;}
interface Layout {void changed(Object v,int l,int t,int r,int b,int ol,int ot,int or,int ob);}
static class ViewGroup {void removeView(Object v){}}
static class FrameLayout extends ViewGroup {FrameLayout(Object owner){}void addView(Object v,LayoutParams p){}void setOnClickListener(java.util.function.Consumer<Object> c){}void addOnLayoutChangeListener(Layout l){}static class LayoutParams {int topMargin;LayoutParams(int w,int h){}}}
static class Button {void setSelected(boolean b){}}
static class Client {int getHeight(){return 900;}}
static class Window {Client client=new Client();}
static class WmShell {
static class State {boolean startTint;int startThemeColor=0xff112233,startTextColor=Color.WHITE;Object iconPolicy;}
static class Entry {Entry(String... fields){}Entry(String a,String b,String c,String d,String e,String f,boolean g){}}
static List<Entry> menu(Object c){menuReads++;return new ArrayList<>();}
static Drawable startBackground(Object c,State state){if(!worker)throw new AssertionError("Start background read on UI thread");reads++;return new Drawable();}}
static class WmStartMenu {Drawable background;int textColor;WmStartMenu(Object c,List<WmShell.Entry> e,Object f,int a,Drawable b,java.util.function.Consumer<WmShell.Entry> click){background=b;}void refresh(List<WmShell.Entry> e,Object f,int a,Drawable b){background=b;}void refreshBackground(Drawable b){background=b;}Object getParent(){return null;}void dismissFolders(){}void setTextColor(int c){textColor=c;}void setBackLabel(String s){}void setIconPolicy(Object p){}void setMaxHeight(int h){}int menuWidth(){return 200;}}
static class Jobs {List<Runnable> queue=new ArrayList<>();void execute(Runnable r){queue.add(r);}void post(Runnable r){queue.add(r);}void run(boolean background){worker=background;try{queue.remove(0).run();}finally{worker=false;}}}
Jobs fontWorker=new Jobs(),clockHandler=new Jobs();boolean startBackgroundPending,fontDestroyed,resumed=true;int startBackgroundVersion,accent;Object regular;
WmShell.State shellState=new WmShell.State();WmStartMenu startMenu,preparedStart;Drawable preparedStartBackground;FrameLayout menuOverlay,screen=new FrameLayout(this);Window shellWindow=new Window();Button start=new Button();
void dismissPopup(){}void dismissCommandMenu(){}void dismissStart(){startMenu=null;}String text(String s){return s;}void openEntry(WmShell.Entry e){}
MENU
REFRESH
SHOW
static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
public static void main(String[] args){
StartBackgroundCheck h=new StartBackgroundCheck();h.refreshStartBackground();h.refreshStartBackground();check(h.fontWorker.queue.size()==1,"only one pending read");h.showStart();check(reads==0&&h.startMenu.background instanceof ColorDrawable,"cold tap uses fallback without blocking");
h.fontWorker.run(true);check(reads==1,"worker reads background");int queries=menuReads;h.clockHandler.run(false);check(h.startMenu.background==h.preparedStartBackground&&!(h.preparedStartBackground instanceof ColorDrawable),"attached menu gets texture");check(menuReads==queries,"background completion must not query menu metadata");check(h.startMenu.textColor==h.shellState.startTextColor,"texture restores host caption color");
h.refreshStartMenu(new ColorDrawable(Color.WHITE));check(menuReads==queries+1&&h.startMenu.textColor==Color.BLACK,"state refresh still queries entries and applies fallback color");
Drawable ready=h.preparedStartBackground;h.dismissStart();h.showStart();check(reads==1&&h.startMenu.background==ready,"warm tap reuses texture");
h.dismissStart();h.refreshStartBackground();h.fontWorker.run(true);h.startBackgroundVersion++;h.clockHandler.run(false);check(h.preparedStartBackground==ready&&h.fontWorker.queue.size()==1,"stale background discarded and latest queued with menu closed");h.fontWorker.run(true);h.clockHandler.run(false);check(h.preparedStartBackground!=ready&&h.startMenu==null,"preload publishes while closed");
ready=h.preparedStartBackground;h.refreshStartBackground();h.fontWorker.run(true);h.fontDestroyed=true;h.clockHandler.run(false);check(h.preparedStartBackground==ready&&!h.startBackgroundPending,"destroyed applet ignores result");
h=new StartBackgroundCheck();h.shellState.startTint=true;h.showStart();check(((ColorDrawable)h.startMenu.background).color==h.shellState.startThemeColor,"cold tint fallback");
System.out.println("PASS cold/warm Start, one pending read, closed-menu preload, stale version, destruction, caption colors and background completion without menu query");
}}
'''.replace('REFRESH\n', method(source, '    private void refreshStartBackground(){') + '\n').replace('SHOW\n', method(source, '    private void showStart(){') + '\n').replace('MENU\n', method(source, '    private void refreshStartMenu(android.graphics.drawable.Drawable background){') + '\n')
    with tempfile.TemporaryDirectory() as directory:
        root = Path(directory)
        file = root / 'StartBackgroundCheck.java'
        file.write_text(java)
        subprocess.run([str(args.jdk / 'bin/javac'), '-d', str(root), str(file)], check=True)
        subprocess.run([str(args.jdk / 'bin/java'), '-cp', str(root), 'StartBackgroundCheck'], check=True)


if __name__ == '__main__':
    main()
