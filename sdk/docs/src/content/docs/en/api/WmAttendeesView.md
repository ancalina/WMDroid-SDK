---
title: "WmAttendeesView"
slug: en/api/wmattendeesview
---
Read-only attendee roster. Groups appear in Organizer, Required, Optional order. Empty groups are omitted; names and addresses remain caller data. The view makes no provider calls.

```java
public WmAttendeesView(Context context, Typeface font, String language, int selection);
public WmAttendeesView(Context context, Typeface font, Typeface bold, String language, int selection);
```

`font` and `bold` must be non-null. The single-face constructor uses `font` for both roles. `language` uses WmStrings catalog resolution. `selection` is the shared ARGB theme color. Supply a bounded width and height. Call view methods on the UI thread.

## Entry

```java
public Entry(String key, String name, String address, Group group, Mark mark);
public final String key, name, address;
public final Group group;
public final Mark mark;
```

All arguments are required. `key` must be nonempty. Strings must not contain NUL; violations throw `IllegalArgumentException`. Empty names and addresses are allowed. Entry values are immutable.

| Group | Display group |
| --- | --- |
| `ORGANIZER` | Organizer |
| `REQUIRED` | Required attendees |
| `OPTIONAL` | Optional attendees |

`Mark.NONE`, `CHECK`, `CROSS`, and `QUESTION` select drawing symbols. These enums do not encode provider response integers; map provider values before construction.

Response symbols appear only when a non-organizer entry has a mark. When active, organizer rows use CHECK regardless of their supplied mark.

## setEntries / entries

```java
public void setEntries(Entry[] entries);
public Entry[] entries();
```

`setEntries` copies the array. Null arrays, null entries, or duplicate keys throw `IllegalArgumentException` before changing data. Rows retain input order within each group. Selection follows its key; if that key is absent, the first grouped entry is selected. The list retains its first visible position and pixel offset where possible.

`entries` returns an array copy in input order. Empty input displays None. Tapping or keyboard-selecting a row changes selection only. Editing, contact lookup, and invitations remain owner operations.

## Live appearance

```java
public void onWmRestyle(Typeface regular, Typeface bold, int selection, int tabColor);
public void onWmLanguageChanged(String language);
```

Shared `restyleTree` / `localizeTree` invoke these callbacks. Korean, Japanese, and Chinese catalog languages use `regular` for headings and names; other languages use `bold`. Addresses always use `regular`. Supplied faces are used without synthetic emboldening. Font changes recalculate row geometry; theme and language changes retain entry data and selection. Pass non-null regular and bold faces. Language changes also recalculate font geometry.

File-backed fonts with supported metrics use the recovered style-font scaling rule and retain text size in1/16-pixel units for cell-height calculation. Original Tahoma with the Korean catalog at the default logical192DPI profile projects text size23.1875 and row height66. Unknown font metrics keep SDK text size24. Group headings use SDK text size24, separately from the body style size. Supported file metrics use the recovered GDI internal-leading formula. Unknown/system faces estimate internal leading from cell height minus text size. Android end ellipsis remains an adaptation; native framebuffer equivalence is unverified.

## Resource pack

Optional PNG assets must be32×32 pixels:

- `calendar/participants/check.png`
- `calendar/participants/cross.png`
- `calendar/participants/question.png`

Missing or invalid images use Canvas vector symbols. Artwork reloads when shared restyling observes a new resource revision. Rows are virtualized; text shaping is cached per visible row until its data, width, font, language, or selection changes.
