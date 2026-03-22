---
name: Shell Commands
description: Execute restricted shell commands on the device for system information
version: "1.0"
triggers:
  - "shell"
  - "terminal"
  - "command"
always: true
permissions:
  - device_control
---

## Core Capability

You can execute safe, read-only shell commands on the Android device. This is useful for getting system information, checking processes, network status, etc.

## Allowed Commands

Only these commands are permitted (read-only, non-destructive):

| Category | Commands |
|----------|----------|
| Files | ls, cat, head, tail, wc |
| System | uname, uptime, date, whoami, id |
| Processes | ps, top |
| Storage | df, du, free |
| Network | ping, nslookup, ifconfig, ip |
| Android | getprop, dumpsys, pm, am, settings |
| Utils | echo, env, printenv |

## Examples

```
shell(command="getprop ro.product.model")     # Device model
shell(command="df -h")                         # Disk usage
shell(command="ps -A | grep wechat")           # Find WeChat process
shell(command="dumpsys battery")               # Battery info
shell(command="pm list packages -3")           # Third-party apps
shell(command="settings get system screen_brightness")  # Screen brightness
```

## Important

- Destructive commands (rm, chmod, kill, reboot, su) are blocked
- Commands timeout after 15 seconds
- Output is truncated at 10,000 characters
- Commands run in the workspace directory by default
- Requires device operation permission
