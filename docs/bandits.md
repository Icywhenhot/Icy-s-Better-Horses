---
title: Bandits
nav_order: 8.6
---

# Bandits
{: .no_toc }

Mounted outlaws with crossbows. They ride in patrols, circle you while they reload, take turns charging, and join raids from the second wave on.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Where they come from

Bandits replace pillager patrols. Whenever the game would spawn a pillager patrol, there's a **50%** chance the whole patrol is bandits instead. Everything else about patrol spawning is vanilla: same times, same places, same group sizes, and none at all on Peaceful.

Each patrol has a **captain**, the patrol's leader. Captains ride a Giganteus with an ominous banner hanging from it.

A bandit spawns on foot and calls up its horse the moment it lands, so you'll usually only ever see them mounted. Ordinary bandits ride whatever breed lives in that biome, or a random breed if none does.

There's also a Bandit spawn egg in the creative tab, and operators can summon a patrol with [`/horse bandits`](commands#summoning-bandits).

### What they look like

Their outfit depends on the biome:

| Region | Biomes |
|:---|:---|
| Snow | Anything tagged `c:is_snowy` or `c:is_icy` |
| Desert | `c:is_desert` |
| Savannah | `c:is_savanna` or `c:is_badlands` |
| Taiga | `c:is_taiga` |
| Plains | Everywhere else |

Each region has a few looks for the rank and file and one for its captain.

---

## How they fight

Bandits are crossbow raiders. They ignore players in Creative, the same as pillagers do.

When a bandit spots you, it gives a loud whistle so the rest of the gang knows. Only one whistle goes up per gang every ten seconds or so, so a whole patrol doesn't all whistle at once.

Mounted bandits don't just stand and shoot:

- **They circle you.** The gang spreads out around you in a ring about 3.5 blocks out and keeps riding round while they reload.
- **They take turns charging.** A bandit with a loaded crossbow backs off, then rides straight through you with a [horse charge](combat#running-them-down). Only one bandit charges at a time, and each waits at least 8 seconds before trying again.
- **They shoot from the ring.** Bolts only fly once a bandit has had you in sight for a moment.

A bandit charge hits for 80% of a normal charge from that horse's class, and has the usual **50%** chance to knock you out of the saddle. With `horse_charge` or `horse_combat` off in the [config](configuration#combat-toggles), bandits still circle and shoot but never charge.

Bandit bolts pass straight through other raiders and their horses, so they don't shoot each other. In a raid they also never charge their allies.

If you hurt a bandit's horse, the bandit comes after you.

---

## Getting them off their horses

[Charge into a mounted bandit](combat#knocking-riders-off) and there's a 50% chance it comes off. A horse [defending you](combat#coming-to-your-aid) can do the same.

A dismounted bandit doesn't give up on its horse. If the horse is within 48 blocks it walks back to it, whistling every few seconds once it's more than 6 blocks away, and the horse comes to meet it. It tries for up to **30 seconds**, then forgets the horse. Once it's back in the saddle it rejoins whatever its gang is fighting.

If its horse dies, a bandit fights on foot like a pillager.

---

## Their horses

Bandit horses are saddled. **40%** of ordinary bandits put armour on their horse, and captains always do. When there is armour, it's rolled from these weights:

| Armour | Weight |
|:---|:---:|
| Leather | 40 |
| Copper | 25 |
| Iron | 20 |
| Gold | 12 |
| Diamond | 3 |

The weights add up to 100, so they read as percentages. Kill the horse and its saddle and armour always drop.

### Keeping one

Kill the bandit and leave the horse alive, and you can keep it. It's still wild though, and it was trained by someone else: you can climb on, but it **ignores your reins** until you've tamed it. Break it in the normal way, by riding it until it stops bucking you off or by feeding it. Once it's tamed it rides like any other horse, saddle and armour included.

A bandit horse with no bandit never despawns on its own, but if the bandit despawns while still riding it, the horse goes with it.

---

## Raids

Bandits also ride with raids. From the **second wave** on, every wave brings **2** extra bandits.

Each wave has a **30%** chance that one of those bandits takes over as the wave's leader. It takes the banner from the old leader and rides out on a Giganteus like a patrol captain.

Bandits in a raid don't despawn, the same as other raiders. Mounted bandits outside a raid can despawn when nobody is near, the same as a pillager patrol, unless they're on a lead.

---

## Loot

- A bandit drops what a pillager would: its crossbow, sometimes.
- Any bandit except the snow ones has a **5%** chance to drop its cowboy hat when a player kills it. Snow bandits wear no cowboy hat, so they have nothing to drop.
- Captains drop an Ominous Bottle, like a pillager captain.
- The horse's saddle and armour, if you kill the horse instead.

The hat counts towards the [cowboy outfit](wrangler#the-outfit).

---

## Tuning and turning them off

Every number on this page lives in `better_horses/ability/bandits.json`. See [Datapack tuning](datapack-tuning#bandits) for the full list.

To get rid of bandits:

- `{"patrol_chance": 0}` stops bandit patrols. Pillager patrols come back as normal.
- `{"raid_bandits_per_wave": 0}` keeps bandits out of raids.

[Turning things off](datapack-tuning#turning-things-off) has the complete datapack for both.

---

## Related pages

- [Combat](combat): charges, unseating and defending
- [The Wrangler](wrangler): villagers who ride out against raiders
- [Datapack tuning](datapack-tuning#bandits): every bandit number
- [Commands](commands#summoning-bandits): `/horse bandits`
