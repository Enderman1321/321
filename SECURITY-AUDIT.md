# Source audit notes (static review, not a guarantee)

Scope: pattern scan of all 563 Java files, resource inventory, review of the native bridge.

## No findings
- No process execution (`Runtime.exec`, `ProcessBuilder`), no dynamic class loading or `defineClass`, no script engines.
- Reflection is used only to detect the optional Iris and Mod Menu mods.
- Network use is limited to: `api.mojang.com` (skin lookup by username), `lrclib.net` (lyrics) and the local Discord IPC pipe.
  The lyrics client's Windows trust-store fallback keeps hostname and certificate verification on.
- The Minecraft session is read only for the public username/UUID (display). No access-token reads.
- No webhooks, paste sites, credential/browser paths, keyloggers or hidden/obfuscated strings found.
- File writes stay under the Fabric config directory, plus a temp file for the media DLL.
- Binary-looking resources are real PNG/OGG/TTF files; `advances.bin` is a float table of font advance widths.

## Needs your attention
1. `src/main/resources/assets/visualsbyalatic/media/windows-x64/visuals-media.dll` is a prebuilt native binary
   (SHA-256 `524df4422cdd0adad6b9bd604eed6f38db969146e5edca8c0261ce44ce6a670b`).
   Its exports (`media_open/poll/close/command`) match `native/windows-media/media.cpp`, and it imports only
   kernel/COM/WinRT APIs (no sockets, WinHTTP, process creation or registry). A binary cannot be proven to match its
   source: rebuild it with `native\windows-media\build.cmd` and commit your own build, or remove it.
2. `gradle/wrapper/gradle-wrapper.jar` is a binary. The included CI runs Gradle's wrapper validation; you can also
   regenerate it with `gradle wrapper`.
3. **Licensing:** `META-INF/imported-visuals.txt` says part of the visuals (`imported/`, `Purchased*` classes, pets,
   `textures/imported`) were adapted from a purchased source archive, and `THIRD-PARTY-NOTICES.md` says those materials
   are not covered by the MIT notice. Do not publish them unless you have the right to redistribute them.
