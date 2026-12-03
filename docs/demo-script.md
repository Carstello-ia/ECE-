# Final presentation: demo script (Team ECE, KAN-46, KAN-64)

Live demo of about 4 minutes, run by Thomas Favre while the speaker of each
part comments. Every step has a backup screenshot in `docs/screenshots/` in
case the live game misbehaves.

## Before the presentation

1. Pull the latest `main` and build:
   ```
   git checkout main
   git pull
   javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
   ```
2. Check the sound is on and the BGM / SFX volumes are around 50 %.
3. In Settings, set Difficulty to Easy so the demo does not end early, and
   check that HUD Animations and Screen Effects are ON.
4. Keep a second terminal ready to start straight on a boss stage:
   `java -Dgame.startLevel=5 -cp "bin;res" engine.Core`
5. Start the game and press F11 before the class begins: setup time counts
   in the 20 minutes of the session.
6. To show a ship look already earned, write `SPACE_OPERA=3` in the
   `mode-progress` file next to the `coins` file, game closed.

## Steps

| # | Time | What to do | What to point out | Backup |
|---|------|-----------|-------------------|--------|
| 1 | 0:00 | Game already open in fullscreen (F11), open **Modes**. | Five modes; the Daily Challenge shows today's twists. | `fullscreen.png`, `daily-challenge.png` |
| 2 | 0:20 | Pick **Classic**, skip the tutorial with S. | Top HUD bar: lives, level, balances, score and BEST target. | `hud-layout.png` |
| 3 | 0:40 | Destroy a few enemies quickly. | Combo counter and multiplier, score count-up, "+N" coin popups, wave progress bar. | `score-hud.png`, `run-stats-popups.png` |
| 4 | 1:10 | Press P. | Pause summary (score, stage, kills, time, ship). Open **Settings** in the pause menu, change a volume, go back. Show the Yes / No before Restart. | `pause-menu.png`, `hud-layout.png` |
| 5 | 1:40 | Resume and clear the stage. | "STAGE CLEAR" banner with the points of the stage. | `stage-hud.png` |
| 6 | 2:00 | Quit, start the second terminal command (stage 5). | "BOSS INCOMING" warning, boss bar with phases, white flash and HP trail on hits. | `boss-phases.png` |
| 7 | 2:40 | Beat the mid-boss (or show the backup). | Explosion burst and slow motion on the final hit. | `boss-phases.png` |
| 8 | 3:00 | Back to Modes, pick **Space Opera**. | Mission briefing with its own music, the Dominion fleet (its own enemy ships), hyperspace jump, laser bolts. | `space-opera.png`, `opera-fleet.png` |
| 9 | 3:30 | Lose the last life (or press P, Quit, Yes). | Run summary on the score screen, high scores per mode (left / right). | `run-summary.png`, `mode-scores.png` |
| 10 | 3:50 | Open **Customize** on the Standard ship, then **Credits**. | Ship looks earned by playing each mode; credits for every course team. Hand back to the speaker. | `mode-looks.png`, `credits.png` |

## Which mode to show, and why (KAN-64)

- **Classic** first: it shows every HUD feature in its normal context.
- **Stage 5 directly** for the boss: waiting for it in a normal run would
  take too long.
- **Space Opera** last: it is the most visual mode and ends the demo on a
  strong image.
- Survival, Boss Rush and the Daily Challenge are only shown in the mode
  menu (step 1): they reuse the same stages, and their rules are on the
  "Game modes" slide.

## If something goes wrong

- The game freezes or crashes: switch to the slides and comment the
  backup screenshots in the order of the table.
- No sound: carry on, the music is mentioned on the slides.
- The player dies early: restart from the second terminal command at the
  step you were on.
