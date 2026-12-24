---
title: Undead horses
parent: Breeds
nav_order: 21
---

# Undead horses
{: .no_toc }

Six kinds of undead horse roam at night: skeleton, stray and sculk on one side, zombie, husk and drowned on the other. Each comes in small, medium and large, and each one can be tamed and bonded like a living horse.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## The two families

| | Skeleton family | Zombie family |
|:---|:---|:---|
| Kinds | Skeleton, Stray, Sculk | Zombie, Husk, Drowned |
| Speed | 10-17 blocks/s | 8-11 blocks/s |
| Jump | 3-5 blocks | 2-4 blocks |
| Health | 15-20 | 39-54 |
| Chest | 3 rows | 3 rows |

Skeletons are the fastest horses in the mod and the most fragile. Zombies are slow and take a beating.

Every undead horse:

- never spooks,
- is always an adult and **can't breed** or be gelded,
- can be tamed the normal way, by riding it until it stops throwing you.

The small, medium and large versions only differ in looks. Their stats come from the family.

## Skeleton family abilities

Skeleton, stray and sculk horses all get these:

| Bond | Effect |
|:---|:---|
| 0 | **Borrowed Breath**: the rider's air runs out half as fast underwater |
| 40 | **Deathless Dive**: the rider can breathe underwater |
| 100 | **Deep Run**: underwater, press the Rear key for a short dash. 10s cooldown |

They barely slow down in water and don't throw you off when they go under, so you can ride one along the bottom.

They're easily weighed down, though: wearing horse armor or carrying a chest gives them Slowness I.

## Zombie family abilities

Zombie, husk and drowned horses all get these:

| Bond | Effect |
|:---|:---|
| 0 | **Rotten Rations**: they eat rotten flesh, and it's always their favourite treat |
| 40 | **Corpse Fuel**: feeding rotten flesh gives +15% damage to all their attacks for 20s. **Spreading Rot**: their attacks give Weakness I for 4s |
| 100 | Spreading Rot gives Weakness II and Hunger for 5s |

Rotten flesh heals them and counts toward taming an untamed one, the same way a snack does for a living horse.

## Stray horse

A skeleton horse from the snow.

**Frost Charge**: anything a stray horse [charges](../combat) gets Slowness II for 5 seconds. Works at every bond level.

**Found in:** Snowy Plains, Ice Spikes, Snowy Taiga, Snowy Slopes, Grove, Frozen Peaks, Jagged Peaks, Frozen River, Snowy Beach, and modded biomes tagged `c:is_snowy`. One in four has a stray riding it.

## Sculk horse

A skeleton horse from the Deep Dark.

| Bond | Effect |
|:---|:---|
| 0 | **Soft Steps**: never sets off sculk sensors, shriekers or wardens as it moves. **Kin of the Deep**: wardens never target it |
| 100 | **Warden Lull**: wardens won't target the rider either, and wardens within 48 blocks forget their anger at them |

Hit a warden, from the saddle or with the horse, and Kin of the Deep and Warden Lull both stop working for **30 seconds**.

**Found in:** Deep Dark. One in three has a skeleton riding it.

## Husk horse

A zombie horse from the desert.

| Bond | Effect |
|:---|:---|
| 0 | **Sun-Baked**: always has Fire Resistance |
| 100 | **Shared Shade**: the rider has Fire Resistance too while mounted |

**Found in:** Desert, all badlands biomes, and modded biomes tagged `c:is_desert`. One in four has a husk riding it.

## Drowned horse

A zombie horse from the sea floor.

| Bond | Effect |
|:---|:---|
| 0 | **Drowned Lungs**: the rider can breathe underwater. **Riverbed Stride**: it sinks, can be ridden underwater, and loses much less speed in water |
| 100 | **Deep Run**: the same underwater dash as the skeleton family. 10s cooldown |

**Found in:** any ocean, standing on the sea floor.

## Skeleton and zombie horse

The plain kinds have only their family abilities.

**Found in:** Plains, Sunflower Plains, Meadow, and modded biomes tagged `c:is_plains`. Each spawn is a coin flip between a skeleton and a zombie.

---

## How they spawn

Undead horses don't use the normal animal spawning. Every 30 seconds **at night**, for each player, the game looks at the biome the player is standing in and rolls once:

| Kind | Chance per roll | Rider |
|:---|:---:|:---|
| Sculk | 1 in 40 | skeleton, 1 in 3 |
| Stray | 1 in 60 | stray, 1 in 4 |
| Husk | 1 in 30 | husk, 1 in 4 |
| Drowned | 1 in 50 | none |
| Skeleton or zombie | 1 in 80 | none |

The horse appears 24 to 48 blocks away. Sculk horses spawn within 10 blocks above or below you, so you need to be down in the Deep Dark yourself. Nothing spawns if there's already a horse of the same kind within 96 blocks of you, or if the `doMobSpawning` game rule is off. Riders don't spawn on Peaceful.

Wild undead horses despawn like monsters when you walk away. Tame one, name it, or put it on a lead to keep it.

A vanilla skeleton or zombie horse, for example one from a skeleton trap once the trap has gone off, turns into a skeleton or zombie horse of random size. The stray, sculk, husk and drowned horses have their own spawn eggs, which also pick a random size.

---

## Related pages

- [Combat](../combat): charging and kicking
- [Ownership & bonding](../ownership-and-bonding): how bond grows
- [Spawning](../spawning): the rest of the spawning rules
- [All breeds](./): the full comparison table
