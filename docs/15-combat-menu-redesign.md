# Combat menu redesign

**Status as of 2026-12-06:** design intake. The owner wants to rearrange the playable libGDX battle view and define how its assets, labels and panels respond to the mouse. This presentation increment comes before Calc. The owner’s sketches and specific hover rules are pending.

## Current baseline

Use the [playable guide](14-libgdx-combat.md) for launch commands and controls. Review the default 2v1 encounter and the denser 3v2 encounter (Ifrit, Saria, Astgenne versus two visually similar enemies at 60 and 120 HP). In 3v2, left-to-right party placement differs from speed order. Keep active unit, selected target, and the unit under the pointer distinguishable.

The current view scales a 1920 × 1080 stage with letterboxing. Full cards accept hits on transparent areas. Selecting a valid action and target enables confirmation. Cancel/Escape clears the pending choice. Playback shows ordered changes before advancing. Restart clears pending state. The owner especially values seeing a heal followed by a separate enemy hit. Small-window text readability remains open. The Swing editor and standalone animation demo are reference tools.

## Design intake

Attach a rough, numbered sketch of the busiest screen and, if available, one marked-up example of a hover or click. Record the sketch filename here when supplied. A photo or annotated screenshot is sufficient. Describe what the player sees first and where their eyes should go after an action. Use the owner’s wording for names and labels.

| Element | Decisions to fill from the sketch |
| --- | --- |
| Character art, HP/SP, status, active turn | Position and grouping; what stays visible with five cards; what the pointer can inspect. |
| Action controls and description | Resting text, hover preview, pointer exit, click selection, insufficient-SP feedback. |
| Target and confirmation | Valid hover region, visual difference between hover and selection, confirmation and cancel behaviour. |
| Action feedback, log, outcome | Where each event appears; what can be inspected during playback; final state and restart placement. |

The table lists open questions. Example interactions from chat become requirements only when the owner selects them. Record approved behaviour and any deliberate changes to existing controls here before implementing them. Preserve human authorship of visual and audio assets.

## Proposed delivery sequence

1. Review the sketch with the owner. Capture resting, hover, selected and playback states, including what happens when the pointer leaves a region.
2. Implement agreed placement in the libGDX presentation. Check shape proportions, labels, drawing bounds and hit regions in both encounters.
3. Implement agreed pointer behaviours. Hover and pointer exit are presentation-only; neither can execute an attack, spend SP, roll Ignite, or advance a turn. Preserve the controller’s single execution and ordered event playback.
4. Playtest a complete selection, cancellation, confirmation and restart. Target each of the two dummy cards independently; click a transparent part of an ally card for First Aid. Resize and check that the cursor still selects the intended unit and that action descriptions remain readable. Record actual window sizes and observations.
5. After the owner reviews the redesigned view, resume the [Iteration 4 backlog](08-first-iteration-backlog.md). Resolve blocked-hit and multi-hit Calc semantics before implementing the counter.
