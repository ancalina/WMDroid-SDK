---
title: "WmTrackBar"
slug: ko/api/wmtrackbar
---
[API](/ko/api/)

```java
public final class WmTrackBar extends View implements WmControls.RestyleListener,WmControls.LanguageListener
```

논리 VGA 픽셀로 그리는 단계형 트랙바입니다. 오목한 채널, 사각 손잡이, 눈금 11개로 구성됩니다.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmTrackBar.java`

## 생성자

```java
public WmTrackBar(Context context,int min,int max,int step,int value,int accent,String description,String language,Change change);
public interface Change { void set(int value); }
```

| 매개변수 | 의미 |
| --- | --- |
| `min`, `max`, `step` | 범위와 단계. `max`는 `min`보다 커야 하고, `step`은 양수이며, `max - min`은 `step`의 배수여야 합니다. 아니면 `IllegalArgumentException`이 발생합니다. |
| `value` | 초기값. 범위로 제한하고 단계에 맞춥니다. |
| `accent` | 선택 색. 손잡이는 `WmPalette.face(accent)`를 사용합니다. |
| `description` | 값으로 서식화하는 한국어 원문 키. 예: `"화면 밝기 %d%%"`. `null`이면 콘텐츠 설명을 설정하지 않습니다. |
| `change` | 필수. 터치나 키로 값이 바뀔 때만 UI 스레드에서 호출됩니다. |

높이는 논리 픽셀 80 정도를 사용합니다. 채널은 양쪽에서 18픽셀 들어가 있습니다.

## getValue, setValue

```java
public int getValue();
public void setValue(int next);
```

`setValue`는 `next`를 범위로 제한하고 단계에 맞추며, `change`를 호출하지 않습니다.

## 입력

터치 DOWN, MOVE, UP은 가장 가까운 단계를 선택하고 부모의 터치 가로채기를 막습니다. DPAD 왼쪽과 오른쪽은 한 단계씩 이동합니다. 비활성 트랙바는 입력을 무시하고 손잡이를 회색으로 그립니다.
