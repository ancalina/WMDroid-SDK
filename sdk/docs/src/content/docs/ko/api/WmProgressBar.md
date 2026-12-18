---
title: "WmProgressBar"
slug: ko/api/wmprogressbar
---
[API](/ko/api/)

```java
public final class WmProgressBar extends View implements WmControls.RestyleListener
```

WM 진행률 표시줄입니다(PBS_SMOOTH가 없는 msctls_progress32).

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmProgressBar.java`

검은 `2`픽셀 테두리, 흰 내부(비활성일 때 밝은 회색), 채움 색 블록을 그립니다. 블록 너비는 내부 높이의 2/3이고 블록 사이 간격은 `2`픽셀입니다. 마지막 블록은 현재 값 위치에서 잘립니다. 포커스를 받지 않고 터치를 처리하지 않습니다.

## WmProgressBar

```java
public WmProgressBar(Context context,int fill);
```

`fill`은 ARGB 블록 색이며 보통 테마 선택 색입니다. 범위는 `0..100`, 값은 `0`으로 시작합니다.

## setMax / getMax

```java
public void setMax(int max);
public int getMax();
```

범위 끝을 설정합니다. 0 이하이면 `IllegalArgumentException`을 발생시킵니다. 현재 값은 새 범위로 제한됩니다.

## setProgress / getProgress

```java
public void setProgress(int progress);
public int getProgress();
```

`0..max`로 제한하며 값이 바뀔 때만 다시 그립니다.

## onWmRestyle

```java
public void onWmRestyle(Typeface regular,Typeface bold,int selection,int tabColor);
```

`selection`을 새 채움 색으로 사용합니다.
