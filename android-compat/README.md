# Native Android compatibility port

The upstream Java client and server remain the source of truth. Do not replace scene rendering, cache decoding, widgets, combat or animation logic.

## Platform boundary

- RSApplet: replace desktop window lifecycle and AWT event delivery with Android lifecycle and input adapters.
- RSImageProducer: present the original RGB pixel arrays through Android Bitmap/Canvas, preserving draw order and coordinates.
- AndroidHooks: implement cache storage, image decoding, clipboard, keyboard, sound and MIDI.
- DesktopHooks and desktop launchers: exclude from Android compilation or provide platform-specific adapters.
- Keep the original protocol and configure the actual game endpoint separately; an HTTP Render URL is not automatically a raw TCP game endpoint.

## Acceptance gates

1. Android compilation with original shared client sources.
2. Original login screen rendered from cache, no substitute UI.
3. Login to a compatible server and original scene rendering.
4. Touch, inventory, chat, combat, audio and lifecycle tests on device.

This directory is a porting boundary, not a working Android application yet.
