# Auto Clicker

A small, client-side Minecraft autoclicker.

## Features

- Press a hotkey to toggle autoclicking on/off.
- The hotkey is a normal Minecraft key bind: **Options → Controls → Key Binds → Auto Clicker**.
- Choose whether the autoclicker emulates the **left** or **right** mouse button.
- Settings are saved to `config/autoclicker.json` and survive a restart.
- Toggling shows a short action-bar message.

## Commands

Client-side command, works in singleplayer and on servers:

| Command | Description |
| --- | --- |
| `/ac` | Show the current button, speed and state. |
| `/ac button` | Show the currently selected mouse button. |
| `/ac button left` | Autoclick with the left mouse button. |
| `/ac button right` | Autoclick with the right mouse button. |
| `/ac speed` | Show the current speed. |
| `/ac speed <1-500>` | Set the speed in clicks per second. |

## Building

```bash
./gradlew build
```

The mod jar is written to `build/libs/autoclicker-1.0.0.jar`.

## Running in a development environment

```bash
./gradlew runClient
```

## Notes

- The mod is client-side only. It can be installed on the client without being
  installed on the server.
- Autoclicking pauses while a GUI is open and stops when you leave the world.
- The default toggle key is `R`.
