# PDF Work Report — AI developer guide

This document is the verification standard for PDF Work Report. Product name in launcher, splash, in-app labels, accessibility, and report attribution is **PDF Work Report**. Package remains `com.beforeafterreport.app`. Database keys stay unchanged.

## Brand

- Launcher and in-app mark: folded document, electric-lime corner, deep-teal rules and check, canvas `#0B3431`.
- Adaptive icon foreground is scaled to ~0.66 around center so circle/squircle masks do not clip the mark.
- Light canvas `#F3F6F2`, ink `#102E2C`, primary `#0B3431`, comparison handle `#B9F468`.
- Reports H1 uses Space Grotesk Bold at 34sp. Side margins are 18dp. Hero card radius is 21dp. Comparison handle settles at 50%.

## Motion

- Splash uses `report-arrive` 540ms, `report-fold` 360ms delay 310ms, rules at 410/540ms, tick at 720ms, title at 800ms, subtitle at 1000ms, lime load bar 1800ms.
- If animator duration scale is 0, render the settled state immediately.
- Settings → Motion preview replays the logo sequence.

## S01–S11 audit checklist

| Screen | Required behavior |
| --- | --- |
| S01 Onboarding | Language picker, 3 slides, trade setup, skip / start first report |
| S02 Reports | Search, status/trade filters, samples, 5-report free limit, blank draft cleanup |
| S03 Editor | Flow banner, sample pair, up to 12 pairs, signature auto-clear after signed edits |
| S04 Camera | Before/After, 40% ghost overlay, grid, rotation, retake, gallery fallback, manual address if location denied |
| S05 Markup | Draw, undo, redo, discard, reopen; original photo preserved |
| S06 Compare | Slider, side-by-side, stacked |
| S07 Signature | Free client/tech sign-off |
| S08 Export | Share sheet open/cancel does **not** mark Sent until confirmed |
| S09 Templates | Field kits + Pro custom templates |
| S10 Settings | Profile, paper, theme, language, samples, replay, review activity, motion preview, backup |
| S11 Paywall | Contextual limit / template / brand / plan; never on launch |

## Accessibility

- Touch targets at least 48×48dp.
- Narrow header (≤345dp) wraps “PDF Work Report” beside Language and Pro.
- RTL languages such as Urdu and Arabic are flagged by the language catalog.

## Verification split

- **Verified in CI/local Gradle:** unit tests, `assembleDebug`, token/helper tests.
- **Unverified without device/emulator capture:** pixel-perfect splash timing, adaptive icon mask clipping, 2x font scale screenshots, TalkBack pass.
