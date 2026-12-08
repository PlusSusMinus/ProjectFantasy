# Human-made art and audio handoff

## Mandatory project policy

All game visual and audio assets are created by the project owner and human artist/audio collaborators. Do not use AI-generated or AI-edited sprites, portraits, backgrounds, icons, VFX artwork, music, or sounds.

The playable client includes the supplied static Ifrit, Saria, Astgenne and dummy sketches. Replace an export under `gdx-battle/src/main/resources/art/characters/` and rebuild to change its artwork. The filenames are `ifrit_idle.png`, `saria_idle.png`, `astgenne_idle.png` and `dummy_idle.png`. Both training enemies share the dummy.

Each entry in the desktop client's `CharacterArtwork` enum pairs a stable combat content ID with its export and display scale. A scale of 1 fits the available area. Use a smaller positive fraction to reduce one sprite around its foot anchor. The current sketches all use 1. Their 648 × 498 canvases share a baseline at stage Y = 603.

## Neutral face portraits for the acting ally

Manually crop each ally’s human-made idle artwork to **384 × 288 pixels (4:3 landscape)**. Place one optional PNG per ally in `gdx-battle/src/main/resources/art/portraits/`. Use the filenames `ifrit_face.png`, `saria_face.png` and `astgenne_face.png`. Rebuild or relaunch with the Maven command in the [playable guide](14-libgdx-combat.md) after adding exports.

On the 1950 × 1000 reference stage, the resting frame starts at **(60, 16)** and measures **188 × 138**. Inside its 3-unit border, the drawable area starts at **(63, 19)** and measures **182 × 132**. The full 4:3 export fits at **(66, 19), 176 × 132**, with 3 units to spare on each side inside the border. The client preserves transparent margins and centres the image at its original proportions.

The same neutral crop serves all four HP states in the acting strip and in the inspected ally’s panel. If an ally’s PNG is missing, the preview shows their name and current HP expression in a labelled placeholder.

## Astgenne in the three-versus-two encounter

Use one **648 × 498 px transparent RGBA PNG**, facing screen-right toward the enemies. Place the planted feet around the horizontal midpoint at the bottom of the canvas. Keep the bow, hair and clothing fully inside the frame. The loader skips fully transparent bottom rows and preserves the artist's horizontal framing.

On the provisional 1950 × 1000 reference stage (origin at bottom left), Astgenne occupies the third ally card at **(672, 595), 304 × 265**. The drawable area runs from **(680, 603) to (968, 852)**, or **288 × 249**. Its bottom-centre anchor is **(824, 603)**. The recommended export provides 2.25 source pixels per reference unit when fitted to that width. The supplied sketch has six transparent bottom rows, so its fitted region measures about **288 × 219** at scale 1. The full card receives clicks, including through the clear margins.

Runtime path: `gdx-battle/src/main/resources/art/characters/astgenne_idle.png`. Keep any editable master separately under `assets-source/characters/astgenne/`.

## Static Ifrit demo for the playable libGDX client

These are provisional specifications for one human-drawn resting pose. The measurements come from the playable client's Scene2D card on its 1950 × 1000 FitViewport. Coordinates below start at the bottom left and increase upward.

| Item | Demo specification |
| --- | --- |
| Resting target card | Lower left (125, 595), width 340, height 265. The full rectangle accepts target selection. |
| PNG display bounds | An 8-unit inset on every side gives lower left (133, 603), width 324, height 249. The top right is (457, 852). |
| Export | One transparent RGBA PNG, **648 × 498 px** recommended. This supplies two source pixels per reference unit. At the launcher's 1440 × 810 window cap the art area is about 239 × 184 display pixels. |
| Fit and anchor | Skip fully transparent bottom rows, uniformly fit the remaining region inside 324 × 249, and align its bottom centre to stage point **(295, 603)**. Narrow exports leave space at the sides, wide exports leave space above. |
| Pose and padding | Face screen-right toward Training Enemy. Centre the planted stance around the canvas midpoint. Keep the top and side margins needed for the full silhouette and equipment. These margins are preserved. |
| Runtime export | `gdx-battle/src/main/resources/art/characters/ifrit_idle.png` (case-sensitive). |
| Editable master | Keep the artist's layered working file in `assets-source/characters/ifrit/`, for example `ifrit_idle.kra` for a Krita master. Deliver the flattened PNG separately. |

Use the [playable-client review steps](14-libgdx-combat.md#review-the-static-ifrit-image) to check the export at desktop scale.

## Choose the visual baseline before bulk production

The source outlines describe a Pokemon-like battle presentation but do not choose pixel art or illustrated 2D. The two columns below are alternatives. Dimensions are **width x height in pixels**, and are proposed starting sizes, not final requirements.

| Asset | Pixel-art option | Illustrated 2D option |
| --- | --- | --- |
| Reference game canvas | 640 x 360 | 1920 x 1080 |
| Standard combatant frame | 96 x 96 | 512 x 512 |
| Large enemy/boss frame, later | 192 x 192 | 1024 x 1024 |
| Portrait | 128 x 128 | 512 x 512 |
| Skill/item icon | 32 x 32 | 128 x 128 |
| Condition icon | 16 x 16 or 24 x 24 | 64 x 64 |
| Static battle background | 640 x 360 | 1920 x 1080 |
| Full-screen illustration, later | 640 x 360 | 1920 x 1080 export |

Frame size is the transparent canvas, not the visible body's height. Preserve consistent character scale and a shared ground anchor. Wide weapons/effects may require a larger frame or separate effect asset.

For pixel art, use consistent native pixel density, nearest-neighbour sampling, and integer scaling. A 640 x 360 canvas scales exactly to 1280 x 720 and 1920 x 1080. Other window shapes may need letterboxing or an explicit layout policy.

For illustrated art, select export sizes using maximum intended on-screen size and zoom. Keep editable masters at a useful higher resolution; large exports for every frame increase memory use. These dimensions do not select a graphics engine.

## Original first artist brief (completed for the demo)

Create only a rough Ifrit pose, a rough Saria pose, and optionally a rough generic enemy before commissioning finished animation. First test them alongside health/SP displays, commands, tooltips, and the combat log.

Agree on:

- Maximum intended visible allies/enemies, including later summons.
- Front, side, or rear-facing views; whether separate ally/enemy views are needed.
- Ground anchor/pivot and expected occupied body area.
- Whether asymmetric weapons/clothing permit mirroring.
- Smallest supported display/window and readable UI scale.
- Static sprites versus frame animation or skeletal animation.

The default encounter has two allies and one enemy. The optional libGDX encounter has three allies and two enemies. Both layouts use the supplied human-made sketches. Final party limits remain open.

## Delivery conventions

- Store editable human-made masters under `assets-source/`.
- Put the Ifrit demo export in the playable module's resource directory specified above.
- Export sprite images as transparent PNGs; keep the same canvas and pivot across frames of one animation.
- Keep text separate from illustrations for accessibility and future localization.
- Use stable descriptive names, for example `ifrit_idle_01.png`.
- Record creator, intended usage, export dimensions, pivot, frame order, frame timing, and version in an asset manifest when assets arrive.
- Keep artwork outside compiled Java source packages.

## Audio

Keep human-recorded/composed editable masters separately from runtime exports. Agree on sample rate, channels, loop points, loudness, and engine-supported delivery formats with the audio collaborators after selecting the playback backend. WAV masters at 48 kHz / 24-bit are a proposed production baseline, not a required runtime format.

The prototype may remain silent. It must not substitute AI audio for missing recordings.

A separate [adjustable desktop layout mockup](10-battle-layout-mockup.md) now explores a 1920 x 1080 reference canvas using code-drawn rectangle guides only. Its reference sizes do not prescribe source-image resolution, style, exports, or final party limits.
