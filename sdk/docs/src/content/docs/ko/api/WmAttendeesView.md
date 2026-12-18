---
title: "WmAttendeesView"
slug: ko/api/wmattendeesview
---
읽기 전용 참석자 목록이다. 이끌이, 필수 참석자, 선택 참석자 순서로 표시한다. 빈 그룹은 생략한다. 이름과 주소는 호출자 데이터이며, 이 View는 제공자를 조회하지 않는다.

```java
public WmAttendeesView(Context context, Typeface font, String language, int selection);
public WmAttendeesView(Context context, Typeface font, Typeface bold, String language, int selection);
```

`font`와 `bold`는 null이면 안 된다. 단일 글꼴 생성자는 두 역할에 `font`를 사용한다. `language`는 WmStrings 언어 선택 규칙을 따른다. `selection`은 공유 테마의 ARGB 색이다. 부모는 너비와 높이를 제한해야 한다. View 메서드는 UI 스레드에서 호출한다.

## Entry

```java
public Entry(String key, String name, String address, Group group, Mark mark);
public final String key, name, address;
public final Group group;
public final Mark mark;
```

모든 인수가 필수다. `key`는 비어 있으면 안 된다. 문자열에 NUL이 있으면 안 된다. 위반하면 `IllegalArgumentException`을 던진다. 빈 이름과 주소는 허용한다. Entry 값은 변경할 수 없다.

| Group | 표시 그룹 |
| --- | --- |
| `ORGANIZER` | 이끌이 |
| `REQUIRED` | 필수 참석자 |
| `OPTIONAL` | 선택 참석자 |

`Mark.NONE`, `CHECK`, `CROSS`, `QUESTION`은 표시 심볼을 선택한다. 제공자의 응답 상태 숫자를 직접 나타내지 않으므로, 호출자가 먼저 값을 대응시켜야 한다.

이끌이 외 항목에 표시가 있을 때만 응답 심볼 영역을 표시한다. 이때 이끌이 행은 제공된 mark와 관계없이 CHECK를 사용한다.

## setEntries / entries

```java
public void setEntries(Entry[] entries);
public Entry[] entries();
```

`setEntries`는 배열을 복사한다. null 배열, null 항목, 중복 key는 데이터를 바꾸기 전에 `IllegalArgumentException`을 던진다. 그룹 안에서는 입력 순서를 유지한다. 선택은 key를 따라간다. 기존 key가 없으면 첫 그룹 항목을 선택한다. 가능한 범위에서 첫 표시 위치와 픽셀 오프셋을 유지한다.

`entries`는 입력 순서의 배열 복사본을 반환한다. 빈 입력에는 없음이 표시된다. 터치와 키보드 선택은 선택 상태만 바꾼다. 편집, 연락처 조회, 초대 전송은 소유자가 담당한다.

## 실시간 표시 변경

```java
public void onWmRestyle(Typeface regular, Typeface bold, int selection, int tabColor);
public void onWmLanguageChanged(String language);
```

공유 `restyleTree`, `localizeTree`가 호출한다. 한국어, 일본어, 중국어 카탈로그 언어는 제목과 이름에 `regular`를 사용하고, 다른 언어는 `bold`를 사용한다. 주소는 항상 `regular`다. 전달한 글꼴을 합성 볼드 없이 사용한다. 글꼴 변경은 행 치수를 다시 계산한다. 테마와 언어를 바꿔도 항목 데이터와 선택은 유지한다. regular와 bold 글꼴은 null이면 안 된다. 언어 변경도 글꼴 치수를 다시 계산한다.

지원되는 파일 글꼴 치수가 있으면 복원한 스타일 글꼴 배율 규칙을 적용한다. 셀 높이 계산에서 글자 크기를1/16픽셀 단위로 유지한다. 한국어 카탈로그에서 원본 Tahoma의 기본 논리192DPI 프로필은 글자 크기23.1875, 행 높이66으로 계산된다. 글꼴 치수를 알 수 없으면 SDK 글자 크기24를 유지한다. 그룹 제목은 본문 스타일 크기와 별도로 SDK 글자 크기24를 사용한다. 지원되는 파일 치수는 복원한 GDI 내부 행간 계산을 사용한다. 치수가 없는 시스템 글꼴은 셀 높이와 글자 크기의 차이로 내부 행간을 추정한다. Android 말줄임은 대체 구현이며, 원본 화면의 픽셀 일치는 미검증이다.

## 리소스팩

다음 PNG를 선택적으로 제공할 수 있다. 크기는32×32 픽셀이어야 한다.

- `calendar/participants/check.png`
- `calendar/participants/cross.png`
- `calendar/participants/question.png`

없거나 잘못된 이미지는 Canvas 벡터 심볼로 대체한다. 공유 스타일 갱신 시 리소스 버전이 바뀌면 이미지를 다시 읽는다. 필요한 행만 생성하며, 텍스트 배치는 해당 행의 데이터, 폭, 글꼴, 언어, 선택이 바뀔 때 다시 계산한다.
