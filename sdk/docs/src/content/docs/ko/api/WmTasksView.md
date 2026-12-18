---
title: "WmTasksView"
slug: ko/api/wmtasksview
---
[API 색인](/ko/api/)

```java
public final class WmTasksView extends LinearLayout implements WmControls.RestyleListener,WmControls.LanguageListener
```

WM6.1 작업 목록 클라이언트입니다. 선택적인 입력 막대 아래에 완료 상자, 우선 순위 표시, 제목, 선택적인 기한 날짜로 된 행을 그립니다. 저장, 정렬, 필터는 소유자가 맡고, 각 행은 소유자의 인덱스를 콜백으로 돌려줍니다.

## Entry

```java
public static final class Entry
public final int index,priority;public final String title,due;public final boolean done,overdue;
public Entry(int index,String title,int priority,boolean done,String due,boolean overdue)
```

`index`는 소유자가 쓰는 작업 키입니다. `priority`는 부호만 남깁니다. 1은 높음, 0은 보통, -1은 낮음입니다. `due`는 표시할 문자열이며 null이나 빈 문자열이어도 됩니다. `title`이 null이면 `IllegalArgumentException`이 발생합니다. 완료되지 않은 `overdue` 작업은 빨간색으로 그립니다.

## Listener

```java
public interface Listener {
    void toggle(Entry entry,boolean done);
    void open(Entry entry);
    void add(String subject);
    void hold(Entry entry,View anchor,int x,int y);
}
```

완료 상자를 누르면 새 상태로 `toggle`을 호출합니다. 행의 다른 곳을 누르면 행을 선택하고 `open`을 호출합니다. 길게 누르면 열지 않고 선택만 한 뒤, 소유자의 상황 메뉴용으로 `anchor` 기준 좌표와 함께 `hold`를 호출합니다. 입력 막대에서 Enter나 완료를 누르면 앞뒤 공백을 뺀 제목으로 `add`를 호출하고 막대를 비웁니다. 뷰는 Entry를 직접 바꾸지 않습니다. 소유자가 데이터를 고친 뒤 `setEntries`를 호출하세요.

## 생성자

```java
public WmTasksView(Context context,Typeface regular,Typeface bold,int selection,Listener listener)
```

두 글꼴과 리스너가 모두 필요하며 null이면 `IllegalArgumentException`이 발생합니다. 처음에는 입력 막대가 숨겨져 있고 기한 날짜를 표시하지 않습니다.

## 메서드

```java
public void setEntries(Entry[] values)
public Entry selected()
public void setOptions(boolean showDates,boolean entryBarVisible)
public static String shortDate(java.util.Locale locale,String iso)
```

`setEntries`는 배열을 복사하며 null 배열이나 null 항목은 거부합니다. 같은 `index`의 항목이 남아 있으면 선택을 유지하고, 없으면 선택을 해제합니다. `selected()`는 선택된 항목이나 null을 반환합니다.

`setOptions`는 원본 작업 옵션의 "기한 표시"와 "작업 입력 막대 표시"에 해당합니다.

`shortDate`는 ISO `yyyy-MM-dd` 값을 달력 도구 모음의 짧은 날짜(한국어는 `yy-MM-dd`)로 바꿉니다. null이거나 형식이 틀리면 빈 문자열을 반환합니다.

우선 순위 표시는 리소스 팩의 `tasks/priority-high.png`, `tasks/priority-low.png`를 쓰고, 팩이 없으면 글리프로 대신합니다. 스타일과 언어 변경은 즉시 반영됩니다.
