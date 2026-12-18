---
title: "WmCommandMenu"
slug: ko/api/wmcommandmenu
---
[API](/ko/api/)

하단 명령에 연결된 스크롤, 하위 메뉴 팝업입니다.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmCommandMenu.java`

## WmCommandMenu

```text
public final class WmCommandMenu extends FrameLayout implements WmControls.BackHandler,WmControls.RestyleListener
public final WmRadioMenu menu;
public WmCommandMenu(Context context,WmCommandBar bar,boolean right,Typeface font,String[] labels,int selected,String selectedSuffix,int selection,WmRadioMenu.Selection action,Runnable onDismiss);
public WmCommandMenu(Context context,WmCommandBar bar,boolean right,Typeface font,WmMenuItem[] entries,String selectedSuffix,int selection,WmRadioMenu.Selection action,Runnable onDismiss);
public WmCommandMenu(Context context,WmCalendarHeader toolbar,int command,Typeface font,String[] labels,int selected,String selectedSuffix,int selection,WmRadioMenu.Selection action,Runnable onDismiss);
public WmRadioMenu activeMenu();
public int depth();
public boolean back();
public void dismiss();
public boolean dispatchKeyEvent(KeyEvent event);
public boolean dispatchTouchEvent(MotionEvent event);
protected void onMeasure(int widthSpec,int heightSpec);
protected void onLayout(boolean changed,int l,int t,int r,int b);
public void onWmRestyle(Typeface regular,Typeface bold,int selection,int tabColor);
protected void onAttachedToWindow();
protected void onDetachedFromWindow();
```

기준 뷰(bar 또는 toolbar), action은 필수이며 entries는 비어 있으면 안 됩니다. 잘못된 값은 `IllegalArgumentException`입니다. tree API의 callback은 활성 leaf의 WmMenuItem.id를 받습니다. flat API는 선택한 labels index를 받습니다. flat selected는 -1 또는 유효 index입니다.

menu는 root, activeMenu는 현재 child, depth는 root 포함 개수입니다. submenu 선택은 root를 유지하고 child를 추가합니다. `back()`은 child 한 개를 닫으면 true, root뿐이거나 닫혔으면 false입니다. false일 때 owner가 root를 닫으세요.

leaf 선택은 먼저 dismiss하고 action을 실행합니다. dismiss는 parent에서 제거하고 onDismiss를 한 번 호출합니다. detach도 정리, onDismiss를 수행합니다. 닫힌 인스턴스는 재사용하지 마세요. 생성, 변경, callback은 main thread입니다. 현재 restyle hook은 font, selection을 저장하고 재측정을 요청합니다. 기존 row 갱신은 [WmControls.restyleTree(commandMenu, regular, bold, selection, tabColor)](/ko/api/wmcontrols/#restyletree)를 호출하세요.

붙은 팝업이 키보드 포커스를 가집니다. 닫을 때 팝업이 포커스를 가지고 있고 이전 view가 표시 중이면 포커스를 돌려줍니다.
입력 모드와 관계없이 `defaultCommand=true`인 첫 항목을 초기 선택합니다.
기본 항목이 없으면 터치 모드에서는 무선택, 비터치 모드에서는 배열의 첫 항목을 선택합니다.
flat `selected` 인수는 라디오 표시이며 키보드 선택과 별개입니다.
기본 항목 플래그는 글꼴 굵기나 활성 상태를 바꾸지 않습니다. 기본 항목이 구분선이면 강조할 글자 없이 인덱스만 유지합니다.

하위 메뉴는 touch-down에서 엽니다. 선택된 부모 항목을 다시 누르면 child와 그 아래 메뉴를 닫고 부모 선택을 해제합니다. touch-up에서는 다시 열지 않습니다.
다른 하위 메뉴를 열면 기존 child를 교체하고 같은 기본 항목 규칙으로 초기 선택합니다.
기본 항목이 없으면 명령 키로 연 child는 배열의 첫 항목을 선택하고, 터치로 연 child는 무선택입니다.
초기 선택 항목은 레이아웃 후 화면 안에 표시합니다. 이후 레이아웃은 선택이나 스크롤 위치를 기본 항목으로 되돌리지 않습니다.

| 보조 키 없는 입력 | 결과 |
| --- | --- |
| Up / Down | 항목을 순환하고 구분선을 건너뜁니다. 비활성 항목도 선택할 수 있으며 강조 배경, 회색 글자로 표시합니다. |
| Enter / Numpad Enter / DPAD Center | 선택한 하위 메뉴를 열거나 활성 명령을 실행합니다. 비활성 항목은 실행하지 않습니다. |
| Right | 선택한 활성 하위 메뉴를 열고 기본 항목을 선택합니다. 기본 항목이 없으면 배열의 첫 항목을 선택합니다. |
| Left / Escape | 하위 메뉴 하나를 닫고 부모의 선택을 유지합니다. root에서는 첫 key-down만 닫고 반복 key-down은 무시합니다. |

탐색은 명령 callback을 호출하지 않습니다. 탐색 키에 보조 키가 있거나 팝업이 비활성, 분리, 숨김, 종료 상태이면 명령을 실행하지 않습니다.
키 처리는 단일열, 왼쪽에서 오른쪽 방향 메뉴를 지원합니다. 오른쪽에서 왼쪽 방향과 다열 메뉴는 미지원입니다.

문자 키는 현재 메뉴의 선택 항목 다음부터 순환 검색합니다.
원본 label의 첫 `&` 다음 문자가 단축키입니다. 비교에는 `Character.toUpperCase(char)`를 씁니다.
`&Open`은 `o`, `&&Open`은 `&`에 대응합니다. `Open`과 끝의 `&`에는 단축키가 없습니다. 뒤의 다른 `&`는 검색하지 않습니다.

활성 일치 항목이 하나면 명령을 실행하거나 키보드 초기 선택 규칙으로 하위 메뉴를 엽니다.
여러 개면 다음 일치 항목만 선택합니다. 실행하거나 하위 메뉴를 열지 않으며, 문자 반복 입력으로 순환합니다.
비활성 일치 항목은 개수에서 제외합니다. 일치 항목이 모두 비활성이면 전체 팝업을 닫고 명령은 실행하지 않습니다.
일치하지 않는 문자 키는 팝업을 유지합니다.

Shift, Alt 문자 키를 허용합니다. Android 문자표를 조회할 때 Alt를 제거합니다. Ctrl, Meta 문자 조합은 무시합니다.
같은 팝업 인스턴스에 전달된 해당 key-up은 닫힘이나 보조 키 해제 뒤에도 소비합니다.
`ACTION_MULTIPLE`, `KEYCODE_UNKNOWN` 입력은 Ctrl, Alt, Meta 없는 출력 가능한 UTF-16 문자를 처리합니다. 팝업이 닫히면 중단합니다.

명령 표시 문구는 단독 `&`를 제거하고, `&&`는 `&` 하나로 표시합니다.
노출된 QWERTY 하드웨어 키보드에서 단축키 밑줄을 표시합니다. Android 설정이 `KEYBOARD_QWERTY`와 `HARDKEYBOARDHIDDEN_NO`를 보고해야 합니다. 소프트웨어 키보드는 밑줄을 켜지 않습니다.
마지막 단독 `&`가 밑줄 대상을 정합니다. 끝의 `&`에는 표시할 대상이 없습니다. 이 표시 규칙은 위의 첫 표시자 입력 검색을 바꾸지 않습니다.
밑줄이 숨겨지면 닫힌 `(&...)` 구간을 제거합니다. `Open(&X)`는 `Open`으로 표시하며, 구간 밖 공백은 유지합니다. 닫히지 않은 구간은 `(`를 유지하고 `&`를 제거합니다.
키보드 구성 변경 시 열린 부모, 자식 메뉴를 갱신합니다. 폭과 접근성 문구는 표시 문자열을 사용하며, 선택됨 접근성 접미사는 유지합니다.

밑줄은 Android 문자 폭과 baseline+1을 사용합니다. 두께는 SDK의 192-DPI 모델에서 논리 픽셀 2입니다. 말줄임 처리된 대상에는 밑줄을 그리지 않습니다.
NUL 앞의 첫 TAB이 본문과 단축키 표시 문구를 나눕니다. `&Open\t&Ctrl+O`는 두 열로 표시하며, 각 열이 밑줄을 따로 계산합니다. 메뉴 단계마다 단축키 열을 정렬합니다. 비활성 행도 최대 폭 계산에 포함합니다.
본문만 말줄임하며, ASCII 마침표 세 개(`...`)를 본문 표시 영역 오른쪽 끝에 맞춰 따로 그립니다. 좁은 화면에서는 마침표나 단축키 문구가 잘릴 수 있습니다. 접근성 문구에는 두 열과 선택됨 접미사를 유지합니다. 단축키 표시 문구는 accelerator key를 등록하지 않습니다.
글꼴, 키보드 구성 변경 시 열 위치를 다시 계산합니다. 문구 해석, 폭 맞춤, shaping은 그리기 밖에서 처리합니다. 반복 그리기는 준비된 줄을 재사용하며, 레이아웃, 글꼴, 구성, 문자 색 변경 시 갱신합니다.

폭은 SDK의 192-DPI 모델에서 논리 픽셀을 사용합니다. 본문 inset30, 화살표 여유14, 원본 ROM 스크롤바 여유26, 테두리2입니다. B와 S는 각 열의 최대 표시 폭을 올림한 값입니다. client 폭은 `min(446, B+54+(S>0 ? S+5 : 0))`이며, menuWidth에는 테두리4를 더합니다. 단축키 x는 `clientWidth-S-24`입니다.
해당 메뉴에 비어 있지 않은 단축키 문구가 없으면 빈 단축키 행의 본문을 유지합니다. 단축키 안의 추가 TAB은 공백으로 표시하고 측정합니다. 추가 TAB의 원본 측정, 긴 버퍼 동작은 재현하지 않습니다.

접두부를 자를 때 code point는 유지하지만 전체 grapheme cluster는 보장하지 않습니다. 음수 본문 여유는 0으로 제한하며, 원본 fallback의 sign-bit mask는 재현하지 않습니다. 명령 행 높이는 `floor(4*CY/3)+1`입니다. CY는 주 Android 글꼴의 descent−ascent를 올림한 값입니다. 본문, 단축키 문구는 행 위쪽+1에서 시작하고, 하위 메뉴 화살표는 `floor((height-14)/2)-1`에 배치합니다. 스타일 변경 시 행 높이와 메뉴 영역을 갱신합니다. Android CY가 원본 GDI 글꼴 캐시 측정값을 대신하며, 원본 픽셀 일치는 미검증입니다. GDI 글꼴 overhang과 NLS 그리기는 재현하지 않습니다.
WinCE NLS 대소문자 규칙, 첫 문자 메뉴 플래그, owner `WM_MENUCHAR` callback은 재현하지 않습니다.

## 일정 툴바 배치

툴바 생성자는 `YEAR_PICKER`, `MONTH_PICKER`, `WEEK_PICKER`만 받는다. 다른 명령은 `IllegalArgumentException`을 던진다.
현재 표시된 툴바 항목을 사용한다. 헤더가 속한 [WmWindow.popupLayer()](/ko/api/wmwindow/)에 팝업을 추가한다. 소유자는 헤더를 제거하기 전에 팝업을 닫아야 한다.

기준점은 항목 오른쪽+4, 툴바 아래쪽−2다. 논리 뷰 좌표로 변환한 뒤 팝업 오른쪽을 기준점에 맞춘다.
높이 한도는 툴바 아래의 빈 공간이 아닌 창 전체 높이다. 화면 밖으로 넘치면 왼쪽, 위쪽으로 옮긴다.
배율은 배치 이후 한 번 적용한다. 하단 명령 생성자의 클라이언트 영역 배치는 유지한다.

콜백은 배열 인덱스를 전달한다. 닫기, 키보드, 행, 재스타일 규칙은 위와 같다.
원본 픽셀 일치와 실행 중 WinCE 작업 영역 변경은 검증하지 않았다.
