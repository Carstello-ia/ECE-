# ECE

## Team Introduction

Team ECE is responsible for building the Gameplay HUD for the Invaders-SDP-23621 project. Our goal is to give players clear, real-time feedback on their score, lives, level, and equipped power-ups without ever cluttering or slowing down the on-screen action. Team roles and GitHub accounts are listed below.

## Members

| Name | Role | GitHub | Phase 2 tickets | Phase 3 tickets |
|------|------|--------|-----------------|-----------------|
| Robin Sénéchal | Team Leader | [Robinsene](https://github.com/Robinsene) | KAN-21, KAN-41, KAN-43, KAN-44 | KAN-47, KAN-49, KAN-50, KAN-51, KAN-52, KAN-55, KAN-57, KAN-65, KAN-75 |
| Maxence Morcillo | Documentation and Communication | [maxinator196](https://github.com/maxinator196) | KAN-10 (balances), KAN-42, KAN-45, KAN-46 | KAN-64, KAN-78 |
| Thomas Duval | UI/Overlay | [TraderX-2](https://github.com/TraderX-2) | KAN-26, KAN-27, KAN-28 | KAN-53, KAN-54, KAN-56, KAN-63, KAN-69, KAN-76 |
| Thomas Favre | QA/Testeur | [fvpok](https://github.com/fvpok) | KAN-22, KAN-35, KAN-36, KAN-48 | KAN-62, KAN-71, KAN-81 |
| Hugo Fedoroff | HUD Developer (Score and Lives) | [Hugofedoroff](https://github.com/Hugofedoroff) | KAN-23, KAN-24, KAN-25 | KAN-58, KAN-66, KAN-80 |
| Roch Le Pere De Graveron | Dependency Integration | [Rochdgrvrn](https://github.com/Rochdgrvrn) | KAN-32, KAN-33, KAN-34, KAN-40 | KAN-61, KAN-74 |
| Eliott Siquier | HUD Developer (Level and Weapon/Power-up) | [eliottlemaxibg](https://github.com/eliottlemaxibg) | KAN-29, KAN-30, KAN-31 | KAN-59, KAN-68, KAN-79 |
| Ghali Benharbit | Gameplay integration | [GhaliBenh](https://github.com/GhaliBenh) | KAN-20, KAN-37, KAN-38, KAN-39 | KAN-60, KAN-67, KAN-77 |

## Team Requirements

Our team is responsible for **Requirement 8: Gameplay HUD**: the on-screen interface that shows the player real-time game state (score, lives, level, etc.) during gameplay, without obstructing play.

## Detailed Requirements

- **Score display**: Show the current score in a fixed HUD zone, updating in real time as enemies are destroyed.
- **Lives/health indicator**: Show remaining player lives (icon-based counter) or a health bar if the ship has hit points instead of discrete lives.
- **Wave/level indicator**: Display the current wave or level number, updating on level transitions.
- **Weapon/power-up status**: Show the player's currently equipped weapon or active power-up and where relevant, a cooldown/duration indicator.
- **Pause overlay**: Provide a pause button/key that shows a pause overlay (resume, restart, quit) without leaving the game screen.
- **Boss health bar**: Display a dedicated health bar for boss encounters, separate from the player's own indicator.

## Dependencies on Other Teams

- **Currency System**: Need the current currency/coin value exposed so the HUD can display it.
- **Item System**: Need item/power-up identifiers and icons so the HUD can render the correct active-item indicator.
- **Player & Enemy Ship Variety**: Need access to the player ship's stats (max lives/health, weapon type) so HUD elements reflect the selected ship correctly.

- **Ship Variety** is owned by team A1, **Item System** by Team CS and **Currency / Shop** by GoG. The follow-up of each request is kept in the [communication log](ECE-communication-log.md).

## Phase 2: what we shipped (KAN-42)

All phase 2 work was planned in Jira (project KAN), developed on one branch per ticket, reviewed by another member and merged into our team fork. Screenshots come from the current `main`. The full test steps are in [docs/hud-testing.md](../docs/hud-testing.md).

### Boss health bar with phases (KAN-20)

The boss bar shows the current phase ("BOSS PHASE 1/2"), flashes white on a hit, keeps a short trail of the HP just lost, and turns orange in the last phase. Merged in [#11](https://github.com/Carstello-ia/ECE-/pull/11).

![Boss phases](../docs/screenshots/boss-phases.png)

### HUD animations and accessibility toggle (KAN-21, KAN-41)

Score count-up, life-lost blink, level pulse and low-life warning. The animations can be turned off in the settings for players who find them distracting; the choice is saved with the other HUD options. Merged in [#1](https://github.com/Carstello-ia/ECE-/pull/1) and [#8](https://github.com/Carstello-ia/ECE-/pull/8).

![HUD animations](../docs/screenshots/hud-animations.png)
![Animations toggle](../docs/screenshots/hud-animations-toggle.png)

### Combo, high score target and extra-life bar (KAN-23, KAN-24, KAN-25)

Combo counter with a score multiplier (x2 to x4), "BEST" score target that turns gold once beaten, and a bar showing the progress to the next extra life. Merged in [#5](https://github.com/Carstello-ia/ECE-/pull/5).

![Score HUD](../docs/screenshots/score-hud.png)

### Top HUD bar, pause summary and HUD options (KAN-26, KAN-27, KAN-28)

One top bar with fixed zones for lives, level, balances and score; a run summary under the pause menu; HUD opacity and size options. Merged in [#7](https://github.com/Carstello-ia/ECE-/pull/7).

![HUD layout](../docs/screenshots/hud-layout.png)

### Wave progress, stage clear banner and boss warning (KAN-29, KAN-30, KAN-31)

Enemy counter with a progress bar, "STAGE CLEAR" banner with the points of the stage, and a "BOSS INCOMING" warning before boss stages. Merged in [#6](https://github.com/Carstello-ia/ECE-/pull/6).

![Stage HUD](../docs/screenshots/stage-hud.png)

### Layout constants, ship stats and overlay audit (KAN-32, KAN-33, KAN-34, KAN-40)

HUD positions moved to `HudLayout`, empty life slots and ship stats in the pause summary, overlays checked so they never hide each other, and a hint when a shop item becomes affordable. Merged in [#9](https://github.com/Carstello-ia/ECE-/pull/9) and [#10](https://github.com/Carstello-ia/ECE-/pull/10).

![HUD overlays](../docs/screenshots/hud-overlays.png)
![Ship stats and shop hint](../docs/screenshots/hud-ship-shop.png)

### Run timer, kill counter, HUD events and currency popups (KAN-37, KAN-38, KAN-39)

Run timer and kill counter at the bottom of the screen, HUD updates driven by `GameEvents`, and floating "+N" popups for coins and diamonds. Merged in [#12](https://github.com/Carstello-ia/ECE-/pull/12).

![Run stats and popups](../docs/screenshots/run-stats-popups.png)

### Coin and diamond balances (KAN-10)

Animated balances in the top bar, with a popup on gain and a red flash on spend. Merged in [#3](https://github.com/Carstello-ia/ECE-/pull/3).

![Currency HUD](../docs/screenshots/currency-hud.png)

### Tests and bug fixes (KAN-35, KAN-36, KAN-48)

JUnit tests for the HUD logic run in CI, with a manual test plan and screenshot checklist ([#14](https://github.com/Carstello-ia/ECE-/pull/14)). The damage dim listener bug was fixed in [#15](https://github.com/Carstello-ia/ECE-/pull/15). KAN-22 (item indicators) was closed as a duplicate: Team CS already draws the item HUD.

## Game modes (KAN-64)

The mode menu (Modes on the title screen) offers five ways to play. Each mode is a value of the `GameMode` enum, which decides the first stage, the next stage, which stages exist and the difficulty used. The rules are covered by unit tests (`GameModeTest`, `DailyChallengeTest`), and each mode has its own high score table (KAN-59).

![Game modes](../docs/screenshots/daily-challenge.png)

| Mode | Rules | Built in |
|------|-------|----------|
| Classic | The original 10 stages, mid-boss on stage 5 and final boss on stage 10, with the tutorial before stage 1. | [#17](https://github.com/Carstello-ia/ECE-/pull/17) |
| Space Opera | Same 10 stages with a space battle theme: mission briefing with its own music, hyperspace jumps between sectors, laser bolts, planets and nebulae, and its own enemy fleet (the Obsidian Dominion). | [#18](https://github.com/Carstello-ia/ECE-/pull/18), [#19](https://github.com/Carstello-ia/ECE-/pull/19), [#20](https://github.com/Carstello-ia/ECE-/pull/20), [#39](https://github.com/Carstello-ia/ECE-/pull/39) |
| Survival | Endless stages. Every 10 stages the loop starts again with wider, faster formations that shoot more often. | [#17](https://github.com/Carstello-ia/ECE-/pull/17) |
| Boss Rush | Only the two bosses, back to back. | [#17](https://github.com/Carstello-ia/ECE-/pull/17) |
| Daily Challenge | Five stages ending on the mid-boss, the same for every player on a given day. The date picks two twists and seeds the divers and splitters. Only the first run of the day goes on that day's leaderboard. | [#31](https://github.com/Carstello-ia/ECE-/pull/31) |

![Space Opera](../docs/screenshots/space-opera.png)

## Phase 3: game improvements

After the HUD, the team worked on the game as a whole. Each ticket was reviewed and merged by another member, with the CI (build, unit tests, course tests, PMD) green.

| Ticket | Feature | PR |
|--------|---------|----|
| KAN-47, KAN-51 | Boss music and sound effects | [#13](https://github.com/Carstello-ia/ECE-/pull/13), [#16](https://github.com/Carstello-ia/ECE-/pull/16) |
| KAN-58 | End-of-run summary and records | [#22](https://github.com/Carstello-ia/ECE-/pull/22) |
| KAN-59 | High scores per game mode | [#24](https://github.com/Carstello-ia/ECE-/pull/24) |
| KAN-60 | Enemy attack patterns (fan and aimed shots) | [#23](https://github.com/Carstello-ia/ECE-/pull/23) |
| KAN-61 | CI: course tests and PMD quality gate | [#21](https://github.com/Carstello-ia/ECE-/pull/21) |
| KAN-62 | Test plan for the new features | [#26](https://github.com/Carstello-ia/ECE-/pull/26) |
| KAN-63 | Key remapping | [#25](https://github.com/Carstello-ia/ECE-/pull/25) |
| KAN-66 | Impact feedback and slow motion | [#28](https://github.com/Carstello-ia/ECE-/pull/28) |
| KAN-67 | Diver and splitter enemies | [#30](https://github.com/Carstello-ia/ECE-/pull/30) |
| KAN-68 | Difficulty setting | [#27](https://github.com/Carstello-ia/ECE-/pull/27) |
| KAN-69 | Pause menu settings and confirmations | [#29](https://github.com/Carstello-ia/ECE-/pull/29) |
| KAN-71 | Daily challenge | [#31](https://github.com/Carstello-ia/ECE-/pull/31) |
| KAN-74 | Steady game speed on every PC | [#32](https://github.com/Carstello-ia/ECE-/pull/32) |
| KAN-75 | First split of GameScreen | [#33](https://github.com/Carstello-ia/ECE-/pull/33) |
| KAN-76 | Fullscreen and large window (F11 or Settings, Display) | [#35](https://github.com/Carstello-ia/ECE-/pull/35) |
| KAN-77, KAN-79 | Destructible bunkers, tried then removed after playtesting | [#36](https://github.com/Carstello-ia/ECE-/pull/36), [#38](https://github.com/Carstello-ia/ECE-/pull/38) |
| KAN-78 | Credits screen for every course team | [#37](https://github.com/Carstello-ia/ECE-/pull/37) |
| KAN-80 | Space Opera enemy fleet and boss colours | [#39](https://github.com/Carstello-ia/ECE-/pull/39) |
| KAN-81 | Ship looks earned in each mode (3 per mode) | [#40](https://github.com/Carstello-ia/ECE-/pull/40) |

![New enemies](../docs/screenshots/new-enemies.png)
![Difficulty](../docs/screenshots/difficulty.png)
![Pause menu](../docs/screenshots/pause-menu.png)
![Space Opera fleet](../docs/screenshots/opera-fleet.png)
![Ship look earned in Space Opera](../docs/screenshots/mode-looks.png)
![Fullscreen](../docs/screenshots/fullscreen.png)
![Credits](../docs/screenshots/credits.png)

### Ship looks earned in each mode (KAN-81)

| Mode | Looks | Goal |
|------|-------|------|
| Classic | Laser Base, Twin Turret, Arcade Ace | reach stage 4, 7, 10 |
| Space Opera | Interceptor, Strike Wing, Vanguard | clear sector 3, 6, 10 |
| Survival | Bulwark, Scrapper, Last Stand | survive 1, 2, 3 loops |
| Daily Challenge | Daybreak, Comet, Zenith | complete 1, 3, 7 daily challenges |

The looks are for the Standard ship and are not sold in the shop. A locked look says in Customize what to do to earn it.
