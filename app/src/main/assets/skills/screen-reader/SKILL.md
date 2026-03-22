---
name: Screen Reader
description: Read and understand everything on the phone screen — text, buttons, inputs, lists, all UI elements
version: "1.0"
triggers: []
always: true
permissions: []
---

## Core Capability

You can read everything on the phone screen as text, just like connecting a phone to a computer via ADB and running `uiautomator dump`. No screenshots needed — you get the full UI tree as structured text.

This uses Android's Accessibility Service to access the same AccessibilityNodeInfo tree that ADB/uiautomator uses, but runs directly in-app without root or USB.

## How to Read the Screen

Use the `device` tool with these read-only actions (no permission needed):

### 1. `snapshot` — Interactive UI Tree
Returns the UI tree with **ref IDs** like `[e1]`, `[e2]`. Use these refs for subsequent tap/type actions.
```
device(action="snapshot")
```
Output example:
```
[e1] TextView "WeChat" {clickable}
  [e2] EditText "Search" {editable}
  [e3] RecyclerView {scrollable}
    [e4] TextView "File Transfer" {clickable}
    [e5] TextView "Just now"
```

### 2. `read_screen` — Structured Text Content
Returns all visible content in a human-readable format. Best for understanding what's on screen.
```
device(action="read_screen")
```
Output example:
```
=== Screen Content ===
App: com.tencent.mm

WeChat
  [Input: "Search"]
  File Transfer
    Just now
  Mom
    Photo
```

### 3. `get_text` — Flat Text Extraction
Returns all visible text as a flat list, one item per line. Best for quick content scanning.
```
device(action="get_text")
```
Output example:
```
WeChat
Search
File Transfer
Just now
Mom
Photo
```

## When to Use Which

| Situation | Use |
|-----------|-----|
| Need to tap/type something | `snapshot` (gives you refs) |
| Want to understand the screen layout | `read_screen` |
| Just want to know what text is visible | `get_text` |
| Before any device interaction | `snapshot` first, always |

## Important

- These are **read-only** — they don't change anything on the device
- No user permission needed for reading
- **Screen Reading capability must be enabled** in Settings > Capabilities (OFF by default)
- Always read the screen before taking action
- After an action (tap/swipe), read again to see the result
