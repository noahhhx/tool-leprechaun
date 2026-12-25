# In-game testing

Nothing here has been checked in game yet. Tick items off as you confirm them.

## Setup

1. Run `./gradlew :inferno:run` in the dev shell and enable the plugin.
2. Turn on the settings that are off by default and needed below:
   - **Safespots**: the three NPC overlays (non-safespotted, temporary safespotted, safespotted).
   - **Extra**: Spawn Timer Infobox. Turn it on before Zuk spawns.
   - **Blobs**: Indicate Blob Death Location.
   - **Meleers**: Dig Timer.
   - **Zuk**: Ticks on Zuk Shield.
3. For anything wrong, note the wave, the monster, and how many ticks a timer was off by. A recording helps most.

## General

- [ ] Everything clears on leaving, a world hop, a logout, and turning the plugin off.
- [ ] Turning the plugin on mid-wave picks up the monsters already there.
- [ ] Nothing is drawn outside the Inferno.
- [ ] The frame rate holds up on busy waves with Tile Safespots set to Area.

## Waves

- [ ] The wave number and monster list are right, starting from wave 1.
- [ ] After logging out and back in, the list stays hidden until the next wave message, then shows the right wave.
- [ ] Changing the wave colours applies straight away.

## Prayers

- [ ] The highlight sits on the right prayer icon: red when you need to switch, green when you are praying it.
- [ ] The descending boxes line up with the prayer icons and reach them as the attack happens.
- [ ] The bottom right box shows the prayer, including with Prayer Display Mode set to `BOTTOM_RIGHT`.

## Attack timers

The count should reach 1 on the tick before the attack.

- [ ] Bat.
- [ ] Blob: the timer, and the prayer shown for its detection tick.
- [ ] Meleer: the attack timer, and the longer one after it digs.
- [ ] Ranger.
- [ ] Mager: the attack timer, and the longer one after it resurrects a monster.
- [ ] Jad: the prayer appears in time to react, on wave 67 and with three Jads on wave 68.

## Safespots

The NPC pathing was rebuilt, so check this closely.

- [ ] Tile colours match what can hit you: white none, red melee, green ranged, blue magic, and mixed colours for two prayers.
- [ ] Tiles needing all three prayers are left unmarked.
- [ ] Tiles behind the pillars are right, and update when a pillar falls.
- [ ] Monsters blocking each other are taken into account.
- [ ] Each monster has one outline: red can attack you, yellow has to move first, green cannot reach you.

## Monsters

- [ ] Nibblers are outlined, with the most central one in a different colour.
- [ ] A dead blob's tile appears, counts down and clears.
- [ ] Jad healers that are not on you are outlined.
- [ ] Meleer dig timer: note the count when it digs. The original author never pinned this down.

## Zuk

- [ ] The predicted shield position appears once the shield has reached both ends, and is where the shield is when Zuk attacks.
- [ ] After the healers spawn, the marked tiles follow the shield.
- [ ] A second attempt does not show a prediction from the first.
- [ ] The spawn timer restarts when a ranger and mager set spawns, pauses between 600 and 480 health, and resumes below 480.
- [ ] Zuk's healers that are not on you are outlined.

## Unconfirmed timings

These come from the original plugin, which was unsure or never tested them.

- [ ] Zuk's first timer, set to 12 ticks just after the shield first moves. It could be 10 or 11.
- [ ] Zuk's timer after the healers spawn, set to 7 ticks.

## Not built

- Attack timers, prayers and safespots for the small blobs a blob splits into. The original did not have them either.
