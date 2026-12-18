---
title: "WmWaitCursor"
slug: ko/api/wmwaitcursor
---
[API](/ko/api/)

```java
public final class WmWaitCursor extends View
```

뷰 가운데에 그리는 WM 대기 커서입니다.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmWaitCursor.java`

프레임은 리소스팩의 `status/wait/wait-01.png`~`wait-16.png`(64×64)를 100 ms씩 사용합니다. 프레임이 없으면 4색 바퀴를 그립니다. 터치를 소비하지 않습니다. 작업 중인 내용 위에 추가하고 작업이 끝나면 제거합니다.

## draw

```java
public static void draw(Canvas canvas,View view,long startedAt);
```

현재 프레임을 `view` 가운데에 그립니다. `startedAt`은 `SystemClock.uptimeMillis()` 기준 시작 시각입니다. 애니메이션하려면 호출자가 `view`를 invalidate해야 합니다.
