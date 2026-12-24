# T1. Both self-tests (2026-12-24)

Commit b342e9b (Solo Leveling 2.42.1, Hollow Crown 0.16.1). Run on DESKTOP-9HF0M4U, both at the same time.

| Run | Command | Result | Expected |
|---|---|---|---|
| Server | `bash hollowcrown/tools/test-game.sh runSelftestServer` | **724 passed, 0 failed** (53 s) | 724, 0 |
| Client | `bash hollowcrown/tools/test-game.sh runSelftestClient -PwithTooltips -PwithJei -PwithPuffish` | **335 passed, 0 failed** (2 min 17 s) | 333, 0 |

The server test also passed 724/0 during setup. The client ran two more checks than the queue expects; none failed. Which two was not looked into.

## Pictures
All 84 were looked at, on sheets at about half size, and the descent menu at full size.

### To mend
**The descent's menu cuts off the solo text at GUI scale 2.** It reads "You go down alone. In a party, everyone standing in the car goes together after a", and stops. The words "ready check." are missing. Seen in `sl-spire-menu-scale2` and `sl-spire-menu-done-scale2`.
Cause: `SpireScreen.party` draws at most two lines (`Math.min(2, lines.size())`, SpireScreen.java:363) and the text needs three. The box has room for more. Scale 3 was only shot with a party, so the solo text there is not checked.

![menu](2026-12-24-t1-selftests/sl-spire-menu-scale2.jpg)

### Pictures that do not show what they should
- `sl-spire-far`: sky and a strip of grass, no Spire. The camera stands 330 blocks off, so the tower was probably not loaded yet; not proven. The Spire itself is right in `sl-spire-door`, `sl-spire-inside` and `sl-spire-night`.
- `sl-page-skills-top-scale2`: taken while the window was still unfolding, so the page cannot be judged. The same page is right at scale 3.

### Small things
- `sl-vitals-mount-scale3`: "Press Left Shift to Dismount" runs into the chat line beside it.
- `sl-ui-video-scale3`: "Simulation Distance: 12 chunks" is a little too long for its slider.
- `sl-ui-skills-scale3`: two tabs show the missing-texture pattern. The log names `skill_tree_rpgs:textures/gui/weapon_skills.png` and `icon.png`; Skill Tree RPGs is not part of this light run, so this is likely only the test's stand-in trees.

Everything else looked right: status, skills, quests, job, party, raids, bosses, work, guide, camp map, death screen, HUD at both scales, skill effects, level and rank moments, JEI, containers, menus, tooltips.

### In the log
No failed checks. NeoForge's update check timed out three times (no effect on the tests).
