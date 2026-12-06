# ECE: cross-team communication log (KAN-45)

What Team ECE needs from other teams, what they need from us, and where
each request stands. Update this page after each class session: change the
status in the table and add a line to the session log at the bottom.

Contacts are the team leaders listed in each team's page under `teams/`.

## Dependencies

| Team | Requirement | Contact | Request | Status |
|------|-------------|---------|---------|--------|
| A1 | Player & Enemy Ship Variety | Shin Hui Lee ([illtr](https://github.com/illtr)) | ECE needs the selected ship's stats (lives, shot type) so the HUD and the pause summary match the ship. | Done: the HUD reads `Core.getSelectedShipType()` and the ship stats (KAN-33, [#10](https://github.com/Carstello-ia/ECE-/pull/10)). |
| Team CS | Item System | Kim HyunChan ([whitson1117](https://github.com/whitson1117)) | ECE needed item identifiers and icons for an active-item indicator. | Closed: Team CS draws the item HUD themselves (`drawItemHud`), so KAN-22 was closed as a duplicate. ECE uses their max-lives cap and shield in the HUD and in `GameScreen`. |
| GoG | Currency / Shop | Haikal fiqri ([haikalfiqri](https://github.com/haikalfiqri)) | ECE needs the coin and diamond balances, and the shop prices for the "affordable item" hint. | Done: balances animated in the top bar (KAN-10, [#3](https://github.com/Carstello-ia/ECE-/pull/3)), "+N" popups (KAN-39, [#12](https://github.com/Carstello-ia/ECE-/pull/12)), shop hint (KAN-40, [#10](https://github.com/Carstello-ia/ECE-/pull/10)). |
| Effection | Visual Effects | Khairul Suffie ([KaiSuf](https://github.com/KaiSuf)) | Our new effects reuse their screen shake and sparkles (KAN-66, KAN-75). The new "Screen Effects" setting also turns their shake off. | Reused: their shake now goes through one `shake()` helper and their sparkles live in `engine.ParticleField`; behaviour unchanged ([#28](https://github.com/Carstello-ia/ECE-/pull/28), [#33](https://github.com/Carstello-ia/ECE-/pull/33)). |
| HanyangSpace | Sound Effects / BGM | Jung Seungwoo ([swjung2313](https://github.com/swjung2313)) | ECE added boss music, menu sounds and Space Opera music through their `SoundManager`. | Done: every new sound goes through their `SoundManager` (KAN-47, KAN-51, KAN-65). |
| KFC | Level Design | 이동원 (team leader) | Our difficulty setting, divers and splitters change the stage table at run time; the table itself is unchanged. | Done: their stage table is not modified; difficulty and new enemies only scale it while a run is playing (KAN-67, KAN-68). |

## What other teams need from us

| Team | Request | Status |
|------|---------|--------|
| All teams | HUD positions they must not cover (top bar, bottom row, overlays). | Done: `HudLayout` constants and the overlay audit (KAN-32, KAN-34). |
| All teams | HUD updates without calling our code directly. | Done: HUD events through `GameEvents` (KAN-38). |

## Session log

| Date | Notes |
|------|-------|
| 2026-11-29 | Log created from the state of `main`: all ECE tickets are merged except the documentation tickets. Messages to send: Effection (shake and sparkles moved), HanyangSpace (new sounds), KFC (difficulty and new enemies). |
| 2026-12-06 | Statuses updated for the final submission: all dependencies are done or reused. |
