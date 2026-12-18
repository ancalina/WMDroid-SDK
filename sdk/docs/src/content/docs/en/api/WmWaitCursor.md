---
title: "WmWaitCursor"
slug: en/api/wmwaitcursor
---
[API](/en/api/)

```java
public final class WmWaitCursor extends View
```

WM busy wheel drawn at the centre of the view.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmWaitCursor.java`

Frames come from the resource pack (`status/wait/wait-01.png` to `wait-16.png`, 64×64) at 100 ms each. Without the frames, a four-colour wheel is drawn. The view never consumes touches. Add it over busy content and remove it when the work ends.

## draw

```java
public static void draw(Canvas canvas,View view,long startedAt);
```

Draws the current frame centred in `view`, with `startedAt` as the `SystemClock.uptimeMillis()` origin. The caller must invalidate `view` to animate.
