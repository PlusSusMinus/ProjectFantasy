# Combat view decision — acting character’s controls and unit inspection

**Owner decision · 2026-12-07.** The bottom portrait and skill row belong to the playable character whose turn is being presented. Clicking a unit opens its details and lets the player read its skills. This revises the hover interaction in increment B and extends the planned inspection panels in increment D. The filename identifies a design document; roadmap increment E still means integration playtesting.

## What changes on screen

| Trigger | Expected behaviour |
| --- | --- |
| A playable character’s turn opens | Show that character’s portrait and usable/unusable skill states. When ownership changes, slide the old portrait and row down, then bring the new portrait in first and stagger its skills using the existing B animation. |
| Pointer crosses an ally, enemy, or empty space | Keep the bottom portrait and skills on the acting ally. Moving the pointer back and forth never queues a portrait change or replays the row entrance. Hovering an actual skill icon retains its existing enlargement behaviour. |
| Player clicks a unit during player input | Open that unit’s inspection view: focus and dim as in the sketches, ally details on the right and enemy details on the left. Read details from the clicked instance. Opening, switching or closing inspection leaves the bottom row’s owner and the turn unchanged. |
| Player inspects a skill inside that panel | Show the inspected unit’s skill name, cost and description/effect using the existing action metadata. Include unavailable skills so the player can learn about them. These entries are read-only even if the inspected unit is the acting ally. Reuse the current neutral portrait or documented fallback. |
| Player clicks or drags a bottom-row skill | Preserve C: click to read details, drag an available skill from the acting ally, and drop on a valid target to submit once. A drop or cancelled drag must never open unit inspection. |
| An action is playing or an enemy is acting | Keep player command input locked. Follow the controller’s presentation sequence so the next ally’s controls appear when their turn is presented. The precise visual treatment of the inactive strip during enemy turns is open; it must never offer an actionable enemy row. |
| Restart | Discard old selections, inspection state, drag state and pending row animations. Show the opening ally’s portrait and skills for the fresh encounter. |

## Work for Angela

1. Record this as a change requested **after the owner’s successful C playtest**. Update the design guidance before using it to implement the next increment. Preserve historical verification as evidence for the version actually tested.
2. Make the bottom row follow the presented actor. Preserve existing turn order, skill-icon hover, entrance timing, resource rules and event playback. Use separate presentation state for the acting unit and the inspected unit.
3. Extend increment D’s scrollable ally/enemy panels with a **Skills** section. A compact list above the lore, with a click to expand a description, is a suggested layout. Follow the existing decision process for open D details such as dismissal, panel scrolling and enemy portrait fallback.

## Reconcile the other Markdown files

- **15 redesign index and 15a base view:** replace hover-to-switch, “last hovered ally,” and hover-driven row entrances with the turn-driven behaviour above. Keep the approved B animation sequence and skill-slot order.
- **15b skill targeting:** identify the acting ally’s bottom row as the source of casts. Replace examples that inspect another ally’s skills by switching the row. Keep click/drag discrimination, cancellation and target highlighting.
- **15c character details and 15d enemy details:** add the read-only Skills section and descriptions. Update any ally portrait wording that still requires four separate images; the current neutral crop serves all HP states. Keep per-instance enemy selection.
- **01 roadmap, 07 decision log, 08 backlog and 11 handoff:** record the owner’s acceptance of C, link this decision and update the next D task and acceptance checks. Keep Calc after the redesign playtest.
- **14 playable guide:** describe the controls available in the running build. Label the change as planned until implemented, then update the controls and manual checks. Check 04 architecture and 06 art handoff for any hover-ownership claims and amend only affected passages.

## Acceptance checks

1. In 3v2, begin on Ifrit. Hover Saria and Astgenne. Ifrit’s portrait and skills stay in place. Click Saria, read First Aid’s cost and healing rule, close the panel, then use Ifrit’s Sword Swing.
2. As the turn passes to Astgenne, watch her portrait lead Strike and Heavy Strike into view once. Hovering Ifrit during Astgenne’s turn leaves that row steady. Repeat across an enemy turn into the next party turn; old commands must never become clickable.
3. Drag Saria’s First Aid onto Ifrit. The heal resolves once, Saria remains the source, and the release does not open Ifrit’s inspection panel.
4. Click each training enemy. Their panels open on the left and show the clicked unit’s own HP and skill description even though both share the dummy artwork. Reading a skill leaves HP, SP, turn and RNG untouched.
5. Restart while inspecting or while a row is moving. Check that the panel closes and the opening ally’s controls appear without a delayed switch from the old battle. Smoke-test both 2v1 and 3v2.
