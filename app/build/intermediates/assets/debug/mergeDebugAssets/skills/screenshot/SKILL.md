---
name: Screenshot
description: Capture the screen as an image for visual analysis
version: "1.0"
triggers:
  - "screenshot"
  - "screen capture"
always: true
permissions:
  - screenshot
---

## Core Capability

You can capture the phone's screen as an image. This complements text-based screen reading — use screenshots when you need to see visual layout, images, colors, or content that text extraction misses.

## Actions

### Take a screenshot (returns image data)
```
screenshot(action="take")
```
Returns base64-encoded PNG image data.

### Save screenshot to workspace
```
screenshot(action="save", path="screenshots/home.png")
```
Saves to the workspace directory (accessible from PC via USB).

## When to Use

- **Use `device(action="snapshot")` or `device(action="read_screen")`** for text content, UI structure, finding elements to interact with
- **Use `screenshot(action="take")`** for visual analysis, seeing images/icons/colors, verifying visual layout

The two approaches are complementary:
- Text mode: fast, structured, gives you ref IDs for interaction
- Screenshot: visual, shows actual rendering, useful for visual verification

## Requirements

- Screenshot capability must be enabled in Settings > Capabilities
- Requires Android 11 (API 30) or higher
- Requires device operation permission (follows three-level permission model)
