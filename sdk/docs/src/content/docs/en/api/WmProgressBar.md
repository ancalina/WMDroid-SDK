---
title: "WmProgressBar"
slug: en/api/wmprogressbar
---
[API](/en/api/)

```java
public final class WmProgressBar extends View implements WmControls.RestyleListener
```

WM progress bar (msctls_progress32 without PBS_SMOOTH).

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmProgressBar.java`

Draws a black `2`-pixel frame, a white interior (light grey when disabled) and blocks in the fill colour. Each block is two thirds of the inner height wide with a `2`-pixel gap; the last block is cut at the current value. It takes no focus and does not handle touches.

## WmProgressBar

```java
public WmProgressBar(Context context,int fill);
```

`fill` is the ARGB block colour, normally the theme selection colour. The range starts at `0..100` with value `0`.

## setMax / getMax

```java
public void setMax(int max);
public int getMax();
```

Sets the range end. A value that is not positive throws `IllegalArgumentException`. The current value is clamped to the new range.

## setProgress / getProgress

```java
public void setProgress(int progress);
public int getProgress();
```

Clamps to `0..max` and redraws only when the value changes.

## onWmRestyle

```java
public void onWmRestyle(Typeface regular,Typeface bold,int selection,int tabColor);
```

Uses `selection` as the new fill colour.
