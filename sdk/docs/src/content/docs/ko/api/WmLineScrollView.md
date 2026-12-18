---
title: "WmLineScrollView"
slug: ko/api/wmlinescrollview
---
[API](/ko/api/)

```java
public class WmLineScrollView extends ScrollView
```

[WmRetro](/ko/api/wmretro/)의 줄 정책을 따르는 ScrollView입니다. [WmScrollView](/ko/api/wmscrollview/)가 내부에서 사용합니다.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmLineScrollView.java`

## 동작

`WmRetro.lineScroll()`이 true일 때:

- 끌면 내용이 행 위쪽 경계로 움직입니다. 단일 자식이 자식 2개 이상의 세로 `LinearLayout`이면 보이는 자식이 행입니다. 아니면 `lineStep()` 픽셀 간격이 행입니다.
- 손을 떼면 관성 없이 멈춥니다.
- 키 스크롤은 애니메이션 없이 이동합니다.

정책이 false이면 일반 ScrollView와 같습니다. 정책은 터치 DOWN과 키 이벤트마다 읽습니다.

## lineStep

```java
protected int lineStep();
```

세로 목록이 아닌 내용의 행 높이입니다. 기본값은 `WmControls.ROW_HEIGHT`(논리 픽셀 44)입니다. 글꼴에서 정한 행 높이를 쓰려면 재정의합니다.
