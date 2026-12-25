# In-game testing

Nothing here has been checked in game yet. Tick items off as you confirm them.

## Setup

1. Run `./gradlew :aoe-warnings:run` in the dev shell and enable the plugin.
2. Turn on the ID logging setting under **Developer**.
3. After a fight, note the boss, the rough time, and any mark that was missing, misplaced or the wrong size. The IDs are in `~/.runelite/logs/client.log`.

`known=false` in the log means the plugin has no entry for that ID. NPC lines always say `known=false`.

## General

- [ ] Marks clear after the attack, a world hop, a logout, and turning the plugin off and on mid-fight.
- [ ] Projectile countdowns turn red on the landing tick.
- [ ] Each boss toggle hides its marks.
- [ ] A boss's own notification works, and so does "Notify for all warnings". Each fires at most once per tick.

## Original bosses

- [ ] Lizardman shamans: one 5x5 area where the acid lands.
- [ ] Vorkath: the four modes turn on and off separately.
- [ ] Olm: bomb countdown, colours and heatmap; lightning, acid pools and crystal spikes.
- [ ] Falling rocks: 3x3 at Dusk, 1x1 at Verzik P1.
- [ ] Wintertodt: snowfall tiles appear and clear.

## New bosses, ID seen in other code

Check position and size.

- [ ] Scurrius: falling debris (1x1). A quick one to start with.
- [ ] Zalcano: rock fall (1x1), fire at the glowing rock (3x3).
- [ ] Alchemical Hydra: poison (3x3).
- [ ] Mad Angel: ball of light, green tile to stand on.
- [ ] Zebak: acid (1x1); jugs and cover rocks in green.
- [ ] Ba-Ba: rockfall and coffin blasts (1x1).
- [ ] Ocellus: floor cracks, bombs, debris and the phase 2 AoE.
- [ ] Ezekiel: star tiles; finale lightning appears about a tick before it hits.
- [ ] Dagon'hai: Saradomin lightning, Zamorak cauldron, Bandos shockwave ring.
- [ ] Bork: fire bomb and fire (both 3x3).
- [ ] Dreadnoth: blood thrown at the floor is marked, his ranged attack is not.
- [ ] Moia: infect projectile (1x1).

## New bosses, unconfirmed

The ID or size is weakly supported. Check that each mark appears at all, and on the right attack.

- [ ] Vet'ion: lightning (3x3).
- [ ] Vardorvis: spikes (1x1).
- [ ] Phantom Muspah: spikes (1x1).
- [ ] Araxxor: acid (1x1).
- [ ] Amoxliatl: icy floor (1x1); ice blocks in green.
- [ ] Hueycoatl: tail shockwave (1x1 per graphic).
- [ ] Maggot King: big carrion (3x3), small carrion (1x1), poison spit (3x3).
- [ ] Yama: meteors (5x5).
- [ ] Alchemical Hydra: lightning, fire and floor fire (1x1).
- [ ] Ba-Ba: rolling boulders and the faster rockfalls (1x1).
- [ ] Bork: drum debris (1x1).

## IDs to find with the logger

- [ ] Hueycoatl: glowing symbols (3001 is a guess).
- [ ] Vet'ion: shield bash.
- [ ] Ba-Ba: shockwave.
- [ ] Phantom Muspah: lightning clouds.
- [ ] Maggot King: sticky bile and carrion landing shadows.

## Not built

These need NPC tracking.

- Ezekiel's flying swords (NPC 16653).
- Yama's meteor NPC (14182, unconfirmed).
