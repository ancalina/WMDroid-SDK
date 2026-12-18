---
title: "WmMenuItem"
slug: en/api/wmmenuitem
---
[API](/en/api/)

Immutable data for commands, checks, separators, and submenus.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmMenuItem.java`

## Declaration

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

command and checked use caller-assigned IDs delivered to the selection callback. label is required. A submenu needs at least one non-null child. Invalid values throw `IllegalArgumentException`.

Construction copies children; children() returns another copied array. `withEnabled()` and `withDefault()` return new immutable items, changing only the named flag and preserving all other fields and children. The original item remains unchanged. A separator is disabled with an empty label and id=0. A submenu also uses id=0.

All factories set `defaultCommand=false`. `withDefault(true)` marks an item for initial selection in [WmCommandMenu](/en/api/wmcommandmenu/); `withDefault(false)` clears that flag. The first default item takes priority. Without one, the root opens with no selection in touch mode or selects the raw first item outside touch mode. A disabled item or separator can be marked default and selected in the model; activation still requires an enabled, non-separator item. The flag does not change the font weight.
