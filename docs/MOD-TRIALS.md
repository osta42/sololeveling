# Mods on trial (test T27)

**In the owner's pack since 2026-12-25 13:40, without this test** ("add the 6 aswell", "make sure the very latest version of the mods are in": all six were the newest for NeoForge 1.21.1 that day). The steps below are still worth doing if the owner asks for tests again.

Owner, 2026-12-25: "i now want to get the best performance mods possible for the best framerate", then "do visual workbench as well as the other five". Testing PC only, in the pack copy (`hollowcrown/run/pack`). That separate yes came the same day.

| Mod | File | Bytes | Source | sha512 |
|---|---|---|---|---|
| modernfix 5.29.1+mc1.21.1 | modernfix-neoforge-5.29.1+mc1.21.1.jar | 633064 | https://cdn.modrinth.com/data/nmDcB62a/versions/ujMe59ec/modernfix-neoforge-5.29.1%2Bmc1.21.1.jar | `be7b1f20b73d01578f7472852d1150bb13b0af24c278c72ce7de0af64629def26101fc9c6e1cc77673a7f5025001952e793cdafaeb812bcb53f827664095386e` |
| noisiumforked 2.7.0+mc1.21-1.21.1 | noisium-neoforge-2.7.0+mc1.21-1.21.1.jar | 60512 | https://cdn.modrinth.com/data/hasdd01q/versions/VviuomrA/noisium-neoforge-2.7.0%2Bmc1.21-1.21.1.jar | `ed05cdcf19f6fe6849204cddf0009b514b3686a0bac0da1d834e80d106b8e28ee2bf7d1e66a6c140d23b6c4cf5bb06558a795b70e31c179bcd1f74d955bd0068` |
| better-block-entities 1.3.5+mc1.21.1 | bbe-neoforge-1.3.5+mc1.21.1.jar | 184268 | https://cdn.modrinth.com/data/ONZm0H7Y/versions/5hkRUsQV/bbe-neoforge-1.3.5%2Bmc1.21.1.jar | `07365c3dbb2b6baa288973b1b6d12d0222c97680f95f1fba2a722fcd8231f38bb0c6b16ee1cc540fc2311e38406c122fe9f6ad28eea1fc35da2b229158466063` |
| dynamic-fps 3.11.4 | dynamic-fps-3.11.4+minecraft-1.21.0-neoforge.jar | 220193 | https://cdn.modrinth.com/data/LQ3K71Q1/versions/T238FZpQ/dynamic-fps-3.11.4%2Bminecraft-1.21.0-neoforge.jar | `8eb18a280b265e598540306275b51a165836f4b14c6c703b6ced11fcac50bfab439e4deb69e222f62614a9f15fa0ef58e5bd84e20e37ae57755d9c2f8b134057` |
| flerovium 1.2.1 (beta) | flerovium-neoforge-1.21.1-1.2.1-all.jar | 194063 | https://cdn.modrinth.com/data/4Rh1Mobu/versions/Qb7RuLp3/flerovium-neoforge-1.21.1-1.2.1-all.jar | `b9528b75ee30b589c8955426e45370486865a213dd68ad8d97464e77a80f41a2bddec2c24f3e21a873b84a6f5da78062b45c044e65b3f2cf7c5523170963b365` |
| visual-workbench 21.1.2 | VisualWorkbench-v21.1.2-1.21.1-NeoForge.jar | 76670 | https://cdn.modrinth.com/data/kfqD1JRw/versions/3646RfLS/VisualWorkbench-v21.1.2-1.21.1-NeoForge.jar | `3737a436143acc1c6f80d0633371dafb4e24026d585bf5afa80421e1d1d6bbd2243d040c43a70d6796377227c0762d058c27c2b16a3fb20d0c2602bd04ae2038` |

- ModernFix 5.29.1 replaces 5.28.0: take the old jar out of the copy, never both.
- Better Block Entities needs exactly Sodium 0.8.15, which the pack has. Visual Workbench needs Puzzles Lib, which the pack has (21.1.66). If a mod asks for anything else, leave it out and report; no other download.

## Steps
1. **Baseline:** the copy as it is. Same world, seed, place, view, time and weather each time, Bliss on, 8 chunks, vsync off, no cap; three runs of 60 seconds after 60 seconds of settling. Places: valley forest, a Citadel room full of chests and banners, a Citadel boss fight or 20 monsters, a descent floor. Give the mean and the lowest 1% of each run, and how far runs differ.
2. **Each mod alone** on the baseline, same places. Then all that helped, together. A gain smaller than the spread between runs counts as none.
3. **Noisium Forked:** time to make the same 1,000 new chunks, and check that a few of them are the same blocks as without it, including the Hollow Crown's land.
4. **Dynamic FPS:** full speed while the window is in front; it must not slow the game when a test or the owner has a menu open. Sound does not cut out unexpectedly.
5. **Looks, with Bliss and without:** chests (Lootr's too), signs, beds, bells, banners, our own block entities and GeckoLib models, Fresh Animations' monsters, item frames, dropped and held gear, particles of skills. Side by side; anything missing, flickering or unshaded is a fail.
6. **Visual Workbench:** items stay on the table and show on it; nothing is lost or doubled on breaking the table, on leaving and coming back, and with two players; JEI's fill button still works; modded crafting tables in the pack still open.
7. Log: no mixin error, no new warning each tick; start time before and after. Self-tests as in T26 with all six in, if they load in the test game.

Report for each: keep, or leave out, with the numbers.
