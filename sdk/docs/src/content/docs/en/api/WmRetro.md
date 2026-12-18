---
title: "WmRetro"
slug: en/api/wmretro
---
[API](/en/api/)

```java
public final class WmRetro
```

Process-wide old-device rendering policy: whole-line scrolling, 16-bit colour, unsmoothed VGA pixels and an LCD panel tone.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmRetro.java`

## apply

```java
public static void apply(Activity activity,boolean retro,boolean lineScroll,boolean color16);
public static void apply(Activity activity,boolean retro,boolean lineScroll,boolean color16,boolean pixels);
public static void apply(Activity activity,boolean retro,boolean lineScroll,boolean color16,boolean pixels,boolean lcd);
```

Call on the UI thread. Every switch takes effect only when `retro` is true. The shorter overloads keep the current `pixels` and `lcd` values. The line policy is read by [WmLineScrollView](/en/api/wmlinescrollview/) on each gesture. The colour policy is applied to `activity`'s window at once. [WmApplet](/en/api/wmapplet/) calls this from shell state; an Activity that is not a WmApplet must call it itself.

16-bit colour:

| API | Method |
| --- | --- |
| 33 or later | Full-window RenderEffect shader quantizes to R5 G6 B5. The window is redrawn through the shader every frame. |
| 32 or earlier | Window format `RGB_565`. API 26 to 32 hardware rendering can ignore this format. |

## lineScroll

```java
public static boolean lineScroll();
```

Returns the current line policy. Use it for custom scrolling containers that cannot extend WmLineScrollView.

## window

```java
public static void window(Activity activity);
```

Applies the current colour policy to `activity`'s window. Call it for a window created after `apply`.

## color16

```java
public static boolean color16();
```

Returns the current colour policy.

VGA pixels (`pixels`): the content of [WmViewport](/en/api/wmviewport/) is drawn into a 480-pixel-wide layer, then enlarged without smoothing so each logical pixel becomes a sharp block. Turn off font smoothing as well for aliased text. On API 32 or earlier the layer is enlarged with filtering, so the result is softer.

LCD tone (`lcd`): slightly lower contrast and saturation with cooler whites, like a 2008 TFT panel. API 33 or later only; no pixel grid is drawn.

On API 33 or later the colour, pixel and LCD switches share one RenderEffect on the window's root view. Do not set another RenderEffect on that view.

## pixels

```java
public static boolean pixels();
```

Returns the current VGA pixel policy.

## lcd

```java
public static boolean lcd();
```

Returns the current LCD tone policy.
