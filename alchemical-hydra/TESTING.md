# In-game testing

Nothing here has been checked in game yet. Tick items off as you confirm them.

## Setup

1. Run `./gradlew :alchemical-hydra:run` in the dev shell and enable the plugin.
2. Turn on the settings that are off by default and needed below:
   - **General**: Hydra immunity outline, Fountain occupancy outline, Fountain Ticks, Hide prayer on special attack, Show HP until phase change.
   - **Special Attacks**: Lightning outline, Poison outline.
3. For anything wrong, note the phase, the attack count and how many ticks a timer was off by. A recording helps most.

## General

- [ ] Nothing is drawn outside the Hydra's room, and it all clears on leaving, a world hop, a logout, and turning the plugin off.
- [ ] Turning the plugin on mid-fight picks the Hydra up, and the fountain ticks stay blank until the vents have fired once.
- [ ] After a kill and a new fight, the counts start again from the first attack.

## Prayer

- [ ] The box in the bottom right shows the prayer the Hydra will hit with next, and the attacks left before it switches. Red means you are not praying it, orange means it is the last attack of the style, green means it is safe.
- [ ] The prayer tab icon is highlighted (cyan for magic, green for ranged) and follows the switch. The highlight is gone when another tab is open.
- [ ] The count stays right if the Hydra attacks with both styles at once, and fixes itself if it was out.
- [ ] Enraged phase: the prayer switches after every attack.
- [ ] Hide prayer on special attack hides both the box and the highlight for the special, in every phase. In the flame phase it also hides them while the Hydra is not attacking you.

## Special attacks

- [ ] The special box appears three attacks before the special, in the phase's icon, and counts down to 0. It turns orange at 1 and red at 0.
- [ ] Poison: the special comes after three attacks, then every nine. Lightning and flame: the same.
- [ ] Poison outline: the tiles the poison lands on are marked until it lands.
- [ ] Lightning outline: the lightning tiles are marked in the lightning phase only.
- [ ] The changes to the outline widths and colours apply straight away.

## Fountains and vents

- [ ] Fountain ticks: nothing is drawn until the count is known, then the number is on all three fountains. The count is right for the first firing, which is 11 ticks after the Hydra appears at the lobby, and for the later ones, every 8.
- [ ] Note what the fountain ticks do when you log in inside the room mid-fight: they start from the Hydra spawning event, which may be wrong there.
- [ ] Fountain font settings (style, shadow, size, colour, offset) apply, and do not change the health text's.
- [ ] Fountain outline: the current phase's fountain is outlined, brighter when the Hydra is standing on it, and gone once the defences are neutralised.
- [ ] Hydra immunity outline: the Hydra is outlined in the phase's colour while its defences are up. The outline is thicker on its fountain.

## Health

- [ ] The health shown is how much damage is left until the phase changes, 0 or nothing from the last phase.
- [ ] The health text settings apply, and do not change the fountain ticks'.

## Stun

- [ ] When the Hydra stuns you, a box with an entangle icon and an exclamation mark shows the stun ticks counting down from 7.
- [ ] The stun icon looks right: the exclamation mark was centred over the entangle icon, and the original may have put it elsewhere.
