# Battle layout mockup

## Purpose and scope

A separate Java 17 Swing layout planning tool, not a playable graphical battle.
All displayed names, HP, SP, round, effects and log messages are fixed SAMPLE data.
No combat classes are imported, no action executes, and the console entry point is
unchanged. All visual guides are white rectangles with coloured borders and role
labels drawn directly in Java. No artwork, PNGs, audio or external framework is used.
No gameplay backlog item is completed by this tool.

## Launch

From PowerShell in `C:\Users\Public\myGames\ProjectFantasy`:

```powershell
.\mvnw.cmd clean verify
java -cp target/classes org.example.presentation.mockup.LayoutMockupMain
```

With JAVA_HOME set but Java absent from PATH:

```powershell
& "$env:JAVA_HOME\bin\java.exe" -cp target/classes org.example.presentation.mockup.LayoutMockupMain
```

In IntelliJ, reload the Maven project with JDK 17, open
`src/main/java/org/example/presentation/mockup/LayoutMockupMain.java`, and run its
main method. Continue using `org.example.Main` for the playable console prototype.
The window initially fits the desktop work area. Swing construction and updates
run on the event-dispatch thread. Closing it disposes the mockup window.

## Controls

Select an artwork guide and edit its top-left corner in reference-layout units.
**X — from left** increases rightward. **Y — from top** increases downward.
Increasing Width extends the right edge with X fixed. Increasing Height extends
the bottom edge with Y fixed. The origin is the top-left corner of the canvas.
The inspector, window borders and letterboxing lie outside these coordinates.
Version 1 files use this same origin and axis direction.
Commit typed values with Enter. Bounds are constrained: width/height are positive,
position and dimensions keep the complete rectangle inside the reference canvas.
To move farther right, first reduce width if necessary (and similarly for height).
Edits repaint immediately. Resize the window or move the split-pane divider to
change preview space without changing stored dimensions. The inspector scrolls
vertically when space is limited. The supported minimum outer window is
800 × 480 Java UI units, capped to the usable desktop if it is smaller.
Startup fits the decorated window inside the monitor work area. The inspector
reserves space for its widest control and a scrollbar. You can widen it with
the divider. Resizing normally gives the change in width to the preview.

Reset restores all artwork guides. The toggle hides dimension labels and layout
guides, retaining role labels and coloured borders. The selected rectangle has a
thicker border. Combat-art overlaps are intentionally allowed so artists can explore crowded
layouts; reset returns to a separated arrangement. Very tiny rectangles necessarily
make their labels tiny; the inspector still exposes their exact dimensions.
Edits persist only when explicitly saved using Save layout. Combat UI panels are fixed guides,
not interactive gameplay buttons. Only artwork rectangles are adjustable here.

## Sizing vocabulary

- Reference layout: provisional 1920 x 1080 reference pixels, with positions measured
  from the top-left. Combat art starts at 280 x 320, portrait at 128 x 128, skill
  icons at 64 x 64. These are experiments, not production asset specifications.
- Preview: proportional fit using the smaller available width/height scale.
  Letterboxing fills unused space. The footer reports scale and the resulting
  canvas dimensions in Java UI coordinates, not physical monitor pixels. OS display
  scaling can change their relationship to the physical display.
- Source artwork: resolution remains undecided. A reference rectangle is neither
  an instruction to export at that size nor a chosen art style. The alternative
  sizes in the art-handoff document remain proposals.

## Artist review

Compare character silhouettes' intended occupied space against name/HP/SP panels,
selected portrait, four action spaces, description/target feedback and combat log.
Character-art bounds are separate from those UI panels. The two extra action
spaces are explicitly layout-only and do not promise implemented abilities.
Save useful reference coordinates and dimensions before closing, then discuss
anchors, readable scale, weapon/effect overhang and occlusion with the team before
producing human-made assets.

Still undecided: pixel art versus illustrated art, perspective, source/export
resolution, ground anchors, animation method, minimum playable game window and eventual
maximum visible allies/enemies/summons. Two allies and one enemy are only this
experiment's arrangement, not a final party limit.

## Save/load format and controls

The inspector now uses a compact height-constrained selector, a full selected-name
and dimensions summary, X/Y/width/height controls, reset, Save/Load, guide toggle,
and wrapped notes. It scrolls when necessary. Small rectangles show short IDs;
detailed dimensions appear only when guides are enabled and space permits. The
inspector always shows exact selected dimensions.

Save layout opens a file chooser. Choose a filename such as `battle-layout.txt`;
existing files require overwrite confirmation. Load layout reads the chosen file,
validates every entry, then applies all rectangles together. Cancellation and any
failed load leave the model unchanged. Reset restores built-in defaults without
writing files. Closing does not save automatically.

The UTF-8 text file begins with `PROJECT_FANTASY_LAYOUT 1`, followed by exactly one
row per stable ID: `ID,x,y,width,height`. IDs are A, B, C (combat art), P (portrait),
and I1 through I4 (icons). No comments or extra fields are accepted. Unsupported
versions, malformed rows, invalid integers, duplicate/missing/unknown IDs and bad
bounds are rejected. Names, colours, combat/sample data and the fixed UI are not
saved. This is not a complete UI theme or final artwork specification.

The four action slots have equal calculated widths and fixed gaps of 16 reference
units. The 1190-unit panel reserves 210 units on the left and 20 on the right.
Each slot is therefore (1190 − 210 − 20 − 3 × 16) / 4 = 228 units wide. Icons are bounded
inside their respective columns above the labels, and the portrait has a separate
reserved region. Numeric limits reflect those regions; older experimental files
with icons outside them are rejected. Combat-art guides retain canvas-wide bounds.

## Verification and remaining review

Fresh `.\mvnw.cmd clean verify` on 2026-11-19 passed all 47 tests with zero failures, errors or skips, preserving combat coverage. Tests cover file
round-trip, malformed input, version/ID/bounds rejection, failed-load atomicity,
reset without file modification, and slot/icon containment.
Historically, the app was launched, but desktop inspection failed twice because the Computer Use
native pipe was unavailable. Compact control appearance, window resizing, guide
visibility, and file-dialog interactions remain visually unverified.

### Earlier desktop acceptance attempt (2026-11-22)

Angela's desktop availability check returned “Computer Use native pipe is
unavailable” (OS error 2) before it could list windows. The mockup was not
launched in this review. Each status below applies to direct interaction with
the current mockup. No new user observations were supplied.

| Check | Desktop result | How to verify |
| --- | --- | --- |
| Wide and narrow resizing | Not verified | Record both window sizes and the preview scale shown in the footer. Check proportional fit and letterboxing. The selected rectangle must retain its reference values. |
| Inspector readability | Not verified | At both sizes, open the selector, read the full selected name and dimensions, and scroll to the wrapped notes. All controls should be reachable. |
| Fourth-slot containment | Not verified | At both sizes, check that the four icons and labels fit between the portrait and the right edge of the selected-character panel. |
| Rectangle edits and bounds | Not verified | Edit X, Y, width and height, pressing Enter for typed values. Check the preview immediately. Try moving combat art past the canvas edge and an icon past its slot. Both must stay within bounds. |
| Save → edit → load | Not verified | Give a guide distinctive coordinates and save to a new file. Change its coordinates, then load the file and compare all four fields and the preview. |
| Cancel Save | Not verified | With an unsaved edit, open Save and cancel. The edit should remain and the saved file should retain its contents. |
| Cancel Load | Not verified | Open Load, select the saved file and cancel. The unsaved edit should remain visible. |
| Reject an invalid file | Not verified | In a copy of the saved file, change the header version from 1 to 2. Load the copy. Check for an error, then compare the preview and guide values with their pre-load state. |
| Reset preserves the saved file | Not verified | Reset and check default bounds. Reload the original save and confirm the distinctive coordinates return. |
| Guide toggle | Not verified | Toggle off and on. Check the dimension text on a large guide and the canvas guide lines disappear and return. Short IDs should stay visible. |

### Startup inspector fix and remaining desktop checks (2026-11-22)

**User report before the fix.** The startup inspector clipped the selector arrow,
numeric controls and other content. Dragging the divider left revealed them.
The user reported successful rectangle movement and resizing, cancellation,
reset, file handling and guide toggling. Individual edge cases in the earlier
checklist were not reported separately.

**Automated result.** The revised inspector tracks the viewport width, stacks the
file buttons and places the divider once using the measured controls and laid-out
split pane. The Maven Wrapper build passed 48 tests. The new component test
checks startup geometry, the minimum inspector width with vertical scrolling,
wrapped text height and unchanged rectangle bounds. The user subsequently verified
the startup clipping fix on desktop: controls and formatting are visible as intended.
This confirms startup visibility only. The other detailed checks below retain their
previous evidence status.

1. Launch a fresh window. Before touching the divider, check the whole frame fits
   above the taskbar and the dropdown arrow, field values and spinner arrows are visible.
2. Open the dropdown, select a guide and edit its four fields. Increase Width and
   Height and check that the top-left corner stays fixed. Save to a new layout file.
3. Widen the inspector, maximize and restore. Check the controls remain readable,
   the preview fits proportionally and the divider keeps the chosen width when space permits.
4. Narrow the window to its minimum. Scroll vertically to Reset, Save, Load, the
   guide toggle and the final help text. Check every control fits horizontally.
5. Save again under a second name. Compare the two files' rectangle rows and confirm
   they match after resizing and moving the divider.

