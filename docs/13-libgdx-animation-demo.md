# Desktop animation study

This experiment uses fixed sample data for Ifrit, Saria and Training Enemy. Use it
to judge geometric motion, label readability and desktop setup as a standalone study alongside
the chosen libGDX playable client. All shapes are drawn in code. Text uses the
framework's bundled default font. Production visual and audio assets remain human-made.

## Launch from PowerShell

From the Project Fantasy root with JDK 17, run:

```powershell
.\mvnw.cmd -f animation-demo/pom.xml compile exec:java
```

Focus the window titled **Animation prototype — sample data**. These keys work at
every window size, including while the panel is hidden.

| Key | Motion |
| --- | --- |
| I | Toggle looping idle bob. Idle starts enabled. |
| A | Ifrit lunges toward the enemy and returns to her starting X. |
| H | Training Enemy recoils and settles. |
| D | Saria's coloured border thickens and returns to its resting width. |
| B | Ease the enemy sample bar down by 25 points. Reset to refill it. |
| M | Slide the action panel out or back in. |
| R | Immediately restore the initial pose, full enemy bar, open panel and idle phase. |
| Esc or window close | Exit and release the font, sprite batch and shape renderer. |

One finite motion runs at a time. Extra motion inputs during that interval are
discarded. Idle can be toggled independently. Each rendered frame advances the
current motion by elapsed seconds. Tune durations in `DemoMotion.Cue` and idle
period in `DemoMotion.IDLE_PERIOD`. Offsets are evaluated from the resting pose
on every frame. Reset has no timers or pending callbacks to cancel.

## Launch from IntelliJ

1. In the Maven tool window choose **Add Maven Projects** and select
   `animation-demo/pom.xml`. Alternatively, open that POM as a separate project.
2. Select JDK 17 for the project/module SDK and Maven runner. Reload Maven and
   allow the dependency import to finish.
3. Open `org.example.animation.AnimationDemoMain` in the demo source tree and run
   its `main` method. For an Application run configuration select the
   `fantasy-animation-demo` module classpath. No assets directory or working-directory
   override is required.

## Build and runtime

The demo has an independent POM and uses the repository's Maven Wrapper.
The original project still builds from the root POM. Run both checks from the root:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd -f animation-demo/pom.xml clean verify
```

| Demo dependency | Purpose |
| --- | --- |
| `com.badlogicgames.gdx:gdx:1.14.2` | Application lifecycle, keyboard input, shapes, text and fit viewport |
| `com.badlogicgames.gdx:gdx-backend-lwjgl3:1.14.2` | Desktop window, input and OpenGL context via LWJGL3 |
| `com.badlogicgames.gdx:gdx-platform:1.14.2:natives-desktop` | libGDX native desktop libraries at runtime |
| `org.junit.jupiter:junit-jupiter:5.11.4` (test) | Window-free motion tests |

Versions are pinned in the demo POM. The desktop backend brings its matching LWJGL
libraries and natives transitively. First use requires network access to Maven
Central for uncached dependencies and plugins. The desktop requires a working
OpenGL driver. The packaged jar is a thin jar. Run via Maven or the IntelliJ
module classpath. The launch instructions target Windows. Audio is disabled.

The demo follows the official core-plus-desktop setup and uses a centered
`FitViewport` to preserve the 1920 × 1080 canvas with letterboxing. Sources:
[libGDX release](https://libgdx.com/dev/versions/),
[official setup](https://libgdx.com/wiki/start/project-generation) and
[viewport guide](https://libgdx.com/wiki/graphics/viewports).

## Review checklist

Automated verification on 2026-11-29 passed 58 root tests and 4 demo tests.
The latter cover elapsed-time partitioning, repeated attacks, input during an
active motion, HP and panel endpoints, and reset during each cue. The user also
manually tested controls, animations, reset, resizing and shutdown. They reported
smooth movement on their machine. No frame-rate measurements were taken.
The subsequent playable increment is documented in the [combat guide](14-libgdx-combat.md).

1. Watch idle, toggle it off and tap A repeatedly. Look for a readable lunge,
   a smooth return and the same resting position each time. Try H and D separately.
2. Press B several times, allowing each transition to finish. Compare the number
   with the bar. Press M twice across two transitions and check the panel endpoints.
3. Reset during a lunge, a bar change and a panel slide. Wait a moment each time.
   The initial bar and panel should persist. Only idle should resume.
4. Resize wide and tall. Assess letterboxing, label size and keyboard response.
   Close with Escape, relaunch, then close with the window button. Check both
   launches return control to the terminal or IDE.
5. When repeating the study, judge motion pacing and input response on the
   target desktop alongside readability and the cost of native dependencies and
   packaging. Frame timing and performance have not been benchmarked.
