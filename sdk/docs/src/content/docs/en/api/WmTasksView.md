---
title: "WmTasksView"
slug: en/api/wmtasksview
---
[API index](/en/api/)

```java
public final class WmTasksView extends LinearLayout implements WmControls.RestyleListener,WmControls.LanguageListener
```

WM6.1 Tasks list client: an optional entry bar, then rows of completion box, priority mark, subject and optional due date. The owner keeps storage, sorting and filtering; each row carries the owner's index back through the callbacks.

## Entry

```java
public static final class Entry
public final int index,priority;public final String title,due;public final boolean done,overdue;
public Entry(int index,String title,int priority,boolean done,String due,boolean overdue)
```

`index` is the owner's key for the task. `priority` is reduced to its sign: 1 high, 0 normal, -1 low. `due` is the display text and may be null or empty. A null `title` throws `IllegalArgumentException`. An `overdue` task that is not done is drawn in red.

## Listener

```java
public interface Listener {
    void toggle(Entry entry,boolean done);
    void open(Entry entry);
    void add(String subject);
    void hold(Entry entry,View anchor,int x,int y);
}
```

A tap on the completion box calls `toggle` with the new state; a tap elsewhere on the row selects it and calls `open`. Tap-and-hold selects the row without opening it and calls `hold` with coordinates in `anchor`, for the owner's context menu. `add` receives the trimmed subject when Enter or Done is pressed in the entry bar; the bar is then cleared. The view never changes an Entry itself: call `setEntries` after the owner updates its data.

## Constructor

```java
public WmTasksView(Context context,Typeface regular,Typeface bold,int selection,Listener listener)
```

Both fonts and the listener are required; null throws `IllegalArgumentException`. The entry bar starts hidden and due dates are not shown.

## Methods

```java
public void setEntries(Entry[] values)
public Entry selected()
public void setOptions(boolean showDates,boolean entryBarVisible)
public static String shortDate(java.util.Locale locale,String iso)
```

`setEntries` copies the array and rejects a null array or entry. The selection is kept when an entry with the same `index` is still present, and cleared otherwise. `selected()` returns the selected entry, or null.

`setOptions` mirrors the native Tasks options "Show due dates" and "Show Tasks entry bar".

`shortDate` formats an ISO `yyyy-MM-dd` value as the calendar toolbar short date (`yy-MM-dd` in Korean). It returns an empty string for null or malformed input.

Priority marks come from the resource pack (`tasks/priority-high.png`, `tasks/priority-low.png`) and fall back to a glyph when the pack is absent. Restyle and language changes apply live.
