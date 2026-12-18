---
title: "WmChangeHistory"
slug: en/api/wmchangehistory
---
Field-keyed undo/redo storage. The owner records state before a change, captures current state during undo/redo, and applies the returned value. The class does not modify views or provider data.

```java
public final class WmChangeHistory<T>
public static final int LIMIT = 50;
public WmChangeHistory();
```

Access must be serialized; the class is not synchronized. State values must be immutable. References are retained without copying. `LIMIT` bounds the combined undo/redo records, not their byte size.

## Change and Capture

```java
public static final class Change<T> {
    public final int field;
    public final T value;
}
public interface Capture<T> {
    T capture(int field);
}
```

`field` is an owner-defined integer key. `Capture` reads the current state for that key; it must return a non-null immutable value. A compound field can contain multiple related values. Do not mutate history from `Capture`.

## Record and reset

```java
public void record(int field, T before);
public void coalesce(int field);
public void clear();
```

`record` stores the field's state before mutation and discards redo records. At capacity, it drops the oldest record. Null `before` throws `IllegalArgumentException` without changing history.

`coalesce` retains the oldest state of consecutive records for `field` at the applied tail. It does nothing while redo records exist. The owner chooses when an input group ends; the class has no typing timer or focus listener.

`clear` releases all records.

## Undo and redo

```java
public boolean canUndo();
public boolean canRedo();
public Change<T> undo(Capture<T> current);
public Change<T> redo(Capture<T> current);
```

Undo/redo captures the current state of the target field, exchanges it with the stored state, moves the cursor, and returns the stored change. Apply `Change.value` to `Change.field` afterward.

A null callback or null captured value throws `IllegalArgumentException`. An unavailable operation or history mutation during capture throws `IllegalStateException`. Capture exceptions propagate; records and cursor remain unchanged. Applying the returned value is an owner operation; an apply failure has no automatic rollback.

```java
WmChangeHistory<String> history = new WmChangeHistory<>();
String[] value = {"A"};
history.record(1, value[0]);
value[0] = "B";
value[0] = history.undo(field -> value[0]).value; // A
value[0] = history.redo(field -> value[0]).value; // B
```

The primitive follows the recovered 50-record, field-based history structure. Native field capture/apply, typing groups, special record tags, and editor menu wiring remain separate owner work.
