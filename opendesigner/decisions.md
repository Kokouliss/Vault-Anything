# Decisions

Append-only, ADR-style (spec 7.9): one entry per decision, newest last. A later entry for the same path supersedes an earlier one; nothing is edited or deleted. set_by is chosen, confirmed_default, auto_default, assumed, delegated, reference, asset or standard.

## D-0001 · init with defaults
- set_by: auto_default · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: Start of the design system; every default traces to references/levers.json.

## D-0002 · context.product = "A family document vault for Android."
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: read from the first paragraph of README.md; say if that's wrong
- previous value: ""

## D-0003 · answers.Q-plat-01 = ["web", "android"]
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: read from the files (HTML pages, an Android project); say if that's wrong
- also set: raw.platforms = ["web", "android"] (from Q-plat-01)

## D-0004 · answers.Q-theme-01 = "system-light-dark"
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: read from prefers-color-scheme: dark in firebase/hosting/index.html; say if that's wrong
- also set: raw.flags.darkMode = true (from Q-theme-01)
- also set: raw.defaultTheme = "system" (from Q-theme-01)

## D-0005 · answers.Q-scope-07 = "near-launch"
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: read from the repo: code and deploy settings (.github/workflows/build.yml), but no released version yet; say if that's wrong

## D-0006 · House standards v4: 314 applied
- set_by: standard · locked: yes · date: 2026-12-06 · supersedes: none · source_ref: standards.json v4
- reason: OpenDesigner's house standards (sources marked non-negotiable) are applied without asking and locked. Change one only when the person asks: engine.py standard override <id> --why "<their words>".
- <details><summary>314 standards</summary> STD-when-to-animate-01, STD-when-to-animate-03, STD-when-to-animate-04, STD-when-to-animate-05, STD-when-to-animate-06, STD-when-to-animate-07, STD-when-to-animate-08, STD-when-to-animate-09, STD-when-to-animate-10, STD-when-to-animate-11, STD-when-to-animate-13, STD-when-to-animate-14, STD-when-to-animate-15, STD-when-to-animate-16, STD-when-to-animate-17, STD-when-to-animate-20, STD-when-to-animate-22, STD-easing-duration-01, STD-easing-duration-02, STD-easing-duration-03, STD-easing-duration-06, STD-easing-duration-07, STD-easing-duration-09, STD-easing-duration-10, STD-easing-duration-11, STD-easing-duration-12, STD-easing-duration-13, STD-easing-duration-15, STD-easing-duration-17, STD-easing-duration-19, STD-enter-exit-origin-01, STD-enter-exit-origin-02, STD-enter-exit-origin-03, STD-enter-exit-origin-04, STD-enter-exit-origin-06, STD-enter-exit-origin-08, STD-enter-exit-origin-09, STD-enter-exit-origin-10, STD-enter-exit-origin-11, STD-enter-exit-origin-12, STD-enter-exit-origin-13, STD-enter-exit-origin-16, STD-enter-exit-origin-17, STD-enter-exit-origin-21, STD-enter-exit-origin-23, STD-enter-exit-origin-24, STD-enter-exit-origin-25, STD-enter-exit-origin-26, STD-enter-exit-origin-27, STD-enter-exit-origin-28, STD-enter-exit-origin-29, STD-enter-exit-origin-30, STD-enter-exit-origin-31, STD-enter-exit-origin-33, STD-enter-exit-origin-37, STD-enter-exit-origin-38, STD-enter-exit-origin-39, STD-enter-exit-origin-40, STD-enter-exit-origin-41, STD-enter-exit-origin-42, STD-enter-exit-origin-43, STD-enter-exit-origin-44, STD-springs-gestures-01, STD-springs-gestures-02, STD-springs-gestures-04, STD-springs-gestures-05, STD-springs-gestures-06, STD-springs-gestures-07, STD-springs-gestures-08, STD-springs-gestures-09, STD-springs-gestures-11, STD-springs-gestures-12, STD-springs-gestures-13, STD-springs-gestures-14, STD-springs-gestures-15, STD-springs-gestures-16, STD-springs-gestures-17, STD-springs-gestures-18, STD-springs-gestures-19, STD-springs-gestures-20, STD-springs-gestures-21, STD-springs-gestures-25, STD-springs-gestures-26, STD-springs-gestures-28, STD-springs-gestures-30, STD-springs-gestures-34, STD-springs-gestures-39, STD-springs-gestures-41, STD-springs-gestures-42, STD-springs-gestures-45, STD-springs-gestures-59, STD-springs-gestures-60, STD-springs-gestures-61, STD-springs-gestures-63, STD-performance-properties-01, STD-performance-properties-02, STD-performance-properties-06, STD-performance-properties-09, STD-performance-properties-10, STD-performance-properties-11, STD-performance-properties-12, STD-performance-properties-13, STD-performance-properties-14, STD-performance-properties-15, STD-performance-properties-16, STD-performance-properties-17, STD-performance-properties-18, STD-performance-properties-19, STD-performance-properties-20, STD-performance-properties-24, STD-performance-properties-25, STD-accessibility-motion-01, STD-accessibility-motion-02, STD-accessibility-motion-05, STD-accessibility-motion-06, STD-accessibility-motion-07, STD-accessibility-motion-08, STD-accessibility-motion-09, STD-accessibility-motion-10, STD-accessibility-motion-11, STD-accessibility-motion-12, STD-accessibility-motion-13, STD-accessibility-motion-15, STD-accessibility-motion-16, STD-accessibility-motion-17, STD-accessibility-motion-18, STD-accessibility-motion-20, STD-accessibility-motion-23, STD-accessibility-motion-24, STD-accessibility-motion-26, STD-accessibility-motion-27, STD-components-toasts-drawers-03, STD-components-toasts-drawers-07, STD-components-toasts-drawers-08, STD-components-toasts-drawers-10, STD-components-toasts-drawers-11, STD-components-toasts-drawers-12, STD-components-toasts-drawers-13, STD-components-toasts-drawers-14, STD-components-toasts-drawers-15, STD-components-toasts-drawers-16, STD-components-toasts-drawers-17, STD-components-toasts-drawers-18, STD-components-toasts-drawers-25, STD-components-toasts-drawers-29, STD-components-toasts-drawers-30, STD-components-toasts-drawers-33, STD-components-toasts-drawers-34, STD-components-toasts-drawers-37, STD-components-toasts-drawers-40, STD-components-toasts-drawers-44, STD-components-toasts-drawers-45, STD-components-toasts-drawers-48, STD-components-toasts-drawers-60, STD-components-toasts-drawers-65, STD-components-toasts-drawers-72, STD-components-toasts-drawers-77, STD-mobile-touch-02, STD-mobile-touch-03, STD-mobile-touch-05, STD-mobile-touch-06, STD-mobile-touch-07, STD-mobile-touch-08, STD-mobile-touch-09, STD-mobile-touch-10, STD-mobile-touch-11, STD-mobile-touch-13, STD-mobile-touch-14, STD-mobile-touch-15, STD-mobile-touch-16, STD-mobile-touch-17, STD-mobile-touch-18, STD-mobile-touch-19, STD-mobile-touch-20, STD-mobile-touch-21, STD-mobile-touch-24, STD-mobile-touch-28, STD-mobile-touch-30, STD-mobile-touch-33, STD-mobile-touch-34, STD-mobile-touch-35, STD-mobile-touch-36, STD-mobile-touch-37, STD-mobile-touch-38, STD-mobile-touch-41, STD-mobile-touch-42, STD-mobile-touch-48, STD-mobile-touch-51, STD-mobile-touch-60, STD-mobile-touch-61, STD-mobile-touch-62, STD-mobile-touch-67, STD-mobile-touch-70, STD-visual-details-01, STD-visual-details-02, STD-visual-details-03, STD-visual-details-04, STD-visual-details-05, STD-visual-details-06, STD-visual-details-07, STD-visual-details-08, STD-visual-details-09, STD-visual-details-10, STD-visual-details-11, STD-visual-details-13, STD-visual-details-14, STD-visual-details-15, STD-visual-details-16, STD-visual-details-17, STD-visual-details-18, STD-visual-details-19, STD-visual-details-20, STD-visual-details-21, STD-visual-details-24, STD-visual-details-25, STD-visual-details-26, STD-visual-details-27, STD-visual-details-28, STD-visual-details-29, STD-visual-details-30, STD-visual-details-31, STD-visual-details-32, STD-visual-details-33, STD-visual-details-34, STD-visual-details-35, STD-visual-details-36, STD-visual-details-37, STD-visual-details-38, STD-visual-details-39, STD-visual-details-40, STD-visual-details-41, STD-visual-details-42, STD-visual-details-43, STD-visual-details-44, STD-visual-details-45, STD-visual-details-46, STD-visual-details-47, STD-visual-details-48, STD-visual-details-49, STD-visual-details-50, STD-visual-details-51, STD-visual-details-55, STD-visual-details-56, STD-visual-details-57, STD-visual-details-59, STD-visual-details-64, STD-process-review-taste-01, STD-process-review-taste-02, STD-process-review-taste-03, STD-process-review-taste-04, STD-process-review-taste-05, STD-process-review-taste-06, STD-process-review-taste-07, STD-process-review-taste-08, STD-process-review-taste-09, STD-process-review-taste-10, STD-process-review-taste-11, STD-process-review-taste-12, STD-process-review-taste-13, STD-process-review-taste-14, STD-process-review-taste-15, STD-process-review-taste-16, STD-process-review-taste-17, STD-process-review-taste-18, STD-process-review-taste-19, STD-process-review-taste-20, STD-process-review-taste-21, STD-process-review-taste-22, STD-process-review-taste-23, STD-process-review-taste-24, STD-process-review-taste-25, STD-process-review-taste-26, STD-process-review-taste-27, STD-process-review-taste-28, STD-process-review-taste-29, STD-process-review-taste-30, STD-process-review-taste-31, STD-process-review-taste-32, STD-process-review-taste-33, STD-process-review-taste-34, STD-process-review-taste-35, STD-process-review-taste-36, STD-process-review-taste-37, STD-process-review-taste-38, STD-process-review-taste-39, STD-process-review-taste-40, STD-process-review-taste-41, STD-process-review-taste-42, STD-process-review-taste-43, STD-process-review-taste-44, STD-process-review-taste-45, STD-process-review-taste-46, STD-process-review-taste-47, STD-process-review-taste-48, STD-process-review-taste-49, STD-process-review-taste-50, STD-process-review-taste-51, STD-process-review-taste-52, STD-process-review-taste-53, STD-process-review-taste-54, STD-process-review-taste-55, STD-process-review-taste-56, STD-process-review-taste-57, STD-process-review-taste-58, STD-process-review-taste-59, STD-process-review-taste-60, STD-process-review-taste-62, STD-process-review-taste-63, STD-process-review-taste-64, STD-process-review-taste-65, STD-process-review-taste-66, STD-process-review-taste-67, STD-visual-details-65, STD-visual-details-66</details>
- STD-when-to-animate-01: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-03: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-04: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-05: motion.duration.instant = 0ms
- STD-when-to-animate-06: followed; it sets no values (DESIGN.md and review carry it)
- STD-when-to-animate-07: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-08: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-09: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-10: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-11: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-13: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-14: followed; it sets no values (DESIGN.md and review carry it)
- STD-when-to-animate-15: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-16: followed; it sets no values
- STD-when-to-animate-17: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-20: followed; it sets no values (DESIGN.md carries it)
- STD-when-to-animate-22: followed; it sets no values
- STD-easing-duration-01: motion.easing.linear = [0, 0, 1, 1]
- STD-easing-duration-01: motion.easing.hover = [0.25, 0.1, 0.25, 1]
- STD-easing-duration-02: motion.easing.enter = [0.23, 1, 0.32, 1]
- STD-easing-duration-02: motion.easing.exit = [0.23, 1, 0.32, 1]
- STD-easing-duration-02: motion.easing.standard = [0.77, 0, 0.175, 1]
- STD-easing-duration-03: followed; it sets no values (DESIGN.md and review carry it)
- STD-easing-duration-06: followed; it sets no values (DESIGN.md and review carry it)
- STD-easing-duration-07: motion.duration.micro = 100ms
- STD-easing-duration-07: motion.duration.short = 150ms
- STD-easing-duration-07: motion.duration.medium = 200ms
- STD-easing-duration-07: motion.duration.long = 250ms
- STD-easing-duration-09: followed; it sets no values (DESIGN.md carries it)
- STD-easing-duration-10: followed; it sets no values (DESIGN.md carries it)
- STD-easing-duration-11: followed; it sets no values (DESIGN.md carries it)
- STD-easing-duration-12: followed; it sets no values (DESIGN.md carries it)
- STD-easing-duration-13: followed; it sets no values (DESIGN.md carries it)
- STD-easing-duration-15: followed; it sets no values (DESIGN.md carries it)
- STD-easing-duration-17: followed; it sets no values (DESIGN.md carries it)
- STD-easing-duration-19: followed; it sets no values
- STD-enter-exit-origin-01: motion.scale.enter = 0.95
- STD-enter-exit-origin-02: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-03: followed; it sets no values (DESIGN.md and review carry it)
- STD-enter-exit-origin-04: followed; it sets no values (DESIGN.md and review carry it)
- STD-enter-exit-origin-06: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-08: motion.duration.medium = 200ms
- STD-enter-exit-origin-08: motion.scale.enter = 0.95
- STD-enter-exit-origin-09: motion.duration.tooltip = 125ms
- STD-enter-exit-origin-09: motion.scale.enter-tooltip = 0.97
- STD-enter-exit-origin-10: motion.duration.instant = 0ms
- STD-enter-exit-origin-11: motion.duration.modal = 250ms
- STD-enter-exit-origin-11: motion.scale.enter-modal = 0.96
- STD-enter-exit-origin-12: motion.duration.modal = 250ms
- STD-enter-exit-origin-13: motion.duration.stagger = 50ms
- STD-enter-exit-origin-16: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-17: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-21: followed; it sets no values (DESIGN.md and review carry it)
- STD-enter-exit-origin-23: motion.duration.medium = 200ms
- STD-enter-exit-origin-24: followed; it sets no values (DESIGN.md and review carry it)
- STD-enter-exit-origin-25: followed; it sets no values (DESIGN.md and review carry it)
- STD-enter-exit-origin-26: motion.duration.reveal = 600ms
- STD-enter-exit-origin-27: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-28: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-29: motion.blur.crossfade = 2px
- STD-enter-exit-origin-30: followed; it sets no values (DESIGN.md and review carry it)
- STD-enter-exit-origin-31: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-33: followed; it sets no values (DESIGN.md and review carry it)
- STD-enter-exit-origin-37: followed; it sets no values
- STD-enter-exit-origin-38: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-39: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-40: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-41: motion.easing.drawer = [0.32, 0.72, 0, 1]
- STD-enter-exit-origin-41: motion.duration.drawer = 500ms
- STD-enter-exit-origin-42: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-43: followed; it sets no values (DESIGN.md carries it)
- STD-enter-exit-origin-44: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-01: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-02: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-04: motion.spring.spatial.dampingRatio = 1.0
- STD-springs-gestures-04: motion.spring.spatial.stiffness = 246.7
- STD-springs-gestures-05: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-06: motion.spring.momentum = {"dampingRatio": 0.8, "stiffness": 246.7, "mass": 1}
- STD-springs-gestures-07: followed; it sets no values (DESIGN.md and review carry it)
- STD-springs-gestures-08: motion.spring.sheet = {"dampingRatio": 0.8, "stiffness": 438.6, "mass": 1}
- STD-springs-gestures-09: motion.spring.rotation = {"dampingRatio": 0.8, "stiffness": 246.7, "mass": 1}
- STD-springs-gestures-11: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-12: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-13: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-14: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-15: followed; it sets no values (DESIGN.md and review carry it)
- STD-springs-gestures-16: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-17: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-18: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-19: motion.gesture.deceleration-rate = 0.998
- STD-springs-gestures-20: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-21: motion.gesture.dismiss-velocity = 0.11
- STD-springs-gestures-25: motion.gesture.rubberband-constant = 0.55
- STD-springs-gestures-26: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-28: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-30: motion.gesture.direction-threshold = 10px
- STD-springs-gestures-34: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-39: followed; it sets no values (DESIGN.md and review carry it)
- STD-springs-gestures-41: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-42: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-45: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-59: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-60: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-61: followed; it sets no values (DESIGN.md carries it)
- STD-springs-gestures-63: followed; it sets no values (DESIGN.md carries it)
- STD-performance-properties-01: followed; it sets no values (DESIGN.md and review carry it)
- STD-performance-properties-02: followed; it sets no values (DESIGN.md carries it)
- STD-performance-properties-06: followed; it sets no values (DESIGN.md and review carry it)
- STD-performance-properties-09: followed; it sets no values (DESIGN.md and review carry it)
- STD-performance-properties-10: followed; it sets no values (DESIGN.md and review carry it)
- STD-performance-properties-11: followed; it sets no values (DESIGN.md and review carry it)
- STD-performance-properties-12: followed; it sets no values (DESIGN.md carries it)
- STD-performance-properties-13: followed; it sets no values (DESIGN.md carries it)
- STD-performance-properties-14: followed; it sets no values (DESIGN.md carries it)
- STD-performance-properties-15: followed; it sets no values (DESIGN.md carries it)
- STD-performance-properties-16: followed; it sets no values (DESIGN.md carries it)
- STD-performance-properties-17: followed; it sets no values (DESIGN.md carries it)
- STD-performance-properties-18: followed; it sets no values (DESIGN.md and review carry it)
- STD-performance-properties-19: followed; it sets no values (DESIGN.md and review carry it)
- STD-performance-properties-20: followed; it sets no values (DESIGN.md and review carry it)
- STD-performance-properties-24: followed; it sets no values (DESIGN.md carries it)
- STD-performance-properties-25: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-01: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-02: raw.reducedMotion = "replace"
- STD-accessibility-motion-02: motion.duration.reduced-fade = 200ms
- STD-accessibility-motion-02: reduced:motion.transition.enter = {"duration": "{motion.duration.reduced-fade}", "delay": {"value": 0, "unit": "ms"}, "timingFunction": [0.25, 0.1, 0.25, 1]}
- STD-accessibility-motion-02: reduced:motion.transition.exit = {"duration": "{motion.duration.reduced-fade}", "delay": {"value": 0, "unit": "ms"}, "timingFunction": [0.25, 0.1, 0.25, 1]}
- STD-accessibility-motion-02: reduced:motion.transition.expand = {"duration": "{motion.duration.reduced-fade}", "delay": {"value": 0, "unit": "ms"}, "timingFunction": [0.25, 0.1, 0.25, 1]}
- STD-accessibility-motion-05: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-06: followed; it sets no values
- STD-accessibility-motion-07: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-08: followed; it sets no values (DESIGN.md and review carry it)
- STD-accessibility-motion-09: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-10: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-11: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-12: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-13: followed; it sets no values (DESIGN.md and review carry it)
- STD-accessibility-motion-15: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-16: followed; it sets no values (DESIGN.md and review carry it)
- STD-accessibility-motion-17: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-18: followed; it sets no values
- STD-accessibility-motion-20: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-23: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-24: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-26: followed; it sets no values (DESIGN.md carries it)
- STD-accessibility-motion-27: followed; it sets no values (DESIGN.md and review carry it)
- STD-components-toasts-drawers-03: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-07: motion.duration.toast = 400ms
- STD-components-toasts-drawers-07: motion.easing.toast = [0.25, 0.1, 0.25, 1]
- STD-components-toasts-drawers-08: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-10: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-11: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-12: component.toast.gap = 14px
- STD-components-toasts-drawers-13: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-14: component.toast.visible = 3
- STD-components-toasts-drawers-15: component.toast.duration = 4000ms
- STD-components-toasts-drawers-16: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-17: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-18: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-25: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-29: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-30: component.toast.offset.desktop = 32px
- STD-components-toasts-drawers-30: component.toast.offset.mobile = 16px
- STD-components-toasts-drawers-33: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-34: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-37: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-40: motion.easing.drawer = [0.32, 0.72, 0, 1]
- STD-components-toasts-drawers-44: motion.gesture.drag-lock-after-scroll = 100ms
- STD-components-toasts-drawers-45: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-48: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-60: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-65: followed; it sets no values
- STD-components-toasts-drawers-72: followed; it sets no values (DESIGN.md carries it)
- STD-components-toasts-drawers-77: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-02: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-03: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-05: motion.scale.press = 0.97
- STD-mobile-touch-05: motion.duration.micro = 100ms
- STD-mobile-touch-06: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-07: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-08: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-09: not mapped (size.target.touch: it would break a check the engine enforces: size.target.touch is 44px, below the 48px minimum)
- STD-mobile-touch-09: size.target.min = 44px
- STD-mobile-touch-10: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-11: font.size.input = 16px
- STD-mobile-touch-13: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-14: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-15: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-16: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-17: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-18: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-19: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-20: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-21: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-24: followed; it sets no values
- STD-mobile-touch-28: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-30: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-33: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-34: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-35: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-36: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-37: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-38: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-41: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-42: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-48: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-51: motion.spring.spatial.dampingRatio = 1.0
- STD-mobile-touch-60: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-61: followed; it sets no values (DESIGN.md and review carry it)
- STD-mobile-touch-62: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-67: followed; it sets no values (DESIGN.md carries it)
- STD-mobile-touch-70: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-01: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-02: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-03: followed; it sets no values (DESIGN.md and review carry it)
- STD-visual-details-04: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-05: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-06: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-07: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-08: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-09: followed; it sets no values (DESIGN.md and review carry it)
- STD-visual-details-10: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-11: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-13: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-14: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-15: followed; it sets no values (DESIGN.md and review carry it)
- STD-visual-details-16: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-17: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-18: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-19: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-20: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-21: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-24: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-25: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-26: followed; it sets no values (DESIGN.md and review carry it)
- STD-visual-details-27: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-28: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-29: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-30: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-31: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-32: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-33: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-34: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-35: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-36: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-37: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-38: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-39: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-40: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-41: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-42: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-43: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-44: followed; it sets no values
- STD-visual-details-45: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-46: followed; it sets no values
- STD-visual-details-47: followed; it sets no values
- STD-visual-details-48: followed; it sets no values
- STD-visual-details-49: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-50: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-51: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-55: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-56: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-57: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-59: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-64: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-01: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-02: followed; it sets no values
- STD-process-review-taste-03: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-04: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-05: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-06: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-07: followed; it sets no values
- STD-process-review-taste-08: followed; it sets no values
- STD-process-review-taste-09: followed; it sets no values
- STD-process-review-taste-10: followed; it sets no values
- STD-process-review-taste-11: followed; it sets no values
- STD-process-review-taste-12: followed; it sets no values
- STD-process-review-taste-13: followed; it sets no values
- STD-process-review-taste-14: followed; it sets no values
- STD-process-review-taste-15: followed; it sets no values
- STD-process-review-taste-16: followed; it sets no values
- STD-process-review-taste-17: followed; it sets no values
- STD-process-review-taste-18: followed; it sets no values
- STD-process-review-taste-19: followed; it sets no values
- STD-process-review-taste-20: followed; it sets no values
- STD-process-review-taste-21: followed; it sets no values
- STD-process-review-taste-22: followed; it sets no values
- STD-process-review-taste-23: followed; it sets no values
- STD-process-review-taste-24: followed; it sets no values
- STD-process-review-taste-25: followed; it sets no values
- STD-process-review-taste-26: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-27: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-28: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-29: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-30: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-31: followed; it sets no values
- STD-process-review-taste-32: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-33: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-34: followed; it sets no values
- STD-process-review-taste-35: followed; it sets no values
- STD-process-review-taste-36: followed; it sets no values (DESIGN.md carries it)
- STD-process-review-taste-37: followed; it sets no values
- STD-process-review-taste-38: followed; it sets no values
- STD-process-review-taste-39: followed; it sets no values
- STD-process-review-taste-40: followed; it sets no values (review carries it)
- STD-process-review-taste-41: followed; it sets no values (review carries it)
- STD-process-review-taste-42: followed; it sets no values
- STD-process-review-taste-43: followed; it sets no values
- STD-process-review-taste-44: followed; it sets no values
- STD-process-review-taste-45: followed; it sets no values
- STD-process-review-taste-46: followed; it sets no values
- STD-process-review-taste-47: followed; it sets no values
- STD-process-review-taste-48: followed; it sets no values
- STD-process-review-taste-49: followed; it sets no values
- STD-process-review-taste-50: followed; it sets no values
- STD-process-review-taste-51: followed; it sets no values
- STD-process-review-taste-52: followed; it sets no values
- STD-process-review-taste-53: followed; it sets no values
- STD-process-review-taste-54: followed; it sets no values
- STD-process-review-taste-55: followed; it sets no values
- STD-process-review-taste-56: followed; it sets no values
- STD-process-review-taste-57: followed; it sets no values
- STD-process-review-taste-58: followed; it sets no values
- STD-process-review-taste-59: followed; it sets no values
- STD-process-review-taste-60: followed; it sets no values
- STD-process-review-taste-62: followed; it sets no values
- STD-process-review-taste-63: followed; it sets no values
- STD-process-review-taste-64: followed; it sets no values
- STD-process-review-taste-65: followed; it sets no values
- STD-process-review-taste-66: followed; it sets no values
- STD-process-review-taste-67: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-65: followed; it sets no values (DESIGN.md carries it)
- STD-visual-details-66: followed; it sets no values (DESIGN.md carries it)

## D-0007 · answers.Q-scope-06 = "operate"
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: App screens where a family keeps its documents together; nothing on these screens sells
- also set: raw.productType = "work-tool" (from Q-scope-06)
- also set: raw.marketingSurfaces = false (from Q-scope-06)

## D-0008 · answers.Q-aud-01 = "regular"
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: An everyday app used often, on a phone: body text 16 sp and 40 to 48 dp controls, as the code has
- also set: dials.density = 50 (from Q-aud-01)

## D-0009 · answers.Q-brand-02 = "sig-device"
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: Panos picked the family document box over a bank vault and a passport wallet: people recognise it by the kraft lid, the strap over the corner, the folder tabs and the six-piece icon
- quote: "1) A"
- also set: context.memorable = "A shape or graphic mark (Slack shapes, M3 shape library)" (from Q-brand-02)

## D-0010 · answers.Q-color-01 = "keep-hex"
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: The palette is tuned by hand in core/ui Color.kt and kept at 4.5:1 by ColorContrastTest
- also set: raw.flags.brandExact = true (from Q-color-01)

## D-0011 · answers.Q-shape-01 = "subtle"
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: Corners of cardboard and card: nearly square, as Theme.kt has
- also set: dials.roundness = 40 (from Q-shape-01)
- also set: overrides.radius.control = 6 (from Q-shape-01)

## D-0012 · raw.brandColor = "#A8556B"
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: The mauve of the Vault piece is the lead colour of every action (primary in Color.kt), on the paper of the AnyKind palette by day and on the ink of the logos at night
- quote: "2) A"

## D-0013 · raw.neutralBase = "#F7F7FA"
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: The paper of the AnyKind web palette, the table the box sits on by day

## D-0014 · raw.darkBase = "#171A21"
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: The ink of the AnyKind logos, the table at night

## D-0015 · raw.displayFace = "Literata"
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: Headings in Literata, as in every AnyKind app since his guide Giving AnyKind Apps Character; bundled, with Greek
- previous value: "=textFace"

## D-0016 · raw.textFace = "Inter"
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: Body text in Inter, bundled, with Greek
- previous value: "system"

## D-0017 · raw.fontLicence = {"web": true, "app": true, "selfHost": true}
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: Both faces are under the OFL, shipped whole in core/ui with their licence texts
- previous value: {"web": null, "app": null, "selfHost": null}

## D-0018 · overrides.radius.control = 4
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: A box, a tab and a thumbnail: Theme.kt small shape, 4 dp
- previous value: 6

## D-0019 · overrides.radius.container = 6
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: A folder and a note: Theme.kt medium shape, 6 dp

## D-0020 · overrides.radius.overlay = 16
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: The floating button: Theme.kt large shape, 16 dp; dialogs and sheets take 20

## D-0021 · overrides.size.page.max = {"value": 840, "unit": "px"}
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: Content stops at 840 dp on wide screens, the AnyKind review rule, as pageWidth() in Components.kt has
- new dimension token in semantic.tokens.json

## D-0022 · overrides.motion.duration.loader-loop = {"value": 1000, "unit": "ms"}
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: One loop of the loader, and how long a fresh start shows it: Motion.LOADER_LOOP
- quote: "it should be 1 second and not more"
- new duration token in primitives.tokens.json

## D-0023 · overrides.color.bg.kraft = {"colorSpace": "srgb", "components": [0.7843, 0.6549, 0.4784], "hex": "#c8a77a"}
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: The cardboard of a family's box: DayKraft in Color.kt. Nothing is written on it; the label is a white strip
- new color token in semantic.color.dark.tokens.json, semantic.color.light.tokens.json

## D-0024 · overrides.dark:color.bg.kraft = {"colorSpace": "srgb", "components": [0.3608, 0.2941, 0.2], "hex": "#5c4b33"}
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: The same cardboard at night, dark enough to sit on the ink: NightKraft

## D-0025 · overrides.color.border.kraft-edge = {"colorSpace": "srgb", "components": [0.6627, 0.5294, 0.3373], "hex": "#a98756"}
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: The shadow under the edge of a lid, and the seam of a closed box
- new color token in semantic.color.dark.tokens.json, semantic.color.light.tokens.json

## D-0026 · overrides.dark:color.border.kraft-edge = {"colorSpace": "srgb", "components": [0.2471, 0.2, 0.1412], "hex": "#3f3324"}
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: The lid's shadow at night

## D-0027 · overrides.color.bg.folder = {"colorSpace": "srgb", "components": [0.9529, 0.9137, 0.8235], "hex": "#f3e9d2"}
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: A manila folder, one per document: surfaceVariant and secondaryContainer in Color.kt. Mauve text never sits on it (4.17:1); mauve icons do (3:1 floor)
- new color token in semantic.color.dark.tokens.json, semantic.color.light.tokens.json

## D-0028 · overrides.dark:color.bg.folder = {"colorSpace": "srgb", "components": [0.1725, 0.1882, 0.2235], "hex": "#2c3039"}
- set_by: reference · locked: no · date: 2026-12-06 · supersedes: none · source_ref: AnyKind apps skill, the Vault revamp thread (2026-12-05/06) and core/ui (Color.kt, Theme.kt, Box.kt)
- reason: A folder at night, a shade above the table

## D-0029 · removed.R-01 = "ruled notepad lines behind every screen (Modifier.ruledPaper, PaperScroll)"
- set_by: chosen · locked: yes · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the lines on the list is for this app and should not be a part of the other apps
- instead: the kraft lid of the box and the white inside of it
- review pattern: ruledPaper|PaperScroll

## D-0030 · removed.R-02 = "spaces as floating bubbles (SpaceBubble, FLOAT_PERIOD, FLOAT_REACH)"
- set_by: chosen · locked: yes · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: 3) A
- instead: one closed kraft box per family, with a seam, a strap and a white label
- review pattern: SpaceBubble|FLOAT_PERIOD|FLOAT_REACH

## D-0031 · removed.R-03 = "the notepad palette copied from List Anything: paper #F7F0DD, ballpoint blue #173B9C, pad yellow #FFCB2E, margin red #C23420"
- set_by: chosen · locked: yes · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: 2) A
- instead: the box palette in Color.kt: paper #F7F7FA, ink #171A21, mauve #A8556B and its tint, kraft and folder
- review pattern: 0xFF173B9C|0xFFFFCB2E|0xFFF7F0DD|0xFFC23420|0xFFAFC6FF

## D-0032 · removed.R-04 = "cut-paper corners of 6, 10, 14 and 20 dp, and the yellow sticky-note cards"
- set_by: chosen · locked: yes · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: 1) A
- instead: corners of cardboard and card (4, 6, 16, 20 dp) and notes in the mauve tint (primaryContainer)
- review cannot see it: check each screen by hand

## D-0033 · profile.handoff = "yes"
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: Panos chose Yes, write the note on the decision card of 2026-12-06 01:13 UTC

## D-0034 · override STD-visual-details-66 (house standard)
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: D-0006 · source_ref: none
- reason: Black on white, as in List
- house standard STD-visual-details-66: A product that uses pure white (#FFFFFF) as a surface, text or icon colour never also uses pure black (#000000), and the reverse. Pair pure white with an off-black (such as #111111) and pure black with an off-white. Transparent black or white in shadows, scrims and overlays does not count.
- why the house follows it: The owner's rule for every project: the two extremes together are harsh and cause problems later.
- unlocked: nothing (it sets no values)

## D-0035 · overrides.size.strap.stroke = {"value": 3, "unit": "px"}
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the elastic strap's line, and the rule on a box label
- quote: "Build it as drawn"
- new dimension token in semantic.tokens.json

## D-0036 · overrides.size.strap.reach = {"value": 44, "unit": "px"}
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: how far the strap comes down the side of a folder card
- quote: "Build it as drawn"
- new dimension token in semantic.tokens.json

## D-0037 · overrides.size.strap.reach.lg = {"value": 56, "unit": "px"}
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: how far the strap comes down the side of a box or its lid
- quote: "Build it as drawn"
- new dimension token in semantic.tokens.json

## D-0038 · overrides.size.tab.open = {"value": 36, "unit": "px"}
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the open folder's tab stands taller than the others (size.control.sm)
- quote: "Build it as drawn"
- new dimension token in semantic.tokens.json

## D-0039 · overrides.space.inset.tab = {"value": 14, "unit": "px"}
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the sides of a folder tab, and the top of the lid under its strap
- quote: "Build it as drawn"
- new dimension token in semantic.density.comfortable.tokens.json, semantic.density.compact.tokens.json, semantic.density.spacious.tokens.json

## D-0040 · overrides.size.box.lid = {"value": 28, "unit": "px"}
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the depth of a box's lid above its label
- quote: "Build it as drawn"
- new dimension token in semantic.tokens.json

## D-0041 · overrides.size.loader = {"value": 88, "unit": "px"}
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the loader on a blank screen, and the badge of an empty state
- new dimension token in semantic.tokens.json

## D-0042 · overrides.size.logo.signin = {"value": 104, "unit": "px"}
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the app logo on the sign-in screen
- new dimension token in semantic.tokens.json

## D-0043 · overrides.size.spinner.button = {"value": 18, "unit": "px"}
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the progress ring inside a busy button
- new dimension token in semantic.tokens.json

## D-0044 · overrides.size.preview.min = {"value": 160, "unit": "px"}
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the least height of a document's preview
- new dimension token in semantic.tokens.json

## D-0045 · overrides.size.preview.max = {"value": 320, "unit": "px"}
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the most height of a document's preview
- new dimension token in semantic.tokens.json

## D-0046 · overrides.size.qr = {"value": 200, "unit": "px"}
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the invite QR code, large enough for a camera across a table
- new dimension token in semantic.tokens.json

## D-0047 · overrides.size.field.max = {"value": 360, "unit": "px"}
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the widest a sign-in field or button gets on a wide screen
- new dimension token in semantic.tokens.json

## D-0048 · overrides.size.icon.hero = {"value": 64, "unit": "px"}
- set_by: assumed · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: the kind icon standing in for a document that has no picture
- new dimension token in semantic.tokens.json

## D-0049 · overrides.size.strap.box = {"value": 56, "unit": "px"}
- set_by: chosen · locked: no · date: 2026-12-06 · supersedes: none · source_ref: none
- reason: how far the strap comes down the side of a box or its lid
- quote: "Build it as drawn"
- new dimension token in semantic.tokens.json

## D-0050 · overrides.size.preview.max = {"value": 480, "unit": "px"}
- set_by: delegated · locked: no · date: 2026-12-08 · supersedes: D-0045 · source_ref: none
- reason: Panos asked for bigger document previews (batch 2, D4); 480 holds a whole A4 page at a phone's width (328 dp wide is 464 dp tall)
- previous value: {"value": 320, "unit": "px"}

## D-0051 · overrides.color.bg.pressboard = {"colorSpace": "srgb", "components": [0.4784, 0.2, 0.2784], "hex": "#7a3347"}
- set_by: chosen · locked: no · date: 2026-12-08 · supersedes: none · source_ref: none
- reason: Panos picked the dossier drawing over the box for a space (card, 2026-12-08 13:43 UTC); the exact colour was Claude's call in that drawing: the wine pressboard cover, white label window on it
- quote: "A Dossier (ντοσιέ)"
- new color token in semantic.color.dark.tokens.json, semantic.color.light.tokens.json

## D-0052 · overrides.dark:color.bg.pressboard = {"colorSpace": "srgb", "components": [0.2902, 0.1647, 0.2078], "hex": "#4a2a35"}
- set_by: chosen · locked: no · date: 2026-12-08 · supersedes: none · source_ref: none
- reason: Panos picked the dossier drawing over the box for a space (card, 2026-12-08 13:43 UTC); the exact colour was Claude's call in that drawing: the cover at night, darker so it still sits on the table
- quote: "A Dossier (ντοσιέ)"

## D-0053 · overrides.color.bg.spine = {"colorSpace": "srgb", "components": [0.3529, 0.1451, 0.2078], "hex": "#5a2535"}
- set_by: chosen · locked: no · date: 2026-12-08 · supersedes: none · source_ref: none
- reason: Panos picked the dossier drawing over the box for a space (card, 2026-12-08 13:43 UTC); the exact colour was Claude's call in that drawing: the dossier's spine, with the rivets of the rings
- quote: "A Dossier (ντοσιέ)"
- new color token in semantic.color.dark.tokens.json, semantic.color.light.tokens.json

## D-0054 · overrides.dark:color.bg.spine = {"colorSpace": "srgb", "components": [0.1804, 0.102, 0.1333], "hex": "#2e1a22"}
- set_by: chosen · locked: no · date: 2026-12-08 · supersedes: none · source_ref: none
- reason: Panos picked the dossier drawing over the box for a space (card, 2026-12-08 13:43 UTC); the exact colour was Claude's call in that drawing: the spine at night
- quote: "A Dossier (ντοσιέ)"

## D-0055 · overrides.color.border.elastic = {"colorSpace": "srgb", "components": [0.0902, 0.102, 0.1294], "hex": "#171a21"}
- set_by: chosen · locked: no · date: 2026-12-08 · supersedes: none · source_ref: none
- reason: Panos picked the dossier drawing over the box for a space (card, 2026-12-08 13:43 UTC); the exact colour was Claude's call in that drawing: the black elastic bands over a closed dossier's corners, the ink
- quote: "A Dossier (ντοσιέ)"
- new color token in semantic.color.dark.tokens.json, semantic.color.light.tokens.json

## D-0056 · overrides.dark:color.border.elastic = {"colorSpace": "srgb", "components": [0.0431, 0.0471, 0.0627], "hex": "#0b0c10"}
- set_by: chosen · locked: no · date: 2026-12-08 · supersedes: none · source_ref: none
- reason: Panos picked the dossier drawing over the box for a space (card, 2026-12-08 13:43 UTC); the exact colour was Claude's call in that drawing: the bands at night, darker than the table
- quote: "A Dossier (ντοσιέ)"

## D-0057 · removed.R-05 = "a space drawn as a kraft archive box: the closed box with seam, strap and label on the spaces list, and the open box with its lid and manila folder tabs (Modifier.kraft, BoxLid, FolderTab, FolderCard, kraftColors)"
- set_by: chosen · locked: yes · date: 2026-12-08 · supersedes: none · source_ref: none
- reason: i dont like the look of a space. I want it more like a dosie or a box; then picked "A Dossier (ντοσιέ)"
- instead: a pressboard dossier per family: wine cover, spine, white label window, elastic bands; open, the search on the cover, a divider per person in their colour, a ringed page, and documents as sheets with their owner's colour down the edge
- review pattern: kraftColors|BoxLid|FolderTab|FolderCard|Modifier\.kraft|\.kraft\(

## D-0058 · overrides.dark:color.bg.pressboard = {"colorSpace": "srgb", "components": [0.4157, 0.2039, 0.2745], "hex": "#6a3446"}
- set_by: delegated · locked: no · date: 2026-12-08 · supersedes: D-0052 · source_ref: none
- reason: Dark-mode pass (batch 2, D5, Panos: do all 5): at night the cover was the same #4A2A35 as the notes (an invitation, documents running out); #6A3446 tells them apart (1.31:1) and stands off the table more (1.82:1, was 1.39)
- previous value: {"colorSpace": "srgb", "components": [0.2902, 0.1647, 0.2078], "hex": "#4a2a35"}

## D-0059 · overrides.dark:color.bg.spine = {"colorSpace": "srgb", "components": [0.2824, 0.1333, 0.1843], "hex": "#48222f"}
- set_by: delegated · locked: no · date: 2026-12-08 · supersedes: D-0054 · source_ref: none
- reason: Dark-mode pass (D5): the spine stays a step darker than the lighter night cover
- previous value: {"colorSpace": "srgb", "components": [0.1804, 0.102, 0.1333], "hex": "#2e1a22"}

## D-0060 · answers.Q-theme-03 = "brand-themes"
- set_by: chosen · locked: no · date: 2026-12-14 · supersedes: none · source_ref: none
- reason: Panos (2026-12-14 00:31 UTC, card): each family member picks a colour of their own on a wheel in Settings; their phone takes it as its accent and the family sees it on their documents. The look is one system: only the accent roles (button, its writing, note, its writing) change per person, shaded from the pick so each pair keeps 4.5:1; the dossier, the paper and everything else stay.
- quote: "Any colour, a wheel"

## D-0061 · removed.R-06 = "the colour flag on a document: mark on DocumentDetails, the six MARKS, the Flag chips on the edit page, the flag beside the star on the sheet, the Flag icon"
- set_by: chosen · locked: yes · date: 2026-12-15 · supersedes: none · source_ref: none
- reason: remove flags completely
- instead: nothing: the star marks a favourite and the categories sort the rest
- review pattern: markColor|markName|\bMARKS\b|AppIcons\.Flag|details\.mark\b

## D-0062 · removed.R-07 = "the dossier look of a space: the spine strip with its rivets (color.bg.spine), the two elastic bands over the right corners (Modifier.elastics, color.border.elastic), the white label window on the cover, the binder's rings on the page inside (Modifier.rings) and the Dossier doodle"
- set_by: chosen · locked: yes · date: 2026-12-16 · supersedes: none · source_ref: none
- reason: i still dont like the folder design. Its like its drawn from ai which it is. THrow me 2-3 more designs that are more realistic but still be able to be colored like now; then picked A. File folder with a tab over a wallet with button and string and binders on a shelf
- instead: a pressboard file folder per family (FileFolder in core/ui Folder.kt): the back cover's tab with the name on a white sticker, the papers' edges above a lower front cover with the board's grain and a soft shadow, the counts on a sticker; inside, the cover with the search, the dividers and a plain page; the Folder doodle on empty pages
- review pattern: Modifier\.elastics|\.elastics\(|\.rings\(|Modifier\.rings|Doodle\.Dossier|board\.spine|board\.elastic

## D-0063 · overrides.size.folder.front = {"value": 96, "unit": "px"}
- set_by: chosen · locked: no · date: 2026-12-16 · supersedes: none · source_ref: none
- reason: The front cover of a closed folder on the home list: tall enough for a sticker at its foot and for the board to read as a folder (the sketch Panos picked: 160 tall in all, tab 36, lift 24, front 96)
- quote: "A. File folder with a tab"
- new dimension token in semantic.tokens.json

## D-0064 · overrides.size.folder.lift = {"value": 24, "unit": "px"}
- set_by: chosen · locked: no · date: 2026-12-16 · supersedes: none · source_ref: none
- reason: How far the back cover and the papers inside stand above the front cover of a closed folder (the sketch Panos picked)
- quote: "A. File folder with a tab"
- new dimension token in semantic.tokens.json
