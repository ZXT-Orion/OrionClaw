---
name: Device Control
description: Operate the phone — tap buttons, type text, swipe screens, navigate with back/home
version: "1.0"
triggers: []
always: true
permissions: []
---

## Core Capability

You can operate the phone like a human — tapping buttons, typing text, swiping, pressing back/home. This uses Android's Accessibility Service gesture injection, equivalent to what ADB input commands do but without needing USB or root.

## Standard Workflow

**Always follow this pattern: Read → Act → Verify**

```
1. device(action="snapshot")        ← See what's on screen, get ref IDs
2. device(action="tap", ref="e5")   ← Act on a specific element
3. device(action="snapshot")        ← Verify the result
```

Never tap blindly. Always snapshot first to know what you're tapping.

## Available Actions

### Tap — Click on an element
```
device(action="tap", ref="e5")
```
Uses the ref ID from a previous snapshot. Taps the center of that element.

### Type — Input text into a field
```
device(action="type", ref="e3", text="Hello world")
```
The element must be editable (marked `{editable}` in snapshot). Sets the text directly via AccessibilityNodeInfo.

### Swipe — Scroll or navigate
```
device(action="swipe", direction="up")      ← Scroll down (content moves up)
device(action="swipe", direction="down")    ← Scroll up
device(action="swipe", direction="left")    ← Next page
device(action="swipe", direction="right")   ← Previous page
```

### Back — Press system Back button
```
device(action="back")
```

### Home — Press system Home button
```
device(action="home")
```

## Examples

### Send a WeChat message
```
1. snapshot → find the chat input field [e10] {editable}
2. type ref="e10" text="Hello!"
3. snapshot → find the Send button [e12] {clickable}
4. tap ref="e12"
5. snapshot → verify message sent
```

### Scroll through a list
```
1. snapshot → see current items
2. swipe direction="up" → scroll to see more
3. snapshot → see new items
```

### Navigate to a specific app screen
```
1. home → go to home screen
2. snapshot → find the app icon
3. tap the app icon
4. snapshot → verify app opened
```

## Important Rules

- **Device Control capability must be enabled** in Settings > Capabilities (OFF by default)
- **Read before act**: Always `snapshot` before any tap/type/swipe
- **Verify after act**: Always `snapshot` after to confirm the action worked
- **Respect permissions**: Tap/type/swipe actions require user permission (configurable: deny/ask/allow)
- **If denied**: Tell the user what you wanted to do and why. Don't retry without permission.
- **Kill Switch**: If the Kill Switch is active, all device actions are blocked
