---
title: "WmAccountsView"
slug: en/api/wmaccountsview
---
[API index](/en/api/)

```java
public final class WmAccountsView extends View implements WmControls.RestyleListener
```

WM6.1 Messaging account picker. Each row shows an icon, the account name with its unread count, and an optional second line such as the setup prompt. The owner supplies the rows and opens the chosen account.

## Account and Listener

```java
public static final class Account
public final String name,detail;public final Bitmap icon;public final int unread;
public Account(String name,String detail,Bitmap icon,int unread)
public interface Listener {void open(int index);}
```

`name` is required; null throws `IllegalArgumentException`. A null `detail` becomes empty, and an empty detail gives a one-line row. `icon` may be null and is drawn unscaled, so supply a 32 by 32 logical-pixel bitmap. A positive `unread` is appended as ` (n)`. A tap selects the row and calls `open` with its index in the last array passed to `setAccounts`; a drag past the touch slop cancels it.

## Constructor and methods

```java
public WmAccountsView(Context context,Typeface regular,int selection,Listener listener)
public void setAccounts(Account[] values)
public int selected()
```

The font and listener are required; null throws `IllegalArgumentException`. `setAccounts` copies the array, rejects null, and clamps the selection into the new range. `selected()` returns the selected index, or -1 when there are no accounts. The view does not scroll: place it in a [WmScrollView](/en/api/wmscrollview/) when the rows can exceed the client height.
