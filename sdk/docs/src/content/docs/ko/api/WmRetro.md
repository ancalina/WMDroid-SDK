---
title: "WmRetro"
slug: ko/api/wmretro
---
[API](/ko/api/)

```java
public final class WmRetro
```

프로세스 전체에 적용하는 옛 기기 표시 정책입니다. 줄 단위 스크롤, 16비트 색, 보간 없는 VGA 픽셀, LCD 화면 색감을 다룹니다.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmRetro.java`

## apply

```java
public static void apply(Activity activity,boolean retro,boolean lineScroll,boolean color16);
public static void apply(Activity activity,boolean retro,boolean lineScroll,boolean color16,boolean pixels);
public static void apply(Activity activity,boolean retro,boolean lineScroll,boolean color16,boolean pixels,boolean lcd);
```

UI 스레드에서 호출합니다. 모든 스위치는 `retro`가 true일 때만 적용됩니다. 짧은 오버로드는 현재 `pixels`, `lcd` 값을 유지합니다. 줄 정책은 [WmLineScrollView](/ko/api/wmlinescrollview/)가 제스처마다 읽습니다. 색 정책은 `activity`의 창에 즉시 적용됩니다. [WmApplet](/ko/api/wmapplet/)은 셸 상태로 이 메서드를 호출합니다. WmApplet이 아닌 Activity는 직접 호출해야 합니다.

16비트 색:

| API | 방식 |
| --- | --- |
| 33 이상 | 창 전체 RenderEffect 셰이더로 R5 G6 B5로 양자화합니다. 매 프레임 창을 셰이더로 다시 그립니다. |
| 32 이하 | 창 형식 `RGB_565`. API 26~32의 하드웨어 렌더링은 이 형식을 무시할 수 있습니다. |

## lineScroll

```java
public static boolean lineScroll();
```

현재 줄 정책을 반환합니다. WmLineScrollView를 상속할 수 없는 자체 스크롤 컨테이너에서 사용합니다.

## window

```java
public static void window(Activity activity);
```

현재 색 정책을 `activity`의 창에 적용합니다. `apply` 이후에 만든 창에 호출합니다.

## color16

```java
public static boolean color16();
```

현재 색 정책을 반환합니다.

VGA 픽셀(`pixels`): [WmViewport](/ko/api/wmviewport/)의 내용을 가로 480픽셀 레이어에 그린 뒤 보간 없이 확대해 논리 픽셀 하나가 또렷한 사각형이 됩니다. 글꼴 부드럽게를 함께 끄면 글자도 계단 모양이 됩니다. API 32 이하에서는 레이어가 보간되어 확대되므로 덜 또렷합니다.

LCD 색감(`lcd`): 2008년 TFT 화면처럼 대비와 채도를 조금 낮추고 흰색을 약간 차갑게 합니다. API 33 이상에서만 동작하며 픽셀 격자는 그리지 않습니다.

API 33 이상에서는 색, 픽셀, LCD 스위치가 창 루트 뷰의 RenderEffect 하나를 함께 씁니다. 그 뷰에 다른 RenderEffect를 설정하지 마세요.

## pixels

```java
public static boolean pixels();
```

현재 VGA 픽셀 정책을 반환합니다.

## lcd

```java
public static boolean lcd();
```

현재 LCD 색감 정책을 반환합니다.
