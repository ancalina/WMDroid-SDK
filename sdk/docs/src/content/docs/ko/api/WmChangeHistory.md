---
title: "WmChangeHistory"
slug: ko/api/wmchangehistory
---
필드별 실행 취소와 다시 실행 기록이다. 호출자는 변경 전 상태를 기록하고, 실행 취소와 다시 실행 시 현재 상태를 읽은 뒤 반환값을 적용한다. 이 클래스는 View나 제공자 데이터를 바꾸지 않는다.

```java
public final class WmChangeHistory<T>
public static final int LIMIT = 50;
public WmChangeHistory();
```

접근을 직렬화해야 한다. 내부 동기화는 없다. 상태 값은 불변 객체여야 한다. 복사 없이 참조를 보관한다. `LIMIT`은 실행 취소와 다시 실행 기록의 총수를 제한하며, 바이트 크기를 제한하지 않는다.

## Change와 Capture

```java
public static final class Change<T> {
    public final int field;
    public final T value;
}
public interface Capture<T> {
    T capture(int field);
}
```

`field`는 호출자가 정한 정수 키다. `Capture`는 해당 필드의 현재 상태를 읽고, null이 아닌 불변 값을 반환해야 한다. 함께 바뀌는 값들은 하나의 복합 필드로 묶을 수 있다. `Capture` 안에서 이력을 변경하면 안 된다.

## 기록과 초기화

```java
public void record(int field, T before);
public void coalesce(int field);
public void clear();
```

`record`는 변경 전 상태를 보관하고 다시 실행 기록을 버린다. 한도에 도달하면 가장 오래된 기록을 버린다. `before`가 null이면 이력을 바꾸지 않고 `IllegalArgumentException`을 던진다.

`coalesce`는 적용된 이력 끝에서 같은 `field`의 연속 기록을 가장 오래된 상태 하나로 묶는다. 다시 실행 기록이 있으면 아무것도 바꾸지 않는다. 입력 묶음이 끝나는 시점은 호출자가 정한다. 타이핑 타이머나 포커스 리스너는 제공하지 않는다.

`clear`는 모든 기록을 해제한다.

## 실행 취소와 다시 실행

```java
public boolean canUndo();
public boolean canRedo();
public Change<T> undo(Capture<T> current);
public Change<T> redo(Capture<T> current);
```

대상 필드의 현재 상태를 읽어 보관된 상태와 교환하고, 커서를 이동한 뒤 이전 기록을 반환한다. 이후 호출자가 `Change.value`를 `Change.field`에 적용한다.

콜백이나 읽은 값이 null이면 `IllegalArgumentException`을 던진다. 실행할 기록이 없거나 값을 읽는 중 이력을 변경하면 `IllegalStateException`을 던진다. `Capture` 예외는 그대로 전달하며 기록과 커서는 유지한다. 반환값 적용은 호출자 책임이며, 적용 실패를 자동으로 되돌리지 않는다.

```java
WmChangeHistory<String> history = new WmChangeHistory<>();
String[] value = {"A"};
history.record(1, value[0]);
value[0] = "B";
value[0] = history.undo(field -> value[0]).value; // A
value[0] = history.redo(field -> value[0]).value; // B
```

복원한 50개 필드별 변경 기록 구조를 따른다. 원본 필드의 읽기와 적용, 타이핑 묶음, 특수 기록 태그와 편집 메뉴 연결은 별도의 호출자 작업이다.
