# Swift Reel

Fabric mod for Minecraft 26.3 / 26.4. Fast fishing that keeps the game's own catches.

- Cast into water and a fish comes right away (`maxLureTicks`), swims to the bobber in up to a second (`maxApproachTicks`), bites, and the rod reels itself in (`autoReel`, `reelDelayTicks`).
- After reeling in by itself the rod casts again (`autoRecast`, `recastDelayTicks`) while you stay put. Sneak, walk off, look away, switch items or reel in by hand to stop. It also stops when the inventory is full or the rod is about to break.
- The catch is the game's own: the fishing loot table (fish added by other mods included), treasure only in open water, Luck of the Sea, luck effects, fishing stats and advancements, experience, rod wear with Unbreaking and Mending. Swift Reel only shortens the waits and does the right-click for you.
- Works with any rod that is a fishing rod item. Server-side: clients don't need it.
- API for other mods (companions are not players, so they cannot throw a real bobber): `SwiftReel.catchFor(level, fisher, waterPos, rod, fishOnly)` rolls the game's fishing loot for any entity, `SwiftReel.waitTicks(level, fisher, rod)` gives a wait capped by `companionMaxWaitTicks`. Soulfellow companions use it when it is installed.

Config: `config/swiftreel.json` (`enabled`, `maxLureTicks`, `maxApproachTicks`, `autoReel`, `reelDelayTicks`, `autoRecast`, `recastDelayTicks`, `inCreative`, `companionMaxWaitTicks`).

License: MIT.
