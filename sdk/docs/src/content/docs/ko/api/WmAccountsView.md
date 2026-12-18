---
title: "WmAccountsView"
slug: ko/api/wmaccountsview
---
[API 색인](/ko/api/)

```java
public final class WmAccountsView extends View implements WmControls.RestyleListener
```

WM6.1 메시징 계정 선택 화면입니다. 각 행에 아이콘, 읽지 않은 개수를 붙인 계정 이름, 설정 안내 같은 선택적인 둘째 줄을 표시합니다. 행 목록은 소유자가 제공하고, 선택한 계정도 소유자가 엽니다.

## Account와 Listener

```java
public static final class Account
public final String name,detail;public final Bitmap icon;public final int unread;
public Account(String name,String detail,Bitmap icon,int unread)
public interface Listener {void open(int index);}
```

`name`은 필수이며 null이면 `IllegalArgumentException`이 발생합니다. null인 `detail`은 빈 문자열이 되고, 빈 detail이면 한 줄 행이 됩니다. `icon`은 null이어도 되며 크기를 바꾸지 않고 그리므로 32×32 논리 픽셀 비트맵을 넘기세요. `unread`가 양수이면 ` (n)`을 붙입니다. 행을 누르면 선택하고, 마지막으로 `setAccounts`에 넘긴 배열의 인덱스로 `open`을 호출합니다. 터치 슬롭보다 멀리 끌면 취소됩니다.

## 생성자와 메서드

```java
public WmAccountsView(Context context,Typeface regular,int selection,Listener listener)
public void setAccounts(Account[] values)
public int selected()
```

글꼴과 리스너가 필요하며 null이면 `IllegalArgumentException`이 발생합니다. `setAccounts`는 배열을 복사하고 null을 거부하며, 선택 위치를 새 범위 안으로 맞춥니다. `selected()`는 선택한 인덱스를 반환하고, 계정이 없으면 -1을 반환합니다. 이 뷰는 스크롤하지 않으므로 행이 클라이언트 높이를 넘을 수 있으면 [WmScrollView](/ko/api/wmscrollview/) 안에 넣으세요.
