# KohakuX

KohakuX is an unofficial fork of [hakuX](https://github.com/rfandango/hakuX), the
original Xbox emulator for Android (arm64, tuned for Adreno GPUs), that adds
**Lossless Scaling frame generation**: a 30 fps game shown at 60, 90 or 120 fps.

Everything else is hakuX. Its core runs the game's x86 code on a JIT (a FEX
fork) under a reimplementation of the Xbox kernel, and draws by decoding the
push buffer the game's own Direct3D sends the NV2A into Vulkan. Audio is the
MCPX APU, ported from xemu.

> The frame generation is also offered to hakuX as a pull request. KohakuX
> exists so it can be used and updated meanwhile, and it follows hakuX's
> changes when there are some.

## What it adds

- **Frame generation, x2 to x4** (LSFG 3.1 and LSFG 4), set for every game or
  for one game.
- **Motion detail** (automatic, 50, 75 or 100 % of the picture) and **LSFG 4
  quality mode**: finer motion blurs less in fast scenes, and costs more GPU.
- The FPS overlay shows the game's rate and the rate shown: `FPS: 30 -> 60`.
- Off by default. With it off, KohakuX runs as hakuX does.

Also in KohakuX:

- **Quick save and quick load on a controller**: **Select + L1** saves,
  **Select + R1** loads. The quick save is a slot of its own, so it never
  overwrites slots 1 to 10; it is listed as "Quick save" in the library's and
  the in-game Load state lists. The game still gets Select, but not the L1 or
  R1 pressed with it. On handhelds whose Select key sends Back, that works too.
- **Match the screen's refresh rate** (Settings -> Display, off by default):
  the screen is switched to the rate that shows every frame for the same time,
  from the game's rate (50, 59.94 Hz, or a mod's 120 Hz) times frame
  generation's multiplier. It helps a 60 Hz game on a 90 Hz screen, a 50 Hz
  game on a screen with a 50 or 100 Hz mode, and frame generation x2 on a
  120 Hz screen the phone keeps at 60 Hz.
- **A companion on the second screen** (Settings -> Display, on by default),
  for handhelds such as the AYN Thor: the game's map and gauges, read from the
  running game and drawn with the game's own pictures. Tap a map to zoom. The
  games that have one are [listed below](#games-with-a-companion); in any other
  the second screen is left alone. The panels are adapted from
  [ARMSX2](https://github.com/ARMSX2/ARMSX2)'s.

### Setting it up

Frame generation needs **your own copy of Lossless Scaling** (a paid app, on
Steam). KohakuX ships nothing of it: the interpolation shaders are read out of
your `Lossless.dll` when the game starts, translated on the device, and kept in
a cache.

1. Copy `Lossless.dll` from Lossless Scaling's folder
   (`steamapps/common/Lossless Scaling/`) to your phone.
2. Settings -> Frame generation -> **Lossless.dll**, and pick it.
3. Choose the multiplier (x2, x3, x4), the model, and the motion detail.
   Takes effect at the next game start.

The first start with a new DLL takes a few seconds more while the shaders are
translated; the game runs normally meanwhile. LSFG 4's pipelines are kept in
the game's pipeline cache, so the next starts build them in a fraction of a
second.

### Good to know

- The picture is shown one game frame late, as with any interpolation.
- Fast scenes at a 30 fps base can blur. Motion detail 100 % and LSFG 4's
  quality mode help.
- The multiplier is capped by how many panel refreshes a game frame lasts: a
  60 fps game on a 60 Hz panel generates nothing. A 120 Hz panel gives more room.
- It needs Vulkan 1.3 with the Vulkan memory model and `nullDescriptor`. A GPU
  without them turns the feature off with a message, and the game runs as usual.
- Tested on Adreno with Turnip. Other GPUs (Mali, PowerVR) are untested.
- With "Match the screen's refresh rate", frame generation x2 of a 30 fps game
  gets a 60 Hz screen, x4 a 120 Hz one; without it the phone may keep the
  screen at a rate that shows the frames unevenly.

### Games with a companion

A companion goes by where one version of a game keeps things in memory, so it
appears with the version named here and not with another one.

| Game | Version | On the second screen |
| --- | --- | --- |
| GTA III, Vice City, San Andreas | Europe | Street map with its icons, clock, money, health, armour, wanted level, speed. Hold the map to pin a place |
| OutRun 2006: Coast 2 Coast | USA, Europe | The road with the other cars, course, dial, times, score, hearts or position |
| Burnout 3: Takedown | Europe (Fr, De, It) | Where the rivals are, speed with its last half minute |
| FlatOut 2 | USA, Europe | Course with everybody on it, position, lap, drivers, dial; derbies and stunts |
| Need for Speed: Underground | Europe | Course, lap and position, times, table, dial with the nitrous |
| Need for Speed: Underground 2 | Europe | City map, dial, the race or the money |
| Need for Speed: Most Wanted | France; Black Edition USA | City map, dial, the race or the pursuit, money |
| Need for Speed: Carbon | France | City map with its districts, course, race, dial |
| Midnight Club 3: DUB Edition, and Remix | Europe | City map with races, garages and rivals, checkpoints, standings, dial, damage |
| Scarface: The World Is Yours | USA, Europe | Miami, the islands and the floors of buildings with the game's marks, the police and their search, money, health, balls, speed, weapon |
| Driv3r | USA, Europe | City map with the goal and the police, health, felony, damage, speed, weapon, clock |
| True Crime: New York City | Europe (Fr, Es, It) | All of Manhattan with the crime in each precinct, the streets around, badge, money, health, weapon, good and bad cop, task |
| The Godfather | France | City map with the families' places, money, health, respect, weapon, what there is to do, vendettas |
| Spider-Man (2002) | France | Compass and altimeter, health, web, foes, what the level is about |
| Spider-Man 2 | Europe (Fr, De, Es) | City map with the game's markers, health, reflexes, the wound-up jump |
| Ultimate Spider-Man | Europe (Fr, De, Es, It) | City map with the game's markers, health of heroes and foes |
| Batman Begins | Europe | Health, the enemy's card, the bars the game shows by turns |
| Batman: Rise of Sin Tzu | Europe | Both players' gauges and gadgets, goals, time |
| Mortal Kombat: Shaolin Monks | USA, Europe | Special moves, combos and fatalities by button, map of the room, both players' gauges |
| Marvel: Ultimate Alliance | USA, Europe | Explored map, the four heroes, powers, objectives, credits |
| Baldur's Gate: Dark Alliance, and II | Europe | Uncovered map, quest, gauges, spells, potions, gold, weight, what is in both hands |
| Beyond Good & Evil | Europe | Map of the floor, what there is to do, hearts, pearls, money, what Jade carries |
| Metal Gear Solid 2: Substance | Europe | Soliton radar with its alert phases, life and breath, weapon and item in use |
| Black | Europe | Both weapons with their rounds, health, first aid kits, grenades, objectives |
| Call of Duty 3 | Europe (Fr, It) | Compass or map with its marks, objectives, weapon in hand, grenades |
| Battlefield 2: Modern Combat | Europe (Fr, De, It) | Mission map with the radar, goals, health, vehicle, weapons, score, clock. The campaign only |
| The Lord of the Rings: The Return of the King | USA | The hero with his weapon, health, experience, arrows, momentum |
| Crash Twinsanity | Europe | The place with its gems, and the counters |
| Sonic Heroes | Europe | Score, time, rings, the team and its gauge |

## Install

KohakuX's APKs are the [releases of this repository](https://github.com/pandavaurien/KohakuX/releases).
To follow them, add `https://github.com/pandavaurien/KohakuX` to
[Obtainium](https://obtainium.imranr.dev/). The app can also check for updates
by itself (Settings).

KohakuX installs beside hakuX (its own app id, `io.github.pandavaurien.kohakux`)
and keeps its own data. To bring your saves over: in hakuX, Settings -> Xbox
hard disk -> **Back up everything**; in KohakuX, **Restore a backup**.

## Requirements

- An arm64 Android device (Android 9 or later) with Vulkan. Custom Turnip
  drivers can be loaded for Adreno GPUs.
- Your own game images (ISO or XISO), dumped from discs you own.
- For frame generation: Lossless Scaling's `Lossless.dll` (see above).

No BIOS, MCPX ROM or hard disk image is needed. KohakuX doesn't include any
copyrighted Xbox software.

## KohakuX is free

KohakuX, like hakuX, is free. If you paid for it in any way, you were scammed.
The only releases are this repository's.

## Building

See [android/README.md](android/README.md). Releases are signed with the
fork's own key, so a build of yours installs as an update only to a build
signed with the same key.

## AI-assisted development

KohakuX's changes to hakuX (the frame generation port and its settings, the
fork's identity and release setup, this README) were developed with the help
of an AI coding assistant (Claude, by Anthropic), directed and tested by the
maintainer on a real device. The code is open and reviewable like any other:
bug reports and reviews are welcome.

## Credits

- [hakuX](https://github.com/rfandango/hakuX) by rfandango: everything that
  makes it run Xbox games.
- The frame generation passes: the Eden Emulator Project's port of
  [lsfg-vk](https://github.com/PancakeTAS/lsfg-vk), by way of
  [ARMSX2](https://github.com/ARMSX2/ARMSX2).
- The DXBC to SPIR-V translator: [DXVK](https://github.com/doitsujin/dxvk),
  as packaged by [PancakeTAS/dxbc](https://github.com/PancakeTAS/dxbc).
- Lossless Scaling is its authors' work. KohakuX has nothing to do with them.

## License

KohakuX is free software under the GNU General Public License, version 3 or
later ([COPYING](COPYING)): anyone who distributes it, or a work based on it,
must make the complete source available under the same license. The code
ported from xemu (the MCPX APU), the frame generation code and the third-party
components keep their own licenses, listed in [LICENSE](LICENSE) and
[licenses/](licenses/).

## Notes

- KohakuX is not affiliated with Microsoft, the hakuX project, or Lossless Scaling.
