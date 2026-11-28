
# Eaglercraft 1.19.2 U0-pre-alpha Port — Work in Progress

<aside>
⚠️ **IMPORTANT: THIS PORT IS CURRENTLY BROKEN AND INCOMPLETE**
</aside>

This is an experimental port of Eaglercraft to version 1.19.2. The project is currently in an unstable development state and is not ready for release or normal use.

## Current Project Status

The port has several known issues:

- **Desktop Runtime:** The desktop runtime is able to launch, but the game has significant visual problems.
- **Corrupted Graphics:** Visuals and rendering are corrupted. Textures, graphics, or other visual elements may not display correctly.
- **Client Builds:** The JavaScript and WASM-GC clients currently cannot be built successfully.
- **Unfinished Port:** The project still needs debugging, fixes, and additional development before it can be considered functional.

This repository is being shared for development, debugging, and experimentation. It is not a finished or working Eaglercraft 1.19.2 release.

## Requirements

- Java 17 or greater.
- A Java IDE with Gradle support.

## Getting Started

Import the entire workspace folder into your IDE as a Gradle project. This should automatically configure the different projects used to build the common classes and individual runtimes.

**Note:** Although the project can launch the desktop runtime, the client build process is currently not working correctly.

## Intended Build Instructions

The following are the intended build procedures. They are documented for development purposes, but the builds have not been confirmed to work in the current state of this port.

### Compiling the JavaScript Client

Run the `MakeOfflineDownload` script in the `target_teavm_javascript` folder, or run the `makeMainOfflineDownload` Gradle task in your IDE.

This is intended to generate:
- `classes.js`
- `assets.epk`
- Offline downloads

The output should be placed in the `javascript` folder.

**Current status: The JavaScript client cannot currently be built successfully.**

### Compiling the WASM-GC Client

Run the `MakeWASMClientBundle` script in the `target_teavm_wasm_gc` folder, or run the `makeMainWasmClientBundle` Gradle task in your IDE.

This is intended to generate:
- `assets.epw`
- The WASM-GC offline download

The output should be placed in the `javascript_dist` folder.

The WASM-GC client uses a custom fork of TeaVM:

https://github.com/Eaglercraft-TeaVM-Fork/eagler-teavm

**Current status: The WASM-GC client build is also not currently working.**

### Running the Desktop Runtime

Run the `StartDesktopRuntime` script in the `target_lwjgl_desktop` folder, or run the `eaglercraftDebugRuntime` Gradle task in your IDE.

This launches the game using the JVM and an LWJGL3-based runtime.

**Current status:** The desktop runtime can launch, but the game's visuals are corrupted. Successful startup does not mean the port is fully functional.

The desktop runtime is intended for debugging and testing, not distribution to end users.

## Known Problems and Development Goals

The main goals for future development are:

1. Fix the corrupted graphics and rendering.
2. Investigate and fix the JavaScript client build failures.
3. Investigate and fix the WASM-GC client build failures.
4. Improve compatibility across the different runtimes.
5. Get the port into a stable and playable condition.

## Credits

The Gradle plugin was created by [cire3](https://github.com/cire3wastaken). Its source code is available at:

https://github.com/The-Resent-Team/open-source-projects

The WASM-GC client uses a custom TeaVM fork:

https://github.com/Eaglercraft-TeaVM-Fork/eagler-teavm

--- If you are gonna use this and manage to make it into a good port hit me on discord and include me in your credits

**Final Note:** This is an unfinished Eaglercraft 1.19.2 port. The desktop runtime currently launches, but graphics are corrupted, and the JavaScript and WASM-GC builds are not working. Contributions, debugging, and fixes are needed to make this port functional.


