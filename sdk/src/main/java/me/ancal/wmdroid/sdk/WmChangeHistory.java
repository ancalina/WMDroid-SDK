package me.ancal.wmdroid.sdk;

import java.util.ArrayList;

/** Field-keyed, bounded undo/redo. Callers supply immutable snapshots and apply returned changes. */
public final class WmChangeHistory<T> {
    public static final int LIMIT=50;
    public interface Capture<T> {T capture(int field);}
    public static final class Change<T> {
        public final int field;
        public final T value;
        private Change(int field,T value){this.field=field;this.value=value;}
    }
    private final ArrayList<Change<T>> changes=new ArrayList<>(LIMIT);
    private int cursor;
    private boolean capturing;
    public boolean canUndo(){return cursor>0;}
    public boolean canRedo(){return cursor<changes.size();}
    private void idle(){if(capturing)throw new IllegalStateException("History capture is active");}
    public void clear(){idle();changes.clear();cursor=0;}
    /** Record the field's state before mutation. A new branch discards redo records. */
    public void record(int field,T before){
        idle();if(before==null)throw new IllegalArgumentException("Immutable state required");
        while(changes.size()>cursor)changes.remove(changes.size()-1);
        if(changes.size()==LIMIT){changes.remove(0);cursor--;}
        changes.add(new Change<>(field,before));cursor++;
    }
    /** At the applied tail, retain the oldest state of consecutive records for this field. */
    public void coalesce(int field){
        idle();if(cursor!=changes.size())return;
        while(cursor>1&&changes.get(cursor-1).field==field&&changes.get(cursor-2).field==field){changes.remove(--cursor);}
    }
    public Change<T> undo(Capture<T> current){return move(current,true);}
    public Change<T> redo(Capture<T> current){return move(current,false);}
    private Change<T> move(Capture<T> current,boolean undo){
        idle();if(current==null)throw new IllegalArgumentException("Capture required");
        if(undo?!canUndo():!canRedo())throw new IllegalStateException(undo?"No undo record":"No redo record");
        int index=undo?cursor-1:cursor;Change<T> previous=changes.get(index);T now;
        capturing=true;
        try{now=current.capture(previous.field);if(now==null)throw new IllegalArgumentException("Immutable state required");}
        finally{capturing=false;}
        changes.set(index,new Change<>(previous.field,now));cursor+=undo?-1:1;return previous;
    }
}
