---
title: "WmViewport"
slug: ko/api/wmviewport
---
[API](/ko/api/)

한 논리 window를 물리 화면에 균일 배율로 배치합니다.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmViewport.java`

```text
public class WmViewport extends ViewGroup
```

## 생성자, setContent, content, addView

```text
public final void setContent(View content);
public final View content();
public WmViewport(Context context);
public void addView(View child,int index,ViewGroup.LayoutParams params);
```

null content는 `IllegalArgumentException`입니다. 기존 child를 교체하고 smoothing layer를 적용합니다. 동일 View는 그대로 유지합니다. content는 현재 child 또는 null입니다. 추가 child는 `IllegalStateException`입니다. 다른 parent에 붙은 View는 먼저 분리하세요. 모든 View 변경은 main thread입니다.

## scalePercent, setScalePercent, getLogicalWidth, getLogicalHeight, getScale

```text
public final int getLogicalWidth();
public final void setScalePercent(int value);
public final float getScale();
public static int scalePercent(int value);
public final int getLogicalHeight();
```

배율 percent는 50–100으로 제한하며 기본 100입니다. 논리 너비는 round(480*100/percent), 실제 배율은 물리 너비/논리 너비입니다. 물리 너비가 없으면 getScale은 0입니다. 화면 높이는 이 균일 배율과 inset에서 계산하며 getLogicalHeight는 측정된 child 높이입니다.

## setTopInset, setBottomInset, getUsableHeight

```text
public final void setTopInset(int pixels);
public final int getUsableHeight();
public final void setBottomInset(int pixels);
```

inset은 물리 픽셀이며 음수는 0입니다. usableHeight는 전체 높이에서 두 inset을 뺀 값이며 최소 0입니다. 좌표 변환에 inset을 다시 적용하지 마세요.

## applyDisplay, screenMode

```text
public final void applyDisplay(Activity owner,int scale,String mode);
public static String screenMode(String value);
```

owner window에 배율과 화면 정책을 적용합니다. 다른 mode 문자열은 full입니다.

| mode | Android 상태 표시줄 | 상단 검은 띠 |
| --- | --- | --- |
| full | 숨김 | 디스플레이 컷아웃 높이 |
| black | 숨김 | 상태 표시줄과 컷아웃 높이 중 큰 값 |
| status | 표시 | 상태 표시줄과 컷아웃 높이 중 큰 값 |

어떤 mode도 몰입 모드를 쓰지 않습니다. 내비게이션 바는 기본 제스처와 함께 계속 보이며, 투명 배경에 밝은 버튼으로 표시됩니다. full과 black에서 위쪽 `WmMetrics.BAR` 논리 픽셀 안에서 시작한 아래 방향 쓸기는 알림창을 엽니다. `android.permission.EXPAND_STATUS_BAR`가 필요하며 SDK 매니페스트가 선언합니다. 알림창 호출이 실패하면 API 30 이상에서는 대신 상태 표시줄을 표시합니다. 창 포커스가 돌아오면 다시 숨깁니다. keyboard 정책은 observeImeInsets 이후 적용합니다.

## setNavigationRow

```text
public final void setNavigationRow(Bitmap row);
```

논리 행 하나를 아래쪽 시스템 inset(내비게이션 바) 위로 늘려 그립니다. `null`이면 검게 둡니다. [WmCommandBar](/ko/api/wmcommandbar/)는 바가 viewport 내용 맨 아래에서 끝날 때 이 값을 설정합니다. 마지막으로 배치된 바의 행은 그 바가 분리된 뒤에도 남습니다.

## observeImeInsets

```text
public final void observeImeInsets();
```

API 30 이상은 ADJUST_NOTHING, IME inset을 사용합니다. 이전 버전은 ADJUST_RESIZE, visible frame 차이로 감지합니다. floating keyboard의 정확한 높이는 이전 경로에서 확인하지 못할 수 있습니다. detach는 observer, bottom inset을 해제합니다.

## setTouchSoundLevel, getTouchSoundLevel

```text
public final void setTouchSoundLevel(int level);
public final int getTouchSoundLevel();
```

0=끄기, 1=작게, 2=크게입니다. 범위 밖은 `IllegalArgumentException`입니다. 처리된 DOWN에만 소리를 냅니다. attach 시 player를 만들고 off, detach 시 해제합니다.

## onViewportBoundsChanged, lifecycle, drawing, touch

```text
public boolean dispatchTouchEvent(MotionEvent event);
protected void onAttachedToWindow();
protected void onDetachedFromWindow();
protected void onSizeChanged(int width,int height,int oldWidth,int oldHeight);
protected void onMeasure(int widthSpec,int heightSpec);
protected void dispatchDraw(Canvas canvas);
protected void onLayout(boolean changed,int left,int top,int right,int bottom);
protected void onViewportBoundsChanged();
```

크기, 배율, inset 변경 때 호출하는 protected hook입니다. subclass의 좌표 의존 feedback을 취소하세요.
