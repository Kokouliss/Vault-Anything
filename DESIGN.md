---
version: alpha
name: "Vault Anything"
description: "A family document vault for Android."
colors:
  primary: "#a8556b"
  on-primary: "#ffffff"
  surface: "#fdfdfd"
  on-surface: "#242425"
  error: "#c35048"
typography:
  body-md: { fontFamily: "Inter", fontSize: 14px, lineHeight: 20px }
rounded:
  control: 4px
  container: 6px
spacing:
  unit: 4px
---

# Vault Anything

**Vault Anything** is a family document vault for Android.

- **For:** people who use it often, as an everyday app
- **Screens:** screens where people get work done
- **Runs on:** web, android
- **Feel:** not asked yet
- **Brand color:** Your brand color (#A8556B) is on the buttons exactly, with white text that reads clearly on it. In dark mode, buttons use a lighter shade of it (#C06A80), so their dark text reads clearly.
- **Decided:** 6 answers you gave, 4 picked for you; everything else uses sourced defaults
- **Standards:** 313 house standards followed (locked, house standards v4), 1 overridden by you; see the Standards section
- **Next:** zoom into Colors, Typography, Layout, or stop here: each level works
- **Licence risks:** none found

> Generated from `opendesigner/state.json` and `opendesigner/decisions.md`. Made with OpenDesigner 0.3.1. `opendesigner/tokens/` is the source of truth. Change the system with `engine.py set ...` and `engine.py build`, not by editing this file (notes inside `<!-- od:keep -->` blocks survive). Each section opens with one plain sentence; open **More** for the designer and engineer detail.

## Overview

> Zoom: sketch (0 of 3), 4 decisions in this area. To zoom in, answer Q-dir-01, Q-dir-02.
<!-- od:zoom area=overview level=0 -->

**Vault Anything feels balanced. Screens are comfortable, in a flat style.**
Designers: visual style: flat, tonal, glass · Code: `preset in state.json`

<details><summary>More</summary>

**Your answers here** (each one either sets tokens or is a rule for this section):
- Which products should yours feel like, and what one thing should people recognize it by? **A shape or graphic mark (Slack shapes, M3 shape library)** (chosen; a rule here; Q-brand-02)
- What are these screens mostly for: selling, getting work done, reading, or enjoying an experience? **Operate** (reference; tokens; Q-scope-06)
- Where is the project now: an idea, being built, close to launch, or live with real users? **Close to launch** (assumed; owner input; Q-scope-07)

**Intent.** A family document vault for Android.

- Audience: people who use it often, as an everyday app
- The memorable thing: A shape or graphic mark (Slack shapes, M3 shape library)
- Surfaces: screens where people get work done
- Platforms: web, android; inputs: pointer, touch
- Direction: preset flat2 (the default until Q-dir-01 is answered)

**Principles (ranked).**
No principles recorded yet (Q-brand-07). Until they are, the dials act as the tie-breakers below.

**Dial positions.** Three posture dials set the overall stance. Five character dials fine-tune it.

- **Expression 40/100** (productive to expressive: leaning productive): type ratio 1.25, hero moments: significant-moments, expressive motion: significant-moments, brand color role: accent+signature-surface, containment: mixed.
- **Brand presence 50/100** (native to brand-led: balanced): typeface suggestion: open-neutral-face, brand color placement: accent+signature-surface, native component share about 80%, voice guidance: short.
- **Density 50/100** (spacious to compact: balanced): body 14px on the web, default control 40px, density mode comfortable, icons 20px; hit areas never shrink.
- **Energy 35/100** (calm to energetic: leaning calm): standard easing [0.77, 0, 0.175, 1], duration multiplier 0.94, spring damping 1.0, heading weight 650, navigation: neutral.
- **Roundness 40/100** (sharp to soft: leaning sharp): control radius 4px, icon corners default, caps square.
- **Depth 30/100** (flat to deep: flat): depth model: ring+faint-shadow.
- **Colorfulness 40/100** (monochrome to vivid: leaning monochrome): scheme tonalSpot, accent chroma 42.3 (HCT), 1 accent(s), surfaces: neutral+one-accent.
- **Warmth 50/100** (cool/formal to warm/friendly: balanced): neutral tint chroma 0.0 at hue 264, borders: default, sentence-case, contractions allowed.

**Zoom by area** (sketch, broad, defined, detailed). You can stop at any level; each one works.

| Area | Zoom | Next questions |
|---|---|---|
| Colors | sketch | Q-color-02 |
| Typography | sketch | Q-type-01 |
| Layout | sketch | Q-space-01, Q-space-02, Q-space-03 |
| Elevation & Depth | sketch | Q-depth-01 |
| Shapes | broad | Q-shape-05, Q-shape-02, Q-shape-03 |
| Components | sketch | Q-comp-01, Q-comp-02, Q-state-01 |
| Motion | sketch | Q-motion-01 |
| Modes and Themes | defined | Q-theme-02, Q-theme-04 |
| Iconography and Imagery | sketch | Q-icon-01, Q-icon-02, Q-icon-06 |
| Content and Voice | sketch | Q-voice-01, Q-voice-02, Q-voice-03 |
| Accessibility | sketch | Q-aud-02, Q-aud-03, Q-aud-04 |
| Platforms and Devices | sketch | Q-plat-05, Q-plat-10, Q-plat-08 |

The tokens in `opendesigner/tokens/` (DTCG 2025.10 with `opendesigner.resolver.json`) are the source of truth. This file is a generated view.

Decisions: D-0005 (answers.Q-scope-07), D-0007 (answers.Q-scope-06), D-0008 (answers.Q-aud-01), D-0009 (answers.Q-brand-02).

</details>

**Taste card.** How it looks and feels, in five lines for you, your team and any AI that builds with it. Nothing on it is invented: each line says where it comes from.
Designers: style brief, mood in words · Code: `taste.brief, taste.never`

| Line | What it says | From |
|---|---|---|
| In your words | Not given yet. Describe the look as a picture, not adjectives (for example, "a quiet library at night"). | not asked yet |
| Color | One accent color: your brand color `#A8556B` (exactly) marks buttons, links and focus. Everything else stays neutral. Keep the accent to small areas, about 15% of a screen at most (a rule of thumb, DC-L15-03). | brand color; colorfulness 40/100 |
| Shape | Buttons and fields have 4px corners; cards have 6px corners. Cards get a faint outline and a very soft shadow. | roundness 40/100, depth 30/100 |
| Motion | Leaning calm. Most movements take 200ms. They turn into fades when a person asks for less motion. | energy 35/100 |
| Never | Nothing yet. Say what it should never look like, or rate real screens in the taste poll. | not asked yet |

<!-- od:keep -->
**The family folder (Panos's picks of 2026-12-05, "1) A 2) A 3) A 4) B", of 2026-12-08: "A Dossier (ντοσιέ)" over the box, and of 2026-12-16: "A. File folder with a tab" over a wallet with button and string and binders on a shelf, because the dossier drawing "is like its drawn from ai").** Vault Anything looks like a family's pressboard file folder lying on the table, drawn to look real: the back cover turned from the light, with the tab cut in its top edge and a white sticker on it with the family's name; the edges of the papers inside standing above the front cover, each throwing a line of shadow on the next; the front cover lower, lit along its top, turning from the light at its foot where it folds, with the board's grain (a few hundred faint fibres, the same ones every time for that family) and a soft shadow on the table; a sticker at its foot with the members and the documents inside. Those details, drawn once in `core/ui/.../component/Folder.kt` (`FileFolder`, `Sticker`, `Modifier.pressboard`, `Modifier.grain`, `Modifier.softShadow`, `Modifier.strap`, `SheetCard`, `DividerTab`), are the whole decoration; nothing competes with the documents. Each family is one closed folder; the board carries no words, only stickers (no floating bubbles, no kraft box, no dossier with its spine, bands, label window and rings: Removed on Purpose R-02, R-05 and R-07). Open, it shows the search on the inside of the cover (the same board, lit to shaded, with its grain), the dividers under it (Everyone in ink, each person in their own colour, the open one in the page's colour), and the page: the kind chips, the note of documents running out, and the sheets, each with its owner's colour down its right edge and their name in its text. The timeline shows on the same page. An elastic band is the sign of a PIN: it lies over a locked document's sheet and its preview. Android's wallpaper colours are off, so the folder's own colours always show. Dark mode is the same folder at night, on the ink of the logos, not a grey theme; the papers' edges are grey then, as paper is in the dark. Every fresh start plays one full loop of the loader (the Vault door with its six pieces sliding in), one second, never after a rotation; every motion has a still version for phones with animations off. A light haptic answers save, star, lock and a wrong PIN. No empty page is blank: a drawing (a folder or a padlock) draws itself once. The ruled lines, the torn edge, the paper palette and the bubbles stay with List Anything and are listed under Removed on Purpose.

**Each member's own colour (Panos, 2026-12-14, card: "Any colour, a wheel").** In Settings a person picks any colour on a wheel (`feature/auth/.../OwnColor.kt`); until they do, they have the app's mauve. Their phone takes the pick as its accent: buttons, links, the selected tab and the notes. The pick is never used as it is but shaded by `accentFor` in `core/ui/.../theme/Color.kt`: by day darkened until white writing reads on it and it reads as a link on the paper, at night lightened until ink reads on it, and faded to a pale tint for notes, so every pair keeps 4.5:1 whatever is picked (ColorContrastTest tries every hue). The family sees the same colour on that person's stamp, their divider and the right edge of their sheets, so whose document it is shows before the name does. The colour travels with the person: `users/{uid}.color` and `members.{uid}.color` in every space. On their own phone the folders take the pick too (Panos, 2026-12-15: "choosing color doesnt change the color of folder and the accent color inside the folder"): `pressboardFor` brings the colour to the wine's depth for the cover, and the lit face, the shaded face and the cut edge follow from it, so the stickers and the papers' edges read on it as on the wine; `VaultAnythingTheme` hands it to `pressboardColors()` through `LocalPressboard`; without a pick the wine stays. The paper and everything else stay the same for everyone, and the family still sees each person's colour only on their stamp, divider and sheets.
<!-- /od:keep -->

## Colors

> Zoom: sketch (0 of 3), 5 decisions in this area. To zoom in, answer Q-color-02.
<!-- od:zoom area=color level=0 -->

**One accent color: your brand color `#A8556B` (exactly) marks buttons, links and focus.** Everything else stays neutral.
Designers: primary or brand accent · Code: `color.bg.accent`

<details><summary>More</summary>

**Your answers here** (each one either sets tokens or is a rule for this section):
- Do you have fixed brand colors, or should I build the palette from one color? **Keep your exact brand colors and tune the shades by hand (Carbon, Primer, Atlassian, GOV.UK)** (reference; tokens; Q-color-01)

**Intent.** Brand color `#A8556B` drives the accent ramp's hue; the Colorfulness dial (40) sets its chroma (scheme tonalSpot, peak HCT chroma 42.28). The brand's role is **accent+signature-surface** and it sits closest to accent step 9. Your brand color #A8556B is on the buttons exactly (white text on it reads at 5.03:1). In dark mode, buttons use #C06A80, a lighter shade of it, because the dark text on dark-mode buttons would read at only 3.63:1 on the exact color.

**How ramps are built.** Each hue gets twelve steps in OKLCH, placed by contrast. Step 8 reaches at least 3:1 (edges and focus). Steps 10 and 11 reach the text minimum on backgrounds 1-4. Step 12 reaches at least 7:1. Steps 2-6 are spaced evenly in lightness between step 1 and step 7. Light and dark ramps are solved separately. Dark solids are lighter and carry dark text (dark mode is a separate mapping, never an inversion). Text minimum: 4.5:1 (WCAG 2.2 AA).

| Ramp | Light steps 1-12 | Solid carries |
|---|---|---|
| `accent` | `#fffcfd` `#faf2f4` `#f8e8eb` `#f7dde2` `#f5d2d9` `#f3c7d0` `#f1bcc7` `#b47483` `#a8556b` `#984b60` `#864254` `#4b2a32` | light |
| `danger` | `#fffcfc` `#fdf2f0` `#fde7e4` `#ffdbd6` `#ffcfc9` `#ffc4bc` `#ffb8af` `#c46e64` `#c35048` `#b2473f` `#963932` `#532722` | light |
| `info` | `#fbfdff` `#ecf5fc` `#dbeefd` `#c8e7fe` `#b5e0ff` `#a3d8ff` `#8fd1ff` `#298dc8` `#007cb7` `#0070a6` `#005c8a` `#003755` | light |
| `neutral` | `#fdfdfd` `#f4f4f5` `#ebebec` `#e3e3e4` `#dadadc` `#d2d2d4` `#c9c9cb` `#868688` `#757578` `#646467` `#575759` `#242425` | light |
| `success` | `#fafefa` `#eef6ef` `#dfefe1` `#cfe9d3` `#bfe3c5` `#afddb7` `#9fd7a9` `#4a955d` `#00883d` `#007b36` `#00652c` `#133b1f` | light |
| `warning` | `#fffcf9` `#f8f4ec` `#f4eadb` `#f0e1c9` `#ecd8b6` `#e9cea4` `#e5c591` `#a78038` `#ebb34b` `#d9a443` `#845d00` `#443008` | dark |

**Step-distance guarantee** (neutral, light; WCAG contrast of a foreground step on background steps 1-5):

| Foreground | on 1 | on 2 | on 3 | on 4 | on 5 |
|---|---|---|---|---|---|
| neutral 8 | 3.57 | 3.31 | 3.05 | 2.83 | 2.60 |
| neutral 9 | 4.52 | 4.18 | 3.86 | 3.58 | 3.29 |
| neutral 10 | 5.80 | 5.37 | 4.95 | 4.60 | 4.22 |
| neutral 11 | 7.09 | 6.56 | 6.05 | 5.62 | 5.16 |
| neutral 12 | 15.25 | 14.11 | 13.02 | 12.09 | 11.11 |

**States.** Hover is at least 1.15:1 from its fill and pressed at least 1.3:1, as shade steps (DC-L01-17). Where a color is unknown at design time, use the state opacities in `opacity.state.*`.

| Fill | Base | Hover | Pressed |
|---|---|---|---|
| `color.bg.action.primary` | `#a8556b` | `#984b60` (1.19:1) | `#8f4358` (1.34:1) |
| `color.bg.accent.bold` | `#a8556b` | `#984b60` (1.19:1) | `#8f4358` (1.34:1) |

**Semantic roles** (use these, never the ramps):

| Token | Light | Dark | Use |
|---|---|---|---|
| `color.bg.accent.bold` | `#a8556b` | `#c06a80` | Solid accent fill. |
| `color.bg.accent.bold-hover` | `#984b60` | `#ce778d` | Hover: one step, at least 1.15:1 from the solid (DC-L01-17). |
| `color.bg.accent.bold-pressed` | `#8f4358` | `#d98196` | Pressed: at least 1.3:1 from the solid. |
| `color.bg.accent.subtle` | `#f8e8eb` | `#332327` | Selected rows, accent badges. |
| `color.bg.accent.subtle-hover` | `#f7dde2` | `#41292e` | Hover on accent subtle fills. |
| `color.bg.accent.subtle-pressed` | `#f5d2d9` | `#4e2e36` | Pressed accent subtle fills. |
| `color.bg.action.primary` | `#a8556b` | `#c06a80` | Primary action. One per view (DC-L15-03, L15 P08). |
| `color.bg.action.primary-hover` | `#984b60` | `#ce778d` | Hover: one step, at least 1.15:1 from the solid (DC-L01-17). |
| `color.bg.action.primary-pressed` | `#8f4358` | `#d98196` | Pressed: at least 1.3:1 from the solid. |
| `color.bg.brand` | `#a8556b` | `#c06a80` | Brand fill for signature surfaces; carries text.on-brand (brandAnchor rule, DC-L01-09). |
| `color.bg.danger.bold` | `#c35048` | `#c7695f` | Danger solid fill. |
| `color.bg.danger.bold-hover` | `#b2473f` | `#d5766c` | Hover: one step, at least 1.15:1 from the solid (DC-L01-17). |
| `color.bg.danger.bold-pressed` | `#a83e37` | `#e08076` | Pressed: at least 1.3:1 from the solid. |
| `color.bg.danger.subtle` | `#fde7e4` | `#352321` | Danger banner and badge background. |
| `color.bg.disabled` | `#ebebec` | `#2d2d2e` | Disabled control fill. |
| `color.bg.field` | `#ffffff` | `#252526` | Text field fill: outlined fields sit on the raised surface (Q-form-01). |
| `color.bg.folder` | `#f3e9d2` | `#2c3039` | Added by a person (engine.py set). |
| `color.bg.info.bold` | `#007cb7` | `#0f8ccc` | Info solid fill. |
| `color.bg.info.bold-hover` | `#0070a6` | `#2899da` | Hover: one step, at least 1.15:1 from the solid (DC-L01-17). |
| `color.bg.info.bold-pressed` | `#006799` | `#36a3e5` | Pressed: at least 1.3:1 from the solid. |
| `color.bg.info.subtle` | `#dbeefd` | `#182935` | Info banner and badge background. |
| `color.bg.inverse` | `#242425` | `#e9e9ea` | Tooltips and toasts: the inverted surface. |
| `color.bg.kraft` | `#c8a77a` | `#5c4b33` | Added by a person (engine.py set). |
| `color.bg.neutral.subtle` | `#ebebec` | `#363637` | Secondary buttons, chips, hovered rows. |
| `color.bg.neutral.subtle-hover` | `#e3e3e4` | `#3f3f41` | Hover: +1 step (DC-L01-17). |
| `color.bg.neutral.subtle-pressed` | `#dadadc` | `#48484a` | Pressed or selected: +2 steps (DC-L01-17). |
| `color.bg.pressboard` | `#7a3347` | `#6a3446` | Added by a person (engine.py set). |
| `color.bg.spine` | `#5a2535` | `#48222f` | Added by a person (engine.py set). |
| `color.bg.success.bold` | `#00883d` | `#409357` | Success solid fill. |
| `color.bg.success.bold-hover` | `#007b36` | `#4ea063` | Hover: one step, at least 1.15:1 from the solid (DC-L01-17). |
| `color.bg.success.bold-pressed` | `#007132` | `#58aa6c` | Pressed: at least 1.3:1 from the solid. |
| `color.bg.success.subtle` | `#dfefe1` | `#1d2a1f` | Success banner and badge background. |
| `color.bg.warning.bold` | `#ebb34b` | `#e3b668` | Warning solid fill. |
| `color.bg.warning.bold-hover` | `#d9a443` | `#f4c678` | Hover: one step, at least 1.15:1 from the solid (DC-L01-17). |
| `color.bg.warning.bold-pressed` | `#ce9a36` | `#ffd389` | Pressed: at least 1.3:1 from the solid. |
| `color.bg.warning.subtle` | `#f4eadb` | `#2e2619` | Warning banner and badge background. |
| `color.border.accent` | `#b47483` | `#b66c7e` | Selected card or accent outline. |
| `color.border.danger` | `#c46e64` | `#bc6b62` | Danger boundary, for example an invalid field (3:1). |
| `color.border.default` | `#c9c9cb` | `#48484a` | Outline buttons and table grids (decorative; the label carries meaning). |
| `color.border.elastic` | `#171a21` | `#0b0c10` | Added by a person (engine.py set). |
| `color.border.focus` | `#a8556b` | `#e894a8` | Focus ring (3:1 against every surface, DC-L04-09). |
| `color.border.info` | `#298dc8` | `#2d89c0` | Info boundary, for example an invalid field (3:1). |
| `color.border.input` | `#868688` | `#808082` | Text field and select borders (3:1, DC-L01-16). |
| `color.border.kraft-edge` | `#a98756` | `#3f3324` | Added by a person (engine.py set). |
| `color.border.separator` | `#e3e3e4` | `#363637` | Hairlines between table rows and list items, lighter than border.subtle; decorative, so never the only cue (DC-L23-05). |
| `color.border.strong` | `#868688` | `#808082` | Boundaries that are the only cue: inputs, checkboxes, switches (3:1, WCAG 1.4.11). |
| `color.border.subtle` | `#d2d2d4` | `#3f3f41` | Dividers and card edges (decorative). |
| `color.border.success` | `#4a955d` | `#4a8f5b` | Success boundary, for example an invalid field (3:1). |
| `color.border.warning` | `#a78038` | `#a17c3a` | Warning boundary, for example an invalid field (3:1). |
| `color.icon.accent` | `#864254` | `#e894a8` | Selected and interactive icons. |
| `color.icon.default` | `#575759` | `#ababae` | Icons beside text; same color as secondary text (DC-L05-08). |
| `color.icon.on-accent` | `#ffffff` | `#151515` | Icons on solid accent fills. |
| `color.icon.subtle` | `#646467` | `#959597` | Decorative icons. |
| `color.overlay.scrim` | `#242425 @0.45` | `#000000` | Modal backdrop (DC-L04-18; Q-depth-06). |
| `color.surface.base` | `#fdfdfd` | `#1d1d1d` | The page background. |
| `color.surface.nav` | `#fdfdfd` | `#1d1d1d` | Navigation on the page background. |
| `color.surface.overlay` | `#ffffff` | `#2d2d2e` | Menus, popovers, dialogs; always with elevation.floating or elevation.overlay. |
| `color.surface.raised` | `#ffffff` | `#252526` | Cards and panels on the page. |
| `color.surface.sunken` | `#f4f4f5` | `#151515` | Wells, code blocks, page gutters. |
| `color.text.accent` | `#864254` | `#e894a8` | Accent text and selected labels. |
| `color.text.danger` | `#963932` | `#f0948a` | Danger text and icons; pair with an icon or label (DC-L01-15). |
| `color.text.disabled` | `#868688` | `#808082` | Disabled labels; exempt from contrast minimums (WCAG 1.4.3 exception). |
| `color.text.info` | `#005c8a` | `#54b4f2` | Info text and icons; pair with an icon or label (DC-L01-15). |
| `color.text.inverse` | `#ffffff` | `#151515` | Text on color.bg.inverse (tooltips, toasts). |
| `color.text.link` | `#864254` | `#e894a8` | Links. Underline them in running text so color is not the only cue. |
| `color.text.on-accent` | `#ffffff` | `#151515` | Text and icons on color.bg.accent.bold* (auto-picked light or dark, S-L06-094). |
| `color.text.on-action` | `#ffffff` | `#151515` | Text on the primary action fill. |
| `color.text.on-brand` | `#ffffff` | `#151515` | Text on color.bg.brand. |
| `color.text.on-danger` | `#ffffff` | `#151515` | Text on bg.danger.bold. |
| `color.text.on-info` | `#ffffff` | `#151515` | Text on bg.info.bold. |
| `color.text.on-success` | `#ffffff` | `#151515` | Text on bg.success.bold. |
| `color.text.on-warning` | `#242425` | `#151515` | Text on bg.warning.bold. |
| `color.text.primary` | `#242425` | `#e9e9ea` | Body copy, headings, labels (guaranteed >= 7:1 on steps 1-5). |
| `color.text.secondary` | `#575759` | `#ababae` | Supporting text (guaranteed >= the text minimum on surfaces and neutral fills 1-4). |
| `color.text.success` | `#00652c` | `#70bc81` | Success text and icons; pair with an icon or label (DC-L01-15). |
| `color.text.tertiary` | `#575759` | `#ababae` | Captions and placeholders: the same grey as secondary, so text keeps three greys (primary, secondary, disabled; owner, 2026-11-05). |
| `color.text.warning` | `#845d00` | `#fbd088` | Warning text and icons; pair with an icon or label (DC-L01-15). |

**Use / avoid.**
- Use one solid accent fill per view for the primary action; spend chroma on small, meaningful elements.
- Avoid gray text on colored fills; use the matching `text.on-*` role.
- Avoid color as the only signal: pair status colors with an icon or label.
- Charts: no chart palette yet (Q-color-19). Take chart colors from the status and accent hues, and check them separately.

**Tailwind classes:** `bg-action-primary`, `hover:bg-action-primary-hover`, `active:bg-action-primary-pressed`, `text-on-action`, `bg-surface-base`, `bg-surface-raised`, `text-fg-primary`, `text-fg-secondary`, `text-fg-link`, `border-line-subtle`, `border-line-input`, `outline-line-focus`, `bg-danger-bold`.

Decisions: D-0004 (answers.Q-theme-01), D-0010 (answers.Q-color-01), D-0012 (raw.brandColor), D-0013 (raw.neutralBase), D-0060 (answers.Q-theme-03).

</details>

<!-- od:keep -->
**In the app, colours come from `MaterialTheme.colorScheme`,** tuned by hand in `core/ui/.../theme/Color.kt` and held at 4.5:1 by `ColorContrastTest` (D-0010). The `DsColors` export is not used in Compose. By day: paper `#F7F7FA` (surface), ink `#171A21` (onSurface), mauve `#A8556B` (primary, every action, the star and the strap), its tint `#F2DCE2` with `#5A2535` on it (primaryContainer, the notes: an invitation, documents running out), folder `#F3E9D2` (surfaceVariant and secondaryContainer), quiet text `#4A4650` (onSurfaceVariant), outline `#6B6670`, white cards and the sheets (surfaceContainerLowest), the page of the dossier and its open divider (surfaceContainerLow), red `#B4472E` (tertiary, a stamp). At night: ink `#171A21` as the table, text `#F2EFF3`, mauve `#E39DB2` with ink on it, tint `#4A2A35` with `#F6D6DF`, folder `#2C3039`, quiet `#C3BEC8`, outline `#9B95A2`. The pressboard (`color.bg.pressboard` `#7A3347`, night `#6A3446`, lighter than the night notes' `#4A2A35` so a folder never looks like a note; `pressboardColors()` in Color.kt) carries no text: its words sit on white stickers. Its lit face, shaded face and cut edge are mixed from the cover in `Pressboard` (10% white, 14% and 32% black), and the shaded face still stands 1.3:1 off the table for every pick. The spine `color.bg.spine` and the bands `color.border.elastic` are no longer drawn (R-07); the band stays only as the strap on a locked sheet, in the accent. Shadows are layers of the scrim; the grain is the lit and shaded tones themselves. Text on a divider is the stamp's own pair, held at 4.5:1 by the test. Mauve text never sits on a folder or on the pressboard (under 4.5:1); mauve icons may sit on a folder (3:1 floor). The person stamps take the six AnyKind piece colours, darkened until the letter on them reads. No `Color.Black` or `Color.White` in a screen.
<!-- /od:keep -->

## Typography

> Zoom: sketch (0 of 3), 2 decisions in this area. To zoom in, answer Q-type-01.
<!-- od:zoom area=typography level=0 -->

**Body text is 14px, and each larger size is about 1.25 times the one below.**
Designers: type scale: base size and ratio · Code: `font.size.14`

<details><summary>More</summary>

**Intent.** Body text is 14px; sizes follow `round(14 x 1.25^n)` for n from -2 to 4, reaching about 2.5x body (product surfaces only). Sizes: 12, 14, 18, 22, 27, 34px.

- Text face: Inter, system-ui, -apple-system, Segoe UI, Roboto, Helvetica Neue, Arial, sans-serif. Licence status (hook H-type): **pending**.
- Licence by platform: text: Inter (open licence or system font: web, apps and self-hosting); display: Literata: licensed for web, apps, self-hosting.
- Compose uses sp, which follows the Android font scale.
- Weights: body 400, label 500, heading 650 (two or three distinct weights per view).
- Emphasized variants: off (they turn on at Expression 67 and up, DC-L02-11).
- Line heights snap to a 4px grid: 1.5 up to 17px, 1.4 to 26px, 1.25 to 44px, 1.12 above.
- Letter spacing, one value per job (`font.tracking.*`): +0.02em at 11-12px, 0 for body, -0.01em from 32px, -0.02em from 48px.
- Capitals never get negative tracking: small capital labels +0.06em, capital headings 0 to +0.02em. Set `font` and `letter-spacing` together, or use the `.ds-text-*` classes: the `font` shorthand alone drops tracking.
- Text scaling: CSS sizes are rem, line heights unitless, so text scales to 200% (WCAG 1.4.4); containers must grow with it.
- Scripts: Latin only; add scripts in raw.scripts to get per-script line heights (DC-L02-25).
- Per page: at most 8 sizes, 3 weights (400, 500, 650) and 2 families, whole px only (`limits` in `tokens/opendesigner.meta.json`).

| Style | Size/line (px) | Weight | Tracking | Use |
|---|---|---|---|---|
| `text.body.lg` | 18/24 | 400 | 0em | Long-form reading, onboarding copy. |
| `text.body.md` | 14/20 | 400 | 0em | Default UI text: forms, tables, descriptions. |
| `text.body.sm` | 12/16 | 400 | 0.02em | Helper text, timestamps, captions. |
| `text.code.md` | 14/20 | 400 | 0em | Code blocks, token names. |
| `text.code.sm` | 12/16 | 400 | 0.02em | Inline values, dense code rows. |
| `text.headline.md` | 34/44 | 650 | -0.01em | Page and section titles. |
| `text.headline.sm` | 27/32 | 650 | 0em | Page and section titles. |
| `text.label.lg` | 14/20 | 500 | 0em | Button and control labels. |
| `text.label.md` | 12/16 | 500 | 0.02em | Small control labels, badges, dense tabs. |
| `text.label.sm` | 12/16 | 500 | 0.06em caps | Overlines in capitals with wide tracking (DC-L02-18). |
| `text.numeric.lg` | 22/32 | 650 | 0em | Key numbers: balances, KPIs. |
| `text.numeric.md` | 14/20 | 400 | 0em | Amounts and table figures: tabular digits line up in columns; right-align numeric columns. |
| `text.title.lg` | 22/32 | 650 | 0em | Card, panel and group titles. |
| `text.title.md` | 18/24 | 650 | 0em | Card, panel and group titles. |
| `text.title.sm` | 14/20 | 650 | 0em | Table headers, field-group titles. |

**Use / avoid.**
- Use at most three sizes and two weights in one view; let color and weight carry hierarchy before size.
- Avoid all caps for sentences and in scripts without case; use weight for emphasis there.

**Tailwind classes:** `text-body-md`, `text-label-lg`, `text-title-md`, `text-headline-md`.

Decisions: D-0015 (raw.displayFace), D-0016 (raw.textFace).

</details>

## Layout

> Zoom: sketch (0 of 3), 0 decisions in this area. To zoom in, answer Q-space-01, Q-space-02, Q-space-03.
<!-- od:zoom area=layout level=0 -->

**Spacing comes in steps of 4px, and screens use comfortable spacing by default.**
Designers: spacing scale, 0 to 96 · Code: `space.0 to space.96`

<details><summary>More</summary>

**Intent.** Everything sits on a 4px unit: ladder 0, 2, 4, 6, 8, 12, 16, 20, 24, 32, 40, 48, 64, 80, 96. Density is a mode on the semantic layer (default **comfortable**). Primitives and minimum tap areas never change.

| Density | inset xs/sm/md/lg/xl | section sm/md/lg | control sm/md/lg | row sm/md/lg/two-line | outer:inner |
|---|---|---|---|---|---|
| spacious | 6 / 12 / 16 / 20 / 32 | 64 / 80 / 96 | 40 / 48 / 56 | 52 / 56 / 64 / 80 | 3.5 |
| comfortable (default) | 4 / 8 / 12 / 16 / 24 | 32 / 40 / 64 | 32 / 40 / 48 | 44 / 48 / 56 / 72 | 2.5 |
| compact | 2 / 6 / 8 / 12 / 20 | 16 / 24 / 40 | 24 / 32 / 40 | 36 / 40 / 48 / 64 | 2.0 |

- Target sizes: pointer 24px, touch 48px; `size.target.min` is the floor for the primary input, and `space.target.gap` separates adjacent targets.
- Inner gaps stay below outer gaps (at least half), so grouping reads without borders (L15 P16).
- One container for the whole site: `layout.container.max` (1280px). Columns 4 / 8 / 12 (`layout.columns.*`), gutters 16 / 24px, margins 16 / 24px; paragraphs at most 65ch (`layout.measure.prose`), leads 52ch (DC-L03-15, DC-L03-16, DC-L02-17).
- Alignment: A centred hero is fine; within a section the heading and its content share one alignment.

**Use / avoid.**
- Parents own spacing (padding and gap); children never set outer margins.
- Avoid values off the ladder; if one is needed, add it as a decision.

Decisions: none recorded yet; values are defaults from references/levers.json.

</details>

## Elevation & Depth

> Zoom: sketch (0 of 3), 0 decisions in this area. To zoom in, answer Q-depth-01.
<!-- od:zoom area=elevation level=0 -->

**Cards get a faint outline and a very soft shadow.**
Designers: flat, shadowed, tonal or glass · Code: `$extensions.opendesigner.model`

<details><summary>More</summary>

**Intent.** Depth 30/100 selects the **ring+faint-shadow** model. Shadow alpha in light mode is 0.107; dark mode doubles it and lifts surfaces by lightness instead (sunken, base, raised, overlay).

| Token | Layers (x y blur spread) | Use |
|---|---|---|
| `elevation.raised` | 0 0 0 1, 0 1 2 0 | Cards that lift on hover, sticky headers, dragged rows. |
| `elevation.floating` | 0 0 0 1, 0 1 2 0, 0 4 12 0 | Menus, popovers, dropdowns. |
| `elevation.overlay` | 0 0 0 1, 0 1 2 0, 0 12 32 0 | Dialogs and sheets (with color.overlay.scrim). |

- Borders: 1px default, 2px selected and focus, 4px emphasis; width changes use an inset shadow so layout does not jump.
- Stacking: page < raised < floating (menus) < overlay (dialogs with `color.overlay.scrim`).
- No materials or glass in this system.

Decisions: none recorded yet; values are defaults from references/levers.json.

</details>

## Shapes

> Zoom: broad (1 of 3), 4 decisions in this area. To zoom in, answer Q-shape-05, Q-shape-02, Q-shape-03.
<!-- od:zoom area=shape level=1 -->

**Buttons and fields have 4px corners; cards have 6px corners.**
Designers: corner radius, sharp to pill · Code: `radius.control, CSS border-radius`

<details><summary>More</summary>

**Your answers here** (each one either sets tokens or is a rule for this section):
- What shape should buttons be: square, slightly rounded, rounded, or pill? **6px** (reference; a rule here; Q-shape-01)

**Intent.** Roundness 40/100 gives controls a **4** radius; details 2px, containers 6px, overlays 16px, people full. Controls under 32px tall use `radius.control-sm` (2).
Buttons are **subtle** (your choice).

- One corner per kind of thing: `radius.control` for buttons and CTAs, inputs, selects, chips, toggles, tabs, carousel arrows; `radius.container` for cards, panels, photos and media; `radius.overlay` for dialogs, sheets, popovers; `radius.detail` for checkboxes, tags, small badges; `radius.person` for avatars, dots and status pips only.
- Nested radius: inner = max(outer - padding, smallest step). Here it is 2px inside a container with `space.inset.lg` padding. Equal radii on nested shapes look uneven (DC-L04-05).
- Focus ring: 2px, 2px offset, radius = control radius + offset (6).
- Icons: default corners, square caps.
- Corners (Q-shape-04, DC-L04-04): the radii are the same everywhere; iOS draws them continuous (`DS.Radius.shape(...)`, `.continuous`), Android circular (`RoundedCornerShape`), the web and Figma circular.
- Signature shapes: none generated; a brand shape library is a designer asset (hook H-motif).

Decisions: D-0011 (answers.Q-shape-01), D-0018 (overrides.radius.control), D-0019 (overrides.radius.container), D-0020 (overrides.radius.overlay).

</details>

<!-- od:keep -->
**Corners of pressboard and card:** `Theme.kt` maps Material's shapes to 4 dp (small: a folder's covers, a thumbnail), 6 dp (medium: the open cover's top, a folder's tab, a note), 16 dp (large: the floating button) and 20 dp (extraLarge: dialogs and bottom sheets). A document's sheet and a folder's sticker have 2 dp corners, as paper does; a divider and a folder's tab are rounded at the top only, where they stand up from the page. The cut-paper corners of List Anything are not used here.
<!-- /od:keep -->

## Components

> Zoom: sketch (0 of 3), 0 decisions in this area. To zoom in, answer Q-comp-01, Q-comp-02, Q-state-01.
<!-- od:zoom area=components level=0 -->

**Version 1 plans 25 components, all built from these tokens.**
Designers: core set of about 25 components · Code: `button.* (proposed), APG pattern`

<details><summary>More</summary>

**Intent.** v1 components use the semantic tokens only. Base: not chosen yet (Q-comp-01). Buttons are 40px tall (comfortable), 4 radius, `text.label.lg`; one primary action per view.

| Component | Status |
|---|---|
| button | planned (tokens ready) |
| text-field | planned (tokens ready) |
| textarea | planned (tokens ready) |
| select | planned (tokens ready) |
| checkbox | planned (tokens ready) |
| radio | planned (tokens ready) |
| switch | planned (tokens ready) |
| slider | planned (tokens ready) |
| tabs | planned (tokens ready) |
| tooltip | planned (tokens ready) |
| popover | planned (tokens ready) |
| dialog | planned (tokens ready) |
| menu | planned (tokens ready) |
| progress-bar | planned (tokens ready) |
| spinner | planned (tokens ready) |
| banner | planned (tokens ready) |
| badge | planned (tokens ready) |
| avatar | planned (tokens ready) |
| card | planned (tokens ready) |
| list | planned (tokens ready) |
| table | planned (tokens ready) |
| link | planned (tokens ready) |
| breadcrumbs | planned (tokens ready) |
| side-navigation | planned (tokens ready) |
| accordion | planned (tokens ready) |

**Contested policies:** Validation timing and disabled submit: pending; Field style: pending; Toasts: pending; Undo versus confirm: pending; Danger actions: pending; Button emphasis levels: pending.

**Tables** (defaults; Q-pattern-07 changes them):
- Rows: a 1px `color.border.subtle` line between rows, none around the table (Carbon's default).
- Row heights: `size.row.sm` (dense), `size.row.md` (default), `size.row.lg` (roomy) and `size.row.two-line`; the header row matches the body rows (Carbon, S-L08-092).
- Header: stays in view while the rows scroll (`position: sticky`), with a scroll-edge fade where rows pass under it, never a 1px line (STD-visual-details-15).
- Numbers: right-aligned in `text.numeric.*` (tabular digits), and their column headers right-aligned too, so digits line up and compare at a glance (DC-L19-121, DC-L02-26).
- Text, status chips, row checkboxes and targets follow the same tokens as the rest of the system; a chip carries a word, never color alone (WCAG 1.4.1).

**Use / avoid.**
- Every interactive component shows hover, pressed, focus-visible and disabled states from the tokens.
- Inputs keep a 3:1 boundary (`color.border.input`); signifier strength: balanced.
- Component docs belong in `opendesigner/components/<name>.md` (spec 7.8).

Decisions: none recorded yet; values are defaults from references/levers.json.

</details>

## States

**Every screen says what is happening while it loads, when it is empty, and when something goes wrong.** The overview draws each one with these tokens.

- **Waiting** (Q-state-08, not decided yet: the default is shown): Nothing under 1 second; a looping sign from 1 to 10 seconds; percent done over 10 seconds. No tokens until it is answered: `engine.py pick Q-state-08 <option>`.
- **Empty screens** (Q-pattern-04, not decided yet: the default is shown): Each empty screen says which kind it is (first use, cleared, no results, no permission, error), why it is empty, and one next step. No tokens until it is answered: `engine.py pick Q-pattern-04 <option>`.
- **Errors** (Q-form-03, not decided yet: the default is shown): Each error sits next to the field it is about. No tokens until it is answered: `engine.py pick Q-form-03 <option>`.
- **Not found (404) and offline**: a page that says what happened in one line and offers a way on (home, search or retry), in the page's own layout, never a dead end.
- **Every screen that shows data** has its loading, empty and error state before it ships; skeletons take the final layout's shape, so nothing jumps when the content arrives. Reduced motion stops the skeleton shimmer.

## Status and Feedback

**Each status colour has one meaning, always with an icon or a word, and every action shows what happened.**

| Status | Means | Use it | Tokens (text and icon, background, border) | Say it with |
|---|---|---|---|---|
| Success | an action finished as asked | after an action that worked, and for a state that is good (paid, verified) | `--ds-color-text-success`, `--ds-color-bg-success-subtle`, `--ds-color-border-success` | the circle-check icon and a word such as "Saved" |
| Warning | something needs attention soon, but nothing is lost yet | for a risk the person can still avoid: a limit near, a date close, a change that is hard to undo | `--ds-color-text-warning`, `--ds-color-bg-warning-subtle`, `--ds-color-border-warning` | the triangle-alert icon and a word such as "Check" |
| Danger | something failed or would destroy data | for errors, failures, and actions that delete or cannot be undone | `--ds-color-text-danger`, `--ds-color-bg-danger-subtle`, `--ds-color-border-danger` | the circle-x icon and a word such as "Error" |
| Info | neutral news the person may want | for neutral facts and tips; never for errors or success | `--ds-color-text-info`, `--ds-color-bg-info-subtle`, `--ds-color-border-info` | the info icon and a word such as "Note" |

- **Never colour alone.** Every status carries an icon or a word as well as its colour (WCAG 2.2 SC 1.4.1).
- **One meaning per colour.** Success, warning and danger colours appear only for that status, never for a brand accent, a primary button or decoration. Delete buttons take danger; everything else takes the action colour.
- **After every action, the person sees what happened.** In place, next to what changed, or in a banner over the section; a toast only for a low-stakes confirmation that carries Undo (default until Q-form-04 is answered).
- **Banners and toasts:** a success banner may close after 4 s; the rare toast (low stakes, with Undo) stays until the person acts or closes it; an error stays until the person dismisses it or fixes the cause, and never closes on its own.
- **Undo:** a confirm step for what cannot be undone, and an Undo that stays until used or closed for the rest (default, from house standard STD-visual-details-40).
- The same map, for tools and agents: `build/status.json`.

## Do's and Don'ts

**These rules keep screens clear and easy to read.** The engine checks the ones it can.
Designers: guardrails and design linting · Code: `engine.py validate, engine.py review`

<details><summary>More</summary>

**Enforced by construction.** The generator cannot break these:
- text contrast 4.5:1, and 3:1 for edges, in every mode
- text on colored fills picked automatically
- tap areas pointer 24px, touch 48px
- a 2px focus ring with a 2px offset
- a reduced-motion mode
- inner spacing smaller than outer spacing, three text colors, and nested radii

**Do**
- Use semantic tokens; never raw hex, px or ms values in components.
- Keep one primary action per view and at most three type sizes per view.
- Pair every status color with an icon or label; underline links in running text.

**Don't**
- Don't shrink hit areas in dense layouts; shrink visuals and extend the hit area.
- Don't use motion as the only signal, or flash more than three times a second.
- Don't copy another brand's identity from a reference (colors, typeface, logo, imagery, copy).

**Current validation findings:** warn: space.inset.tab = 14px is not on the spacing scale

**Waivers:** none.

</details>

## Standards

**Follow these rules when you build.** They come from sources marked non-negotiable, their values are locked, and `engine.py review` checks the ones it can.

House standards v4: 313 rules followed in this project; 1 overridden.

**Don't break these:**
- No motion on 100+ times-a-day actions (STD-when-to-animate-05).
- Never use ease-in on UI (STD-easing-duration-03).
- Never enter from scale(0) (STD-enter-exit-origin-01).
- Never use transition: all (STD-performance-properties-06).
- Never disable pinch zoom (STD-accessibility-motion-27).

**Overridden in this project**
- ~~Never pure white with pure black~~ Overridden in this project: "Black on white, as in List" (D-0034). The house rule: A product that uses pure white (#FFFFFF) as a surface, text or icon colour never also uses pure black (#000000), and the reverse. Pair pure white with an off-black (such as #111111) and pure black with an off-white. Transparent black or white in shadows, scrims and overlays does not count. (STD-visual-details-66).

<details><summary>Every theme (249 rules)</summary>

- **When to animate** (15 rules, 13 must): Decide whether to animate first; Name a valid purpose for every animation; Scale motion down as frequency rises; No motion on 100+ times-a-day actions; Never animate keyboard-initiated actions; Remove or shrink motion seen tens-of-times daily; Spend delight only on rare moments; Explanatory motion only in marketing, onboarding; and 5 more must rules. Locks `motion.duration.instant` 0ms.
- **Easing and duration** (12 rules, 10 must): Pick easing by the motion's job; Strong custom curves, not built-in keywords; Never use ease-in on UI; UI motion under 300ms unless justified; Duration budget for each element; Nothing over 1s unless illustrative; Duration grows with size and distance; Slow deliberate phase, snappy response; and 2 more must rules. Locks `motion.easing.linear` [0, 0, 1, 1], `motion.easing.hover` [0.25, 0.1, 0.25, 1], `motion.easing.enter` [0.23, 1, 0.32, 1], `motion.easing.exit` [0.23, 1, 0.32, 1], `motion.easing.standard` [0.77, 0, 0.175, 1], `motion.duration.micro` 100ms, `motion.duration.short` 150ms, `motion.duration.medium` 200ms, `motion.duration.long` 250ms.
- **Enter, exit and origin** (31 rules, 18 must): Never enter from scale(0); No opacity-only fade entrances; Scale popovers from their trigger; Keep modals scaling from center; Exit the way it entered; Dropdowns and popovers: scale 0.95, 200ms; Tooltips: scale 0.97, 125ms; Delay only the first tooltip; and 10 more must rules. Locks `motion.scale.enter` 0.95, `motion.duration.medium` 200ms (STD-easing-duration-07 wins), `motion.duration.tooltip` 125ms, `motion.scale.enter-tooltip` 0.97, `motion.duration.instant` 0ms (STD-when-to-animate-05 wins), `motion.duration.modal` 250ms, `motion.scale.enter-modal` 0.96, `motion.duration.stagger` 50ms, `motion.duration.reveal` 600ms, `motion.blur.crossfade` 2px, `motion.easing.drawer` [0.32, 0.72, 0, 1], `motion.duration.drawer` 500ms.
- **Springs and gestures** (32 rules, 21 must): Springs for anything a finger drives; Default springs are critically damped; Bounce only after a momentum gesture; Keep bounce subtle, 0.1 to 0.3; Sheet and drawer spring values; Every animation can be grabbed mid-flight; Never block input during transitions; Start from the on-screen value; and 13 more must rules. Locks `motion.spring.spatial.dampingRatio` 1.0, `motion.spring.spatial.stiffness` 246.7, `motion.spring.momentum` a composite value (see standards.md), `motion.spring.sheet` a composite value (see standards.md), `motion.spring.rotation` a composite value (see standards.md), `motion.gesture.deceleration-rate` 0.998, `motion.gesture.dismiss-velocity` 0.11, `motion.gesture.rubberband-constant` 0.55, `motion.gesture.direction-threshold` 10px.
- **Performance and properties** (17 rules, 11 must): Animate only transform and opacity; Only clip-path, accordion height, childless width; Never use transition: all; Motion: animate the full transform string; Keep per-frame values out of React state; Set drag transforms on the moving element; Pick the cheapest animation tool; Treat dropped frames as a regression; and 3 more must rules.
- **Accessibility in motion** (18 rules, 11 must): Ship reduced motion with the animation; Reduced motion is gentler, never zero; Check reduced motion by toggling it; Reduced transparency makes surfaces solid; Increased contrast gets solid, bordered surfaces; Scale layout with the user's text size; Gate hover motion to fine pointers; Build overlays on accessible primitives; and 3 more must rules. Locks `raw.reducedMotion` "replace", `motion.duration.reduced-fade` 200ms, `reduced:motion.transition.enter` a composite value (see standards.md), `reduced:motion.transition.exit` a composite value (see standards.md), `reduced:motion.transition.expand` a composite value (see standards.md).
- **Toasts, drawers and overlays** (25 rules, 9 must): React Native toasts: 300ms in, 250ms out; Fill gaps between toasts for hover; Pause toast timers in a hidden tab; Toast classNames need !important; Copy Sonner styles into shadow DOM; Drawer curve: cubic-bezier(0.32, 0.72, 0, 1); React Native: form sheets on both platforms; Feedback on press, commit on release; and 1 more must rule. Locks `motion.duration.toast` 400ms, `motion.easing.toast` [0.25, 0.1, 0.25, 1], `component.toast.gap` 14px, `component.toast.visible` 3, `component.toast.duration` 4000ms, `component.toast.offset.desktop` 32px, `component.toast.offset.mobile` 16px, `motion.easing.drawer` [0.32, 0.72, 0, 1] (STD-enter-exit-origin-41 wins), `motion.gesture.drag-lock-after-scroll` 100ms.
- **Mobile and touch** (35 rules, 28 must): Detect touch by capability, never by device; Remove the tap highlight flash globally; Press feedback scales to 0.97, briefly; Remove the tap delay on tappables; Touch targets 44pt on iOS, 48dp on Android; Size full-height layouts with dvh and svh; Form inputs at 16px or larger; Contain overscroll in app layouts; and 20 more must rules. Locks `motion.scale.press` 0.97, `motion.duration.micro` 100ms (STD-easing-duration-07 wins), `size.target.min` 44px, `font.size.input` 16px, `motion.spring.spatial.dampingRatio` 1.0 (STD-springs-gestures-04 wins).
- **Visual details** (50 rules, 20 must): Cap body text near 65ch; Tabular digits for changing numbers; Use the ellipsis character; Loosen tracking on uppercase labels; Make letter-spacing specific to size; Reserve underlines for links; Metric-matched fallback font stack; Never stack light translucent surfaces; and 12 more must rules.
- **Process, review and taste** (14 rules, 8 must): Motion that merely runs is not done; Self-check motion before finishing; Report review findings as one table; Close every motion review with Block or Approve; Make the motion call yourself; Keep the motion note to a few lines; Say when feel can't be judged from code; Judge feel on real hardware.

</details>

Every rule, with its values, reasons and sources: `opendesigner/standards.md` (it also has the 64 rules this file leaves out). Read the themes you touch before you build.

## Removed on Purpose

**7 things were removed on purpose. Don't bring them back.**

| Id | Removed | Instead | Why | Since | Checked by |
|---|---|---|---|---|---|
| R-01 | ruled notepad lines behind every screen (Modifier.ruledPaper, PaperScroll) | the kraft lid of the box and the white inside of it | the lines on the list is for this app and should not be a part of the other apps | 2026-12-06 | `engine.py review` |
| R-02 | spaces as floating bubbles (SpaceBubble, FLOAT_PERIOD, FLOAT_REACH) | one closed kraft box per family, with a seam, a strap and a white label | 3) A | 2026-12-06 | `engine.py review` |
| R-03 | the notepad palette copied from List Anything: paper #F7F0DD, ballpoint blue #173B9C, pad yellow #FFCB2E, margin red #C23420 | the box palette in Color.kt: paper #F7F7FA, ink #171A21, mauve #A8556B and its tint, kraft and folder | 2) A | 2026-12-06 | `engine.py review` |
| R-04 | cut-paper corners of 6, 10, 14 and 20 dp, and the yellow sticky-note cards | corners of cardboard and card (4, 6, 16, 20 dp) and notes in the mauve tint (primaryContainer) | 1) A | 2026-12-06 | by hand, on each screen |
| R-05 | a space drawn as a kraft archive box: the closed box with seam, strap and label on the spaces list, and the open box with its lid and manila folder tabs (Modifier.kraft, BoxLid, FolderTab, FolderCard, kraftColors) | a pressboard dossier per family: wine cover, spine, white label window, elastic bands; open, the search on the cover, a divider per person in their colour, a ringed page, and documents as sheets with their owner's colour down the edge | i dont like the look of a space. I want it more like a dosie or a box; then picked "A Dossier (ντοσιέ)" | 2026-12-08 | `engine.py review` |
| R-06 | the colour flag on a document: mark on DocumentDetails, the six MARKS, the Flag chips on the edit page, the flag beside the star on the sheet, the Flag icon | nothing: the star marks a favourite and the categories sort the rest | remove flags completely | 2026-12-15 | `engine.py review` |
| R-07 | the dossier look of a space: the spine strip with its rivets (color.bg.spine), the two elastic bands over the right corners (Modifier.elastics, color.border.elastic), the white label window on the cover, the binder's rings on the page inside (Modifier.rings) and the Dossier doodle | a pressboard file folder per family (FileFolder in core/ui Folder.kt): the back cover's tab with the name on a white sticker, the papers' edges above a lower front cover with the board's grain and a soft shadow, the counts on a sticker; inside, the cover with the search, the dividers and a plain page; the Folder doodle on empty pages | i still dont like the folder design. Its like its drawn from ai which it is. THrow me 2-3 more designs that are more realistic but still be able to be colored like now; then picked A. File folder with a tab over a wallet with button and string and binders on a shelf | 2026-12-16 | `engine.py review` |

- Before you add a control, label, line, color treatment, flow or component, compare it with this table. A match means stop and ask the owner.
- An audit, research note or reference product that shows a removed thing is out of date on that point: keep what replaced it.
- No row takes away an accessibility floor, whatever it is called: focus rings, labels, alt text, reduced motion, contrast and target sizes stay.
- Record a new removal the day it happens: `engine.py removed add "<what>" --why "<their words>" --instead "..." --pattern "<regex>"`.

## Motion

> Zoom: sketch (0 of 3), 1 decision in this area. To zoom in, answer Q-motion-01.
<!-- od:zoom area=motion level=0 -->

**Most movements take 200ms.** They turn into fades when a person asks for less motion.
Designers: motion system: duration, easing, springs · Code: `motion.duration.*, motion.easing.*`

<details><summary>More</summary>

**Intent.** Energy 35/100: the duration multiplier x0.94 scales the extra step (standards fix medium, long). Standard easing `cubic-bezier(0.77, 0, 0.175, 1)`, enter `cubic-bezier(0.23, 1, 0.32, 1)`, exit `cubic-bezier(0.23, 1, 0.32, 1)`. Spatial spring: damping 1.0, stiffness 246.7 (Apple duration 0.4s, bounce 0.0; web `linear()` sample over 590ms).

| Token | Value | Note |
|---|---|---|
| `motion.duration.instant` | 0ms | set by house standard STD-when-to-animate-05 |
| `motion.duration.micro` | 100ms | set by house standard STD-easing-duration-07 |
| `motion.duration.short` | 150ms | set by house standard STD-easing-duration-07 |
| `motion.duration.medium` | 200ms | set by house standard STD-easing-duration-07 |
| `motion.duration.long` | 250ms | set by house standard STD-easing-duration-07 |
| `motion.duration.extra` | 660ms | illustrative and marketing motion only, never UI (STD-easing-duration-06) |
| `motion.duration.medium-exit` | 160ms | derived: about 0.8 x medium |
| `motion.duration.long-exit` | 200ms | derived: about 0.8 x long |
| `motion.duration.drawer` | 500ms | set by house standard STD-enter-exit-origin-41 |
| `motion.duration.loader-loop` | 1000ms | your value |
| `motion.duration.modal` | 250ms | set by house standard STD-enter-exit-origin-11 |
| `motion.duration.reduced-fade` | 200ms | set by house standard STD-accessibility-motion-02 |
| `motion.duration.reveal` | 600ms | set by house standard STD-enter-exit-origin-26 |
| `motion.duration.stagger` | 50ms | set by house standard STD-enter-exit-origin-13 |
| `motion.duration.toast` | 400ms | set by house standard STD-components-toasts-drawers-07 |
| `motion.duration.tooltip` | 125ms | set by house standard STD-enter-exit-origin-09 |

- Exits are derived, not set on their own: each is about 20% shorter than the entrance in force (medium-exit 160ms from medium 200ms, long-exit 200ms from long 250ms; STD-easing-duration-11). Change an entrance and its exit follows. Linear easing only for spinners and progress.
- Reduced motion (`prefers-reduced-motion` or `data-motion="reduced"`): travel becomes opacity, feedback stays, `motion.transition.move` is 0ms.
- Springs are stored as damping and stiffness in `$extensions.opendesigner.spring` because DTCG 2025.10 has no spring type.
- Haptics: medium intensity where the platform has them; sound: hook H-sound is pending.

Decisions: D-0006 (34 values, standards), D-0022 (overrides.motion.duration.loader-loop).

</details>

## Modes and Themes

> Zoom: defined (2 of 3), 2 decisions in this area. To zoom in, answer Q-theme-02, Q-theme-04.
<!-- od:zoom area=modes level=2 -->

**The system has light and dark color modes, three spacing densities and a reduced-motion mode.**
Designers: modes: light, dark, density, motion · Code: `resolver modifiers, Figma collection modes`

<details><summary>More</summary>

**Your answers here** (each one either sets tokens or is a rule for this section):
- Should the app have light and dark modes that follow the device, or just one mode? **Light and dark, matching the device setting** (assumed; tokens; Q-theme-01)
- Will other brands, products or clients put their own look on this system? **Several of our own brands on one shared base** (chosen; a rule here; Q-theme-03)

**Intent.** Modes live in the DTCG resolver (`opendesigner/tokens/opendesigner.resolver.json`); modifiers are orthogonal, so no two set the same token.

| Modifier | Contexts | Default |
|---|---|---|
| theme | light, dark | light |
| density | spacious, comfortable, compact | comfortable |
| motion | standard, reduced | standard |

- Web: `prefers-color-scheme` with a `[data-theme]` override; `[data-density]`; `prefers-reduced-motion` with `[data-motion]` (see `opendesigner/build/css/tokens.css`).
- High-contrast themes are not generated; set `raw.contrastTarget` to AAA for 7:1 text everywhere.
- A second brand or a client re-skin may override the color primitives and `color.bg.brand`; semantic names never change.

Decisions: D-0004 (answers.Q-theme-01), D-0060 (answers.Q-theme-03).

</details>

## Iconography and Imagery

> Zoom: sketch (0 of 3), 0 decisions in this area. To zoom in, answer Q-icon-01, Q-icon-02, Q-icon-06.
<!-- od:zoom area=iconography level=0 -->

**Icons are 20px by default.** The logo, photos and custom icons come from a person, not from the engine.
Designers: icon system: style, sizes, color · Code: `size.icon.*, icon.stroke.*, color.icon.*`

<details><summary>More</summary>

**Intent.** Default icon size 20px; sizes 16/20/24 pair with 14/16/20px text. Stroke follows the label weight: 1.5px at 16, 2.0px at 20, 2.5px at 24. Rest style: outline.

| Asset | Hook | Status |
|---|---|---|
| Logo and marks | H-logo | pending |
| Favicon set | H-favicon | pending |
| App icon | H-appicon | pending |
| Custom icons | H-icons | pending |
| Illustration | H-illus | pending |
| Photography | H-photo | pending |
| Motifs and brand shapes | H-motif | pending |

- Placeholders are labelled as placeholders. A generated stand-in is never shown as a finished brand asset.
- Icon-only buttons need an accessible name and a hit area of `size.target.min`.

Decisions: none recorded yet; values are defaults from references/levers.json.

</details>

## Content and Voice

> Zoom: sketch (0 of 3), 0 decisions in this area. To zoom in, answer Q-voice-01, Q-voice-02, Q-voice-03.
<!-- od:zoom area=content level=0 -->

**Words stay plain and short, and every button says what it does.**
Designers: content: voice, tone, microcopy · Code: `DESIGN.md Content and Voice section`

<details><summary>More</summary>

**Intent.** Draft: voice guidance level **short** (Brand presence 50); **sentence-case**; contractions **allowed** (Warmth 50). Voice guide hook H-voice: pending.

- Buttons say what they do in two to four words; errors say what happened and how to fix it.
- Reading level: plain language; avoid jargon in UI copy.
- Word list: not recorded yet (Q-voice-03).

Decisions: none recorded yet; values are defaults from references/levers.json.

</details>

<!-- od:keep -->
**Voice: a label on a box.** Short, plain, careful with a family's papers, written by hand in Greek and English, never translated word for word. Every string is a resource (EN and EL keys identical, only `app_name` stays English); no sentence glued from parts, no words inside pictures. A family's shared place is called a "space" ("New space") in both languages; only the look says folder. Panos decided it on 2026-12-06 ("Keep the word space", card, 11:49 UTC; note N-01 in opendesigner/RULES.md). Buttons say what they do, Settings is called Settings, and a top bar holds three buttons at most.
<!-- /od:keep -->

## Accessibility

> Zoom: sketch (0 of 3), 0 decisions in this area. To zoom in, answer Q-aud-02, Q-aud-03, Q-aud-04.
<!-- od:zoom area=accessibility level=0 -->

**Text passes WCAG 2.2 AA contrast in every mode, and focus is always visible.**
Designers: WCAG 2.2 AA target · Code: `raw.contrastTarget`

<details><summary>More</summary>

**Your answers here** (each one either sets tokens or is a rule for this section):
- Who uses it, and how often: all day for work, often, or now and then on the go? **Often, in an everyday app** (reference; tokens; Q-aud-01)

**Intent.** Standard: WCAG 2.2 AA. APCA is reported as advice only.

**The system guarantees:**
- text and edge contrast in every mode
- visible focus (2px ring, 2px offset, 3:1)
- minimum target sizes for each kind of input
- a reduced-motion mode
- rem-based type, so text scales to 200%
- text on colored fills chosen automatically

**Product teams own:** accessible names and labels, alt text, reading and focus order, and never using color alone. Also: clear error messages, dialogs that can be closed, no pre-checked consent boxes, and captions for media.

**Test on each platform:**
- keyboard only
- a screen reader (VoiceOver, NVDA or TalkBack)
- 200% zoom
- forced colors (Windows High Contrast)
- reduced motion
- touch on a phone, for every surface that allows touch

Decisions: none recorded yet; values are defaults from references/levers.json.

</details>

## Platforms and Devices

> Zoom: sketch (0 of 3), 1 decision in this area. To zoom in, answer Q-plat-05, Q-plat-10, Q-plat-08.
<!-- od:zoom area=platforms level=0 -->

**It runs on web, android, and each platform keeps its own navigation.**
Designers: target platforms · Code: `raw.platforms; size.target.min`

<details><summary>More</summary>

**Your answers here** (each one either sets tokens or is a rule for this section):
- Where will it run first: web, iOS, Android or desktop? **Web, Android** (assumed; tokens; Q-plat-01)

**Intent.** Platforms: web, android. Inputs: pointer, touch. Brand presence 50: each platform keeps its own shapes and materials: no; each platform keeps its own body text size: no.

- Navigation, back, sheets and pickers stay native on every platform (DC-L10-02).
- Code files in `opendesigner/build/`: css, tailwind, compose (each uses the same token names, and Figma code syntax matches them). Not written for these platforms: swift (`engine.py export --format <name>` writes one).
- Fonts by platform: text: Inter (open licence or system font: web, apps and self-hosting); display: Literata: licensed for web, apps, self-hosting.

Decisions: D-0003 (answers.Q-plat-01).

</details>

## Decisions

**64 decisions so far.** Each one says who set it and why.
Designers: decision history with reasons · Code: `opendesigner/decisions.md`

<details><summary>More</summary>

Your own decisions first (the newest value per path), then your changes to standards, then one row per standards batch. Full log: [opendesigner/decisions.md](opendesigner/decisions.md).

| Id | Path | Value | Set by | Reason |
|---|---|---|---|---|
| D-0002 | `context.product` | "A family document vault for Android." | assumed | read from the first paragraph of README.md; say if that's wrong |
| D-0003 | `answers.Q-plat-01` | ["web", "android"] | assumed | read from the files (HTML pages, an Android project); say if that's wrong |
| D-0004 | `answers.Q-theme-01` | "system-light-dark" | assumed | read from prefers-color-scheme: dark in firebase/hosting/index.html; say if that's wrong |
| D-0005 | `answers.Q-scope-07` | "near-launch" | assumed | read from the repo: code and deploy settings (.github/workflows/build.yml), but no released version yet; say if that's wrong |
| D-0007 | `answers.Q-scope-06` | "operate" | reference | App screens where a family keeps its documents together; nothing on these screens sells |
| D-0008 | `answers.Q-aud-01` | "regular" | reference | An everyday app used often, on a phone: body text 16 sp and 40 to 48 dp controls, as the code has |
| D-0009 | `answers.Q-brand-02` | "sig-device" | chosen | Panos picked the family document box over a bank vault and a passport wallet: people recognise it by the kraft lid, the strap over the corner, the folder... |
| D-0010 | `answers.Q-color-01` | "keep-hex" | reference | The palette is tuned by hand in core/ui Color.kt and kept at 4.5:1 by ColorContrastTest |
| D-0011 | `answers.Q-shape-01` | "subtle" | reference | Corners of cardboard and card: nearly square, as Theme.kt has |
| D-0012 | `raw.brandColor` | "#A8556B" | chosen | The mauve of the Vault piece is the lead colour of every action (primary in Color.kt), on the paper of the AnyKind palette by day and on the ink of the... |
| D-0013 | `raw.neutralBase` | "#F7F7FA" | reference | The paper of the AnyKind web palette, the table the box sits on by day |
| D-0014 | `raw.darkBase` | "#171A21" | reference | The ink of the AnyKind logos, the table at night |
| D-0015 | `raw.displayFace` | "Literata" | reference | Headings in Literata, as in every AnyKind app since his guide Giving AnyKind Apps Character; bundled, with Greek |
| D-0016 | `raw.textFace` | "Inter" | reference | Body text in Inter, bundled, with Greek |
| D-0017 | `raw.fontLicence` | {"web": true, "app": true, "selfHost": true} | reference | Both faces are under the OFL, shipped whole in core/ui with their licence texts |
| D-0018 | `radius.control` | 4 | reference | A box, a tab and a thumbnail: Theme.kt small shape, 4 dp |
| D-0019 | `radius.container` | 6 | reference | A folder and a note: Theme.kt medium shape, 6 dp |
| D-0020 | `radius.overlay` | 16 | reference | The floating button: Theme.kt large shape, 16 dp; dialogs and sheets take 20 |
| D-0021 | `size.page.max` | {"value": 840, "unit": "px"} | reference | Content stops at 840 dp on wide screens, the AnyKind review rule, as pageWidth() in Components.kt has |
| D-0022 | `motion.duration.loader-loop` | {"value": 1000, "unit": "ms"} | chosen | One loop of the loader, and how long a fresh start shows it: Motion.LOADER_LOOP |
| D-0023 | `color.bg.kraft` | {"colorSpace": "srgb", "components": [0.7843, 0.6549, 0.4784], "hex": "#c8a77a"} | reference | The cardboard of a family's box: DayKraft in Color.kt. Nothing is written on it; the label is a white strip |
| D-0024 | `dark:color.bg.kraft` | {"colorSpace": "srgb", "components": [0.3608, 0.2941, 0.2], "hex": "#5c4b33"} | reference | The same cardboard at night, dark enough to sit on the ink: NightKraft |
| D-0025 | `color.border.kraft-edge` | {"colorSpace": "srgb", "components": [0.6627, 0.5294, 0.3373], "hex": "#a98756"} | reference | The shadow under the edge of a lid, and the seam of a closed box |
| D-0026 | `dark:color.border.kraft-edge` | {"colorSpace": "srgb", "components": [0.2471, 0.2, 0.1412], "hex": "#3f3324"} | reference | The lid's shadow at night |
| D-0027 | `color.bg.folder` | {"colorSpace": "srgb", "components": [0.9529, 0.9137, 0.8235], "hex": "#f3e9d2"} | reference | A manila folder, one per document: surfaceVariant and secondaryContainer in Color.kt. Mauve text never sits on it (4.17:1); mauve icons do (3:1 floor) |
| D-0028 | `dark:color.bg.folder` | {"colorSpace": "srgb", "components": [0.1725, 0.1882, 0.2235], "hex": "#2c3039"} | reference | A folder at night, a shade above the table |
| D-0029 | `removed.R-01` | "ruled notepad lines behind every screen (Modifier.ruledPaper, PaperScroll)" | chosen (locked) | the lines on the list is for this app and should not be a part of the other apps |
| D-0030 | `removed.R-02` | "spaces as floating bubbles (SpaceBubble, FLOAT_PERIOD, FLOAT_REACH)" | chosen (locked) | 3) A |
| D-0031 | `removed.R-03` | "the notepad palette copied from List Anything: paper #F7F0DD, ballpoint blue #173B9C, pad yellow #FFCB2E, margin red #C23420" | chosen (locked) | 2) A |
| D-0032 | `removed.R-04` | "cut-paper corners of 6, 10, 14 and 20 dp, and the yellow sticky-note cards" | chosen (locked) | 1) A |
| D-0033 | `profile.handoff` | "yes" | chosen | Panos chose Yes, write the note on the decision card of 2026-12-06 01:13 UTC |
| D-0035 | `size.strap.stroke` | {"value": 3, "unit": "px"} | chosen | the elastic strap's line, and the rule on a box label |
| D-0036 | `size.strap.reach` | {"value": 44, "unit": "px"} | chosen | how far the strap comes down the side of a folder card |
| D-0037 | `size.strap.reach.lg` | {"value": 56, "unit": "px"} | chosen | how far the strap comes down the side of a box or its lid |
| D-0038 | `size.tab.open` | {"value": 36, "unit": "px"} | chosen | the open folder's tab stands taller than the others (size.control.sm) |
| D-0039 | `space.inset.tab` | {"value": 14, "unit": "px"} | chosen | the sides of a folder tab, and the top of the lid under its strap |
| D-0040 | `size.box.lid` | {"value": 28, "unit": "px"} | chosen | the depth of a box's lid above its label |
| D-0041 | `size.loader` | {"value": 88, "unit": "px"} | assumed | the loader on a blank screen, and the badge of an empty state |
| D-0042 | `size.logo.signin` | {"value": 104, "unit": "px"} | assumed | the app logo on the sign-in screen |
| D-0043 | `size.spinner.button` | {"value": 18, "unit": "px"} | assumed | the progress ring inside a busy button |

20 more in the full log.

</details>

## Open Items

**These parts are still defaults, guesses, or waiting for a person.**

- Still defaults (zoom 0, sketch): Colors, Typography, Layout, Elevation & Depth, Components, Motion, Iconography and Imagery, Content and Voice, Accessibility, Platforms and Devices
- Assets not final: Logo, wordmark, symbol, lockups (H-logo): pending; App icon (H-appicon): pending; Favicon set (H-favicon): pending; Custom icons, pictograms, spot icons (H-icons): pending; Illustration, characters, empty-state art (H-illus): pending; Photography and art direction (H-photo): pending; Brand typeface files (H-type): pending; Fixed brand colors (H-color): pending; Motion signature and rich media (H-motion): pending; Graphic devices, patterns, textures, brand gradients, signature shape (H-motif): pending; UI sounds and sonic logo (H-sound): pending; Custom haptic patterns (H-haptic): pending; Voice and tone guide (H-voice): pending; Brand guidelines PDF (H-brandbook): pending
- Answers taken on assumption or delegated: context.product (assumed), answers.Q-plat-01 (assumed), answers.Q-theme-01 (assumed), answers.Q-scope-07 (assumed), overrides.size.loader (assumed), overrides.size.logo.signin (assumed), overrides.size.spinner.button (assumed), overrides.size.preview.min (assumed), overrides.size.preview.max (delegated), overrides.size.qr (assumed), overrides.size.field.max (assumed), overrides.size.icon.hero (assumed), overrides.dark:color.bg.pressboard (delegated), overrides.dark:color.bg.spine (delegated)
- Waivers: none.
- Licence risks: none found.
- Validation: 0 errors, 1 warnings.

## For Agents

**AI agents: read this file and the tokens before you change any screen.**

1. Before any visual work, read this file, PRODUCT.md and `opendesigner/tokens/` (start at `opendesigner/tokens/opendesigner.resolver.json`).
2. Use tokens, never raw values: CSS `var(--ds-...)`, Tailwind classes from `opendesigner/build/tailwind/theme.css`. In Compose: colors from `LocalDsColors.current` (provide `DsLightColors` or `DsDarkColors`), then `DsSpace`, `DsType` and `DsMotion`.
3. Do not change a locked decision without asking the owner. Keep new screens inside the taste card at the top of the Overview, and never add anything on its Never list without asking.
4. To change the system: `engine.py set <path> <value> --why "..."`, then `engine.py generate`, `engine.py validate`, `engine.py design-md`.
5. To extend: add a decision (never hand-edit tokens or this file). Keep semantic names the same across modes. Deprecate instead of deleting.
6. Every build: open a round (`engine.py ledger start "<what>" --items ...`), build from the tokens, run `engine.py review`, check the rendered page with opendesigner-review and show screenshots at phone and desktop width, mark each ledger item done or waived (with the owner's words), then re-read this file.
7. Status colours (success, warning, danger, info) carry one meaning each and never alone: follow Status and Feedback above (`opendesigner/build/status.json` holds the same map). After every action, show what happened as it says.
8. Follow the Standards section. Change a standard only when the person explicitly asks: `engine.py standard override <id> --why "<their words>"`.
9. Never bring back anything in Removed on Purpose. Only the owner can: `engine.py removed restore <id> --why "<their words>"`.

**Tailwind v4 classes** (one import: `@import "tailwindcss"; @import "<path>/opendesigner/build/tailwind/theme.css";`; Tailwind's default colors, text sizes, radii and shadows are switched off, so only these exist). They need a Tailwind build that imports that file. In plain HTML with no build step, use the CSS name beside each class from `opendesigner/build/css/tokens.css`; never load Tailwind from a CDN script. Each row is one token under its two names:

| Area | Tailwind class | Plain CSS (no build step) |
|---|---|---|
| Color | `bg-action-primary` | `var(--ds-color-bg-action-primary)` |
| Color | `hover:bg-action-primary-hover` | `var(--ds-color-bg-action-primary-hover)` |
| Color | `active:bg-action-primary-pressed` | `var(--ds-color-bg-action-primary-pressed)` |
| Color | `text-on-action` | `var(--ds-color-text-on-action)` |
| Color | `bg-surface-base` | `var(--ds-color-surface-base)` |
| Color | `bg-surface-raised` | `var(--ds-color-surface-raised)` |
| Color | `text-fg-primary` | `var(--ds-color-text-primary)` |
| Color | `text-fg-secondary` | `var(--ds-color-text-secondary)` |
| Color | `text-fg-link` | `var(--ds-color-text-link)` |
| Color | `border-line-subtle` | `var(--ds-color-border-subtle)` |
| Color | `border-line-input` | `var(--ds-color-border-input)` |
| Color | `outline-line-focus` | `var(--ds-color-border-focus)` |
| Color | `bg-danger-bold` | `var(--ds-color-bg-danger-bold)` |
| Layout | `p-inset-md` | `var(--ds-space-inset-md)` |
| Layout | `gap-stack-md` | `var(--ds-space-stack-md)` |
| Layout | `gap-inline-sm` | `var(--ds-space-inline-sm)` |
| Layout | `h-control-md` | `var(--ds-size-control-md)` |
| Layout | `size-icon-md` | `var(--ds-size-icon-md)` |
| Layout | `min-h-target-min` | `var(--ds-size-target-min)` |
| Shape | `rounded-control` | `var(--ds-radius-control)` |
| Shape | `rounded-container` | `var(--ds-radius-container)` |
| Shape | `rounded-overlay` | `var(--ds-radius-overlay)` |
| Shape | `rounded-full` | `var(--ds-radius-full)` |
| Elevation | `shadow-raised` | `var(--ds-elevation-raised)` |
| Elevation | `shadow-floating` | `var(--ds-elevation-floating)` |
| Elevation | `shadow-overlay` | `var(--ds-elevation-overlay)` |
| Type | `text-body-md` | `.ds-text-body-md` (a text style class) |
| Type | `text-label-lg` | `.ds-text-label-lg` (a text style class) |
| Type | `text-title-md` | `.ds-text-title-md` (a text style class) |
| Type | `text-headline-md` | `.ds-text-headline-md` (a text style class) |
| Motion | `transition-feedback` | `var(--ds-motion-transition-feedback-duration)` and `var(--ds-motion-transition-feedback-easing)` |
| Motion | `ease-enter` | `var(--ds-motion-easing-enter)` |
| Motion | `ease-exit` | `var(--ds-motion-easing-exit)` |
| Motion | `ease-hover` | `var(--ds-motion-easing-hover)` |

<!-- od:keep -->
**How Vault Anything uses this system (read before the generic list below).** This is an Android app in Compose; the Tailwind and CSS tables are exports nobody consumes yet. In code: colours from `MaterialTheme.colorScheme` (not `DsColors`), type from `MaterialTheme.typography` (Literata headings, Inter body, both bundled), shapes from `MaterialTheme.shapes`, durations from `Motion` in `core/ui/.../theme/Motion.kt` (the same figures as the motion tokens), the folder's details from `Folder.kt`. Spacing, sizes and corners come from `DsSpace` in the Compose export `opendesigner/build/compose/DesignTokens.kt`, which `core/ui/build.gradle.kts` adds as a static source directory (`androidComponents.onVariants`, as in List Anything); the sizes the box look needed are decisions D-0034 to D-0049, the folder's D-0063 and D-0064. The lines `engine.py review` still lists are the palette's own hex values in Color.kt, the logo tile and the two font families, kept on purpose. A raw value kept on purpose carries `od-ignore: <why>` and Panos's yes. His standing rules for the whole family are in the AnyKind apps skill; what is List Anything's alone is not copied here.
<!-- /od:keep -->
