---
title: "WmTrackBar"
slug: en/api/wmtrackbar
---
[API](/en/api/)

```java
public final class WmTrackBar extends View implements WmControls.RestyleListener,WmControls.LanguageListener
```

Discrete trackbar in logical VGA pixels: sunken channel, square thumb, and 11 ticks.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmTrackBar.java`

## Constructor

```java
public WmTrackBar(Context context,int min,int max,int step,int value,int accent,String description,String language,Change change);
public interface Change { void set(int value); }
```

| Parameter | Meaning |
| --- | --- |
| `min`, `max`, `step` | Range and step. `max` must exceed `min`, `step` must be positive, and `max - min` must be a multiple of `step`; otherwise `IllegalArgumentException`. |
| `value` | Initial value, clamped and snapped to the step. |
| `accent` | Selection colour; the thumb uses `WmPalette.face(accent)`. |
| `description` | Korean source key formatted with the value, for example `"화면 밝기 %d%%"`. `null` sets no content description. |
| `change` | Required. Runs on the UI thread only when the value changes by touch or key. |

Use a height of about 80 logical pixels. The channel has an 18-pixel inset on each side.

## getValue, setValue

```java
public int getValue();
public void setValue(int next);
```

`setValue` clamps and snaps `next` and does not call `change`.

## Input

Touch DOWN, MOVE, and UP select the nearest step and stop parent interception. DPAD left and right move by one step. A disabled trackbar ignores input and draws a grey thumb.
