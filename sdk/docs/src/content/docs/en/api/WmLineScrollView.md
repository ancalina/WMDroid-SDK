---
title: "WmLineScrollView"
slug: en/api/wmlinescrollview
---
[API](/en/api/)

```java
public class WmLineScrollView extends ScrollView
```

ScrollView that follows the [WmRetro](/en/api/wmretro/) line policy. [WmScrollView](/en/api/wmscrollview/) uses it internally.

`sdk/src/main/java/me/ancal/wmdroid/sdk/WmLineScrollView.java`

## Behavior

With `WmRetro.lineScroll()` true:

- A drag moves the content to row tops. If the single child is a vertical `LinearLayout` with more than one child, rows are its visible children. Otherwise rows are `lineStep()` pixels apart.
- Release stops without a fling.
- Key scrolling jumps without animation.

With the policy false, it behaves as a plain ScrollView. The policy is read at each touch DOWN and key event.

## lineStep

```java
protected int lineStep();
```

Row height for content that is not a vertical list. Default `WmControls.ROW_HEIGHT` (44 logical pixels). Override for font-derived rows.
