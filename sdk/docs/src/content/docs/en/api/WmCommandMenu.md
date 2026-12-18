---
title: "WmCommandMenu"
slug: en/api/wmcommandmenu
---
[API](/en/api/)

Scrollable command popup anchored to a bottom command or Calendar toolbar item.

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

An anchor (bar or toolbar) and action are required; entries must not be empty. Invalid values throw `IllegalArgumentException`. The tree API delivers the enabled leaf's WmMenuItem.id. The flat API delivers the selected labels index. Flat selected is -1 or a valid index.

menu is the root; activeMenu is the current child; depth includes the root. Selecting a submenu retains the root and adds a child. `back()` returns true after closing one child, or false when only the root remains or the popup is closed. The owner closes the root after false.

A leaf selection dismisses before running action. dismiss removes the popup and calls onDismiss once. Detachment also cleans up and calls onDismiss. Do not reuse a closed instance. Construction, changes, and callbacks use the main thread. The current restyle hook stores font and selection and requests measurement. Use [WmControls.restyleTree(commandMenu, regular, bold, selection, tabColor)](/en/api/wmcontrols/#restyletree) to update existing rows.

The attached popup takes keyboard focus. Dismissal returns focus to the previous shown view when the popup still owns focus.
The first entry with `defaultCommand=true` is initially selected, in either input mode.
Without a default entry, touch-mode opening has no selection; non-touch opening selects the first array entry.
The flat `selected` argument controls the radio mark, not keyboard selection.
The default flag does not change font weight or enable a command. A default separator stores its index without a highlighted label.

Touch-down on a submenu opens its child. Touch-down again on the selected parent closes that child and all its descendants, then clears the parent selection. Touch-up does not reopen it.
Opening a different submenu replaces the previous child and initializes the new child by the same default-entry rule.
Without a default entry, a child opened by a command key selects the first array entry; a child opened by touch has no selection.
The initial selection is revealed after layout. Later layouts do not reset the selection or scroll position to the default entry.

| Unmodified key | Result |
| --- | --- |
| Up / Down | Wrap through entries; skip separators. Disabled entries remain selectable, with a highlight background and gray text. |
| Enter / Numpad Enter / DPAD Center | Open the selected submenu or execute an enabled leaf. Disabled entries do not execute. |
| Right | Open an enabled selected submenu; select its default entry, or its first array entry if none is marked. |
| Left / Escape | Close one child and retain the parent's selection. At the root, dismiss only on the first key-down; repeated key-downs do not dismiss. |

Navigation does not invoke the command callback. Modified navigation keys and keys sent to a disabled, detached, hidden, or dismissed popup do not run commands.
The key route covers single-column left-to-right menus. Right-to-left menus and multiple columns remain unsupported.

Printable character keys search the active menu, starting after its selected entry and wrapping.
The character after the first `&` in each raw label is the mnemonic. Comparison uses `Character.toUpperCase(char)`.
For example, `&Open` matches `o`; `&&Open` matches `&`; `Open` and a trailing `&` have no mnemonic. A later `&` is not searched.

One enabled match executes the leaf or opens its submenu with keyboard initialization.
Multiple enabled matches select the next match without executing or opening it. Repeated characters cycle through them.
Disabled matches do not count toward that total. If all matches are disabled, the whole popup closes without a command.
An unmatched printable character leaves the popup open.

Shift and Alt character keys are accepted; Alt is removed before Android character-map lookup. Ctrl and Meta character combinations are ignored.
The same popup consumes the corresponding key-up, including after dismissal or modifier release, if the event is still delivered to that instance.
`ACTION_MULTIPLE` with `KEYCODE_UNKNOWN` accepts printable UTF-16 characters without Ctrl, Alt, or Meta. Processing stops when the popup closes.

Command captions remove unescaped `&`; `&&` displays one literal `&`.
An exposed QWERTY hardware keyboard shows a mnemonic underline. Android configuration must report `KEYBOARD_QWERTY` and `HARDKEYBOARDHIDDEN_NO`; software keyboards do not enable it.
The last unescaped `&` determines the underline; a trailing marker has no visible target. This display rule does not change the first-marker input search above.
When the underline is hidden, a closed `(&...)` group is removed. `Open(&X)` displays `Open`; spaces outside the group remain. An unclosed group retains `(` and removes its `&`.
Existing root and child captions update on keyboard configuration changes. Width and accessibility use the displayed caption; checked accessibility suffixes remain.

The underline uses Android character advances, baseline+1, and a 2-logical-pixel border in the SDK's 192-DPI model. Ellipsized targets are not underlined.
The first TAB before NUL separates the body from a shortcut caption. `&Open\t&Ctrl+O` displays two columns, each with its own mnemonic underline. Each menu level aligns all shortcut captions to one column; disabled rows contribute to the maximum widths.
Only the body ellipsizes, using three ASCII periods (`...`) aligned to the body viewport's right edge. Narrow viewports can clip the periods or the shortcut caption. Accessibility retains both captions and the checked suffix. Shortcut text does not register an accelerator key.
Font and keyboard configuration changes recompute the columns. Caption parsing, fitting, and shaping occur outside drawing. Repeated draws reuse prepared lines; layout, font, configuration, and text-color changes refresh them.

Widths use logical pixels with the SDK's 192-DPI model: text inset30, arrow allowance14, original ROM scrollbar allowance26, border2. Let B and S be the ceiling of the maximum displayed body and shortcut widths. Client width is `min(446, B+54+(S>0 ? S+5 : 0))`; menuWidth includes another4 for the frame. Shortcut x is `clientWidth-S-24`.
An empty shortcut without a nonempty shortcut in that menu keeps the body visible. Additional TABs in the shortcut display and measure as spaces. Native measurement and long-buffer behavior for those TABs are not reproduced.

Prefix fitting preserves code points, not complete grapheme clusters. Negative body space is clamped to zero; the native fallback's sign-bit mask is not reproduced. Command row height is `floor(4*CY/3)+1`, where CY is the ceiling of the primary Android font's descent minus ascent. Body and shortcut text start at row top+1; the submenu arrow uses `floor((height-14)/2)-1`. Restyling updates row heights and menu bounds. Android CY substitutes for native GDI font-cache metrics; native pixel matching remains unverified. GDI font overhang and NLS drawing are not reproduced.
WinCE NLS case mapping, the first-character menu flag, and owner `WM_MENUCHAR` callbacks are not reproduced.

## Calendar toolbar placement

The toolbar constructor accepts `YEAR_PICKER`, `MONTH_PICKER`, or `WEEK_PICKER`; other commands throw `IllegalArgumentException`.
Use a currently visible toolbar item. Add the popup to the same enclosing [WmWindow.popupLayer()](/en/api/wmwindow/) as the header. The owner must dismiss it before removing the header.

The anchor is the item's right edge+4 and the toolbar's bottom−2, mapped through the logical view tree.
The popup right-aligns to that point. Its height is limited by the whole window, not the space below the toolbar. Overflow shifts the popup left or upward to fit the window.
Viewport scaling applies once after placement. The bottom-command constructors retain their client-area placement.

This constructor uses flat index callbacks and the same dismissal, keyboard, row, and restyle rules above.
Native pixel matching and runtime WinCE work-area changes remain unverified.
