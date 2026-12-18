package me.ancal.wmdroid.sdk;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Read-only grouped attendee roster. Owner supplies data and owns meeting actions. */
public final class WmAttendeesView extends FrameLayout implements WmControls.RestyleListener,WmControls.LanguageListener {
    public enum Group { ORGANIZER, REQUIRED, OPTIONAL }
    public enum Mark { NONE, CHECK, CROSS, QUESTION }
    public static final class Entry {
        public final String key,name,address;public final Group group;public final Mark mark;
        public Entry(String key,String name,String address,Group group,Mark mark){
            if(key==null||key.isEmpty()||name==null||address==null||group==null||mark==null||key.indexOf(0)>=0||name.indexOf(0)>=0||address.indexOf(0)>=0)throw new IllegalArgumentException("Attendee fields without NUL required");
            this.key=key;this.name=name;this.address=address;this.group=group;this.mark=mark;
        }
    }
    private static final String[] HEADINGS={"이끌이","필수 참석자","선택 참석자"};
    private final ListView list;private final WmScrollBar bar;private final TextView empty;
    private final Adapter adapter=new Adapter();private final ArrayList<Object> rows=new ArrayList<>();
    private final Paint text=new Paint(),detail=new Paint(),icon=new Paint();private final Path path=new Path();
    private Entry[] entries=new Entry[0];private int[] prefix={0};private int selection,rowHeight,headerHeight,generation;private String selected,language;
    private Typeface font,bold,primaryFont;private boolean marks;private float rowTextSize;private int primaryHeight;
    private final Bitmap[] artwork=new Bitmap[4];private String artworkRevision;
    public WmAttendeesView(Context context,Typeface font,String language,int selection){this(context,font,font,language,selection);}
    public WmAttendeesView(Context context,Typeface font,Typeface bold,String language,int selection){
        super(context);if(font==null||bold==null)throw new IllegalArgumentException("Fonts required");this.font=font;this.bold=bold;this.language=WmStrings.language(context,language);this.selection=selection;setBackgroundColor(Color.WHITE);
        list=new ListView(context);list.setPadding(0,0,0,0);list.setDivider(null);list.setDividerHeight(0);list.setSelector(new ColorDrawable(Color.TRANSPARENT));list.setCacheColorHint(Color.TRANSPARENT);list.setVerticalScrollBarEnabled(false);list.setHorizontalScrollBarEnabled(false);list.setVerticalFadingEdgeEnabled(false);list.setOverScrollMode(OVER_SCROLL_NEVER);list.setSoundEffectsEnabled(false);list.setAdapter(adapter);addView(list,new LayoutParams(-1,-1));
        list.setOnItemClickListener((p,v,index,id)->{if(rows.get(index) instanceof Entry){selected=((Entry)rows.get(index)).key;adapter.notifyDataSetChanged();}});
        list.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> parent){}public void onItemSelected(AdapterView<?> parent,View view,int position,long id){if(position<rows.size()&&rows.get(position) instanceof Entry){String key=((Entry)rows.get(position)).key;if(!key.equals(selected)){selected=key;adapter.notifyDataSetChanged();}}}});
        bar=new WmScrollBar(context,new WmScrollBar.Host(){
            public int extent(){return list.getHeight();}public int range(){return prefix[prefix.length-1];}
            public int offset(){View first=list.getChildAt(0);return prefix[Math.min(rows.size(),list.getFirstVisiblePosition())]-(first==null?0:first.getTop());}
            public int lineStep(){return rowHeight;}
            public void scrollTo(int offset){int y=Math.max(0,Math.min(offset,Math.max(0,range()-extent()))),i=Arrays.binarySearch(prefix,y);if(i<0)i=-i-2;i=Math.max(0,Math.min(rows.size()-1,i));list.setSelectionFromTop(i,prefix[i]-y);}
            public void scrollBy(int delta){scrollTo(offset()+delta);}
            public void stopFling(){long now=android.os.SystemClock.uptimeMillis();MotionEvent down=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,0,0,0),cancel=MotionEvent.obtain(now,now,MotionEvent.ACTION_CANCEL,0,0,0);try{list.onTouchEvent(down);list.onTouchEvent(cancel);list.onInterceptTouchEvent(cancel);}finally{down.recycle();cancel.recycle();}}
        },WmPalette.face(selection));addView(bar,new LayoutParams(26,-1,Gravity.RIGHT));bar.setVisibility(GONE);
        empty=WmControls.text(context,font,"");empty.setGravity(Gravity.CENTER);WmControls.bindText(empty,this.language,"없음");addView(empty,new LayoutParams(-1,-1));
        list.setOnScrollListener(new AbsListView.OnScrollListener(){public void onScrollStateChanged(AbsListView v,int state){}public void onScroll(AbsListView v,int first,int visible,int total){if(bar!=null)bar.refresh();}});
        metrics();refreshArtwork();rebuild();
    }
    public Entry[] entries(){return entries.clone();}
    /** Atomic validation; retains selection by key and the current list offset. */
    public void setEntries(Entry[] entries){
        if(entries==null)throw new IllegalArgumentException("Attendees required");Entry[] copy=entries.clone();HashSet<String> keys=new HashSet<>();boolean retain=false;
        for(Entry entry:copy){if(entry==null||!keys.add(entry.key))throw new IllegalArgumentException("Null or duplicate attendee key");if(entry.key.equals(selected))retain=true;}
        this.entries=copy;if(!retain)selected=null;rebuild();
    }
    private void metrics(){generation++;String lang=WmStrings.locale(language).getLanguage();primaryFont=lang.equals("ko")||lang.equals("ja")||lang.equals("zh")?font:bold;
        text.setTypeface(primaryFont);rowTextSize=WmFonts.pimStyleSize(primaryFont);text.setTextSize(rowTextSize);text.setAntiAlias(true);primaryHeight=WmFonts.cellHeight(text);
        detail.setTypeface(font);detail.setTextSize(WmFonts.pimStyleSize(font));detail.setAntiAlias(true);rowHeight=primaryHeight+WmFonts.cellHeight(detail)+10;
        text.setTextSize(WmMetrics.FONT);
        headerHeight=WmFonts.cellHeight(text)+WmFonts.internalLeading(text);}
    private void rebuild(){int first=list.getFirstVisiblePosition();View old=list.getChildAt(0);int top=old==null?0:old.getTop();rows.clear();marks=false;for(Entry e:entries)if(e.group!=Group.ORGANIZER)marks|=e.mark!=Mark.NONE;
        for(Group group:Group.values()){boolean heading=false;for(Entry e:entries)if(e.group==group){if(!heading){rows.add(group);heading=true;}rows.add(e);}}
        if(selected==null)for(Object row:rows)if(row instanceof Entry){selected=((Entry)row).key;break;}
        prefix=new int[rows.size()+1];for(int i=0;i<rows.size();i++)prefix[i+1]=(int)Math.min(Integer.MAX_VALUE,(long)prefix[i]+(rows.get(i) instanceof Entry?rowHeight:headerHeight));
        empty.setVisibility(entries.length==0?VISIBLE:GONE);list.setVisibility(entries.length==0?GONE:VISIBLE);adapter.notifyDataSetChanged();list.setSelectionFromTop(Math.min(first,Math.max(0,rows.size()-1)),top);requestLayout();}
    @Override protected void onMeasure(int width,int height){int available=MeasureSpec.getSize(height);boolean needed=entries.length>0&&MeasureSpec.getMode(height)!=MeasureSpec.UNSPECIFIED&&prefix[prefix.length-1]>available;((LayoutParams)list.getLayoutParams()).rightMargin=needed?26:0;bar.setVisibility(needed?VISIBLE:GONE);super.onMeasure(width,height);}
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){super.onLayout(changed,l,t,r,b);bar.refresh();}
    @Override protected void onDetachedFromWindow(){bar.stop();super.onDetachedFromWindow();}
    @Override public void onWmRestyle(Typeface regular,Typeface bold,int selection,int tabColor){if(regular==null||bold==null)throw new IllegalArgumentException("Fonts required");font=regular;this.bold=bold;this.selection=selection;metrics();refreshArtwork();bar.onWmRestyle(regular,bold,selection,tabColor);rebuild();}
    @Override public void onWmLanguageChanged(String language){this.language=WmStrings.language(getContext(),language);metrics();WmControls.bindText(empty,this.language,"없음");rebuild();}
    private final class Adapter extends BaseAdapter {
        public int getCount(){return rows.size();}public Object getItem(int p){return rows.get(p);}public long getItemId(int p){return p;}public boolean areAllItemsEnabled(){return false;}public boolean isEnabled(int p){return rows.get(p) instanceof Entry;}
        public View getView(int p,View old,android.view.ViewGroup parent){Row row=old instanceof Row?(Row)old:new Row();row.value=rows.get(p);row.setLayoutParams(new AbsListView.LayoutParams(-1,row.value instanceof Entry?rowHeight:headerHeight));row.setContentDescription(row.value instanceof Entry?((Entry)row.value).name+"\n"+((Entry)row.value).address:WmStrings.text(getContext(),language,HEADINGS[((Group)row.value).ordinal()]));row.invalidate();return row;}
    }
    private final class Row extends View {
        Object value,cached;int cachedWidth=-1,cachedGeneration=-1;boolean cachedChosen,cachedMarks;WmFonts.PreparedLine primary,secondary;
        Row(){super(WmAttendeesView.this.getContext());setSoundEffectsEnabled(false);}
        @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);WmFonts.applySmoothingLayer(this);text.setTextSize(value instanceof Group?WmMetrics.FONT:rowTextSize);boolean chosen=value instanceof Entry&&((Entry)value).key.equals(selected);canvas.drawColor(chosen?WmPalette.highlight(selection):Color.WHITE);text.setColor(chosen?Color.WHITE:Color.BLACK);detail.setColor(text.getColor());int left=value instanceof Entry&&marks?47:10;
            if(cached!=value||cachedWidth!=getWidth()||cachedGeneration!=generation||cachedChosen!=chosen||cachedMarks!=marks){float width=Math.max(0,getWidth()-10-left);String name=value instanceof Group?WmStrings.text(getContext(),language,HEADINGS[((Group)value).ordinal()]):((Entry)value).name;primary=WmFonts.prepare(text,WmFonts.ellipsize(name,text,width));secondary=value instanceof Entry&&!((Entry)value).name.equals(((Entry)value).address)?WmFonts.prepare(detail,WmFonts.ellipsize(((Entry)value).address,detail,width)):null;cached=value;cachedWidth=getWidth();cachedGeneration=generation;cachedChosen=chosen;cachedMarks=marks;}
            int save=canvas.save();canvas.clipRect(10,0,Math.max(10,getWidth()-10),getHeight());float baseline=(value instanceof Entry?5:0)-text.ascent();primary.draw(canvas,left,baseline);if(secondary!=null)secondary.draw(canvas,left,5+primaryHeight-detail.ascent());if(value instanceof Entry&&marks){Entry entry=(Entry)value;symbol(canvas,entry.group==Group.ORGANIZER?Mark.CHECK:entry.mark,5+(getHeight()-10-32)/2);}canvas.restoreToCount(save);
            if(value instanceof Entry){icon.setColor(WmControls.SHADOW);icon.setStrokeWidth(1);icon.setStrokeCap(Paint.Cap.BUTT);canvas.drawLine(0,getHeight()-1,getWidth(),getHeight()-1,icon);}}
    }
    private void refreshArtwork(){String revision=WmResources.revision(getContext());if(revision.equals(artworkRevision))return;String[] names={"","check","cross","question"};for(int i=1;i<4;i++)try{artwork[i]=WmResources.bitmap(getContext(),"calendar/participants/"+names[i]+".png",32,32);}catch(java.io.IOException absent){artwork[i]=null;}artworkRevision=revision;}
    private void symbol(Canvas canvas,Mark mark,int top){if(mark==Mark.NONE)return;Bitmap bitmap=artwork[mark.ordinal()];if(bitmap!=null){canvas.drawBitmap(bitmap,10,top,null);return;}int saved=canvas.save();canvas.translate(10,top);icon.setStyle(Paint.Style.STROKE);icon.setStrokeWidth(3);icon.setStrokeCap(Paint.Cap.ROUND);icon.setAntiAlias(true);
        if(mark==Mark.CHECK){icon.setColor(0xff278ac0);path.reset();path.moveTo(3,16);path.lineTo(12,25);path.lineTo(29,6);canvas.drawPath(path,icon);}
        else if(mark==Mark.CROSS){icon.setColor(0xffdf4444);canvas.drawLine(5,5,27,27,icon);canvas.drawLine(27,5,5,27,icon);}
        else{icon.setColor(0xff985ac2);canvas.drawArc(new RectF(7,3,25,18),180,210,false,icon);canvas.drawLine(16,18,16,22,icon);canvas.drawPoint(16,28,icon);}icon.setStyle(Paint.Style.FILL);canvas.restoreToCount(saved);}
}
