---
title: "WmMenuItem"
slug: ko/api/wmmenuitem
---
[API](/ko/api/)

명령, 체크, 구분선, 하위 메뉴의 불변 데이터입니다.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmMenuItem.java`

## 선언

```text
public final class WmMenuItem
public final int id;
public final String label;
public final boolean enabled;
public final boolean checked;
public final boolean separator;
public final boolean defaultCommand;
public static WmMenuItem command(int id,String label);
public static WmMenuItem checked(int id,String label,boolean checked);
public static WmMenuItem submenu(String label,WmMenuItem... children);
public static WmMenuItem separator();
public WmMenuItem withEnabled(boolean enabled);
public WmMenuItem withDefault(boolean defaultCommand);
public WmMenuItem[] children();
public boolean hasChildren();
```

command, checked의 id는 선택 callback이 받는 caller 지정 값입니다. label은 필수입니다. submenu는 null 아닌 child 1개 이상이 필요합니다. 잘못된 값은 `IllegalArgumentException`입니다.

children은 생성 시 복제하고 children()도 복제 배열을 반환합니다. `withEnabled()`와 `withDefault()`는 지정한 flag만 바꾼 새 불변 항목을 반환하며, 다른 필드와 children을 보존합니다. 원본 항목은 변경하지 않습니다. separator는 disabled, 빈 label, id=0입니다. submenu의 id도 0입니다.

모든 factory의 `defaultCommand` 기본값은 false입니다. `withDefault(true)`는 [WmCommandMenu](/ko/api/wmcommandmenu/)의 초기 선택 대상을 지정하고, `withDefault(false)`는 그 flag를 해제합니다. 첫 default 항목이 우선합니다. 없으면 root는 touch mode에서 무선택, non-touch mode에서 raw 첫 항목을 선택합니다. disabled 항목이나 separator도 default로 지정하여 모델에서 선택할 수 있지만, 활성화는 enabled, non-separator 항목만 가능합니다. 이 flag는 글꼴 굵기를 바꾸지 않습니다.
