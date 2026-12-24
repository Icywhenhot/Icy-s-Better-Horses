---
title: Breeds
nav_order: 10
has_children: true
---

# Breeds
{: .no_toc }

Eighteen horse breeds in six classes, seven donkey breeds, mules in three sizes, and six kinds of undead horse. The class sets the stat range and a shared set of perks; the breed decides which abilities you get, and they grow at bond 40 and bond 100.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## How breeds work

Every horse carries a **breed** alongside its gender and coat. Breed decides its class and stats, its abilities, which coats it can roll, and which biomes it appears in.

Breed is visible on the [Horse Info screen](../horse-info-screen), and in the quick stats overlay when you hold an [Upgraded Saddle](../equipment/upgraded-saddle) and look at a horse.

{: .note }
> **Horses already in your world keep their breed.** The mod infers a breed from the vanilla coat a horse was wearing, then gives it one of that breed's own coats. Coats with no clean match are filed as [Mustang](mustang). Vanilla donkeys, mules, and skeleton and zombie horses are turned into the mod's own versions.

[Bond](../ownership-and-bonding) 40 and bond 100 are the two unlocks. Every ability can be switched off in the [config](../configuration).

### What each class is worth

Speed and jump are what the [Horse Info screen](../horse-info-screen) shows you, in blocks per second and blocks of jump height. A horse rolls somewhere inside its range at birth, and bond lifts speed and jump from there, up to +75% speed and +50% jump strength at bond 100.

| Class | Speed (blk/s) | Jump (blk) | Health | Breeds |
|:---|:---:|:---:|:---:|:---|
| Race | 11-15 | 3.3-6.1 | 15-20 | Thoroughbred, Arabian, Quarter Horse |
| War | 9-15 | 2.2-5.6 | 25-40 | Friesian, Andalusian, Mustang |
| Western | 8-15 | 2.2-4.3 | 15-30 | Morgan, American Paint, Appaloosa |
| Pony | 8-13 | 2.2-4.3 | 25-40 | Icelandic, Haflinger |
| Draft | 7-10 | 1.1-3.3 | 35-50 | Percheron, Clydesdale, Shire, Belgian |
| Wild | own ranges | own ranges | own ranges | Giganteus, Przewalski's Horse, Tarpan |
| Donkey | 8-12 | 2-4 | 35-50 | all seven [donkeys](donkeys) |
| Mule | 7-15 | 1.1-6.1 | 15-50 | [mules](mules) |
| Skeleton | 10-17 | 3-5 | 15-20 | skeleton, stray and sculk [horses](undead) |
| Zombie | 8-11 | 2-4 | 39-54 | zombie, husk and drowned [horses](undead) |

The three wild horses each have their own ranges:

| Wild breed | Speed (blk/s) | Jump (blk) | Health |
|:---|:---:|:---:|:---:|
| [Giganteus](giganteus) | 7-11 | 1.5-2.6 | 40-60 |
| [Przewalski's Horse](przewalski) | 9-13 | 2.2-3.8 | 25-35 |
| [Tarpan](tarpan) | 10-14 | 2.5-4.3 | 22-32 |

All of these numbers can be changed with a datapack. See [Configuration](../configuration).

### What each class shares

| Class | Shared perks |
|:---|:---|
| Race | **Long Stride**: +5% speed with a rider at bond 40, +10% at bond 100 |
| War | **Steady Nerve**: never spooks and never rears when hit. **Field Medic**: a medkit lasts 2x as long, 2.5x at bond 40, 3x at bond 100. Hits hard when charging |
| Western | **Road Sense**: +10% speed on paths, gravel, cobblestone, stone bricks and similar road blocks, +20% at bond 40, +50% at bond 100 |
| Pony | **Sure Feet**: two-block step. **Light Landing**: no fall damage under 15 blocks. **Snowshoes**: walks on powder snow. **Easy Rest**: heals half a heart every 20s, 15s at bond 40, 10s at bond 100 |
| Draft | **Dead Weight**: resists knockback 60%, 75% at bond 40, 90% at bond 100. **Born to Pull**: no cart speed penalty, pulls the large cart. Carries a chest and a second rider at once. Half the usual spook chance |
| Wild | Hard to tame, bonds at half speed, may throw its rider below bond 100, shies away from people. See [wild class traits](giganteus#wild-class-traits) |
| Donkey | Never spooks, two-block step, pulls the large cart, hunts wild wolves and foxes. Armour gives 25% less protection |
| Mule | **Sure-Footed**: no fall damage under 8 blocks. Pulls the large cart |
| Skeleton, Zombie | Never spook. See [Undead horses](undead) |

Most horses spook 10% of the time when something startles them (7% at bond 40, 5% at bond 100). Draft horses spook half as often, wild horses twice as often.

---

## All eighteen horse breeds at a glance

| Breed | Class | Ability | Coats | Size | Common biomes |
|:---|:---|:---|:---:|:---|:---|
| [Thoroughbred](thoroughbred) | Race | Top End | 7 | medium | Plains, Sunflower Plains, Meadow… |
| [Arabian](arabian) | Race | Endurance | 8 | small | Desert, Badlands, Eroded Badlands… |
| [Quarter Horse](quarter) | Race | Standstill Burst | 8 | medium | Plains, Sunflower Plains, Savanna… |
| [Friesian](friesian) | War | Presence, Dressage | 5 | medium | Dark Forest, Forest, Pale Garden… |
| [Andalusian](andalusian) | War | Guarded, Second Chance | 8 | medium | Meadow, Cherry Grove, Flower Forest… |
| [Percheron](percheron) | Draft | Momentum, Chain Charge | 8 | large | Old Growth Spruce Taiga, Forest, Meadow… |
| [Clydesdale](clydesdale) | Draft | Ironclad, Bulwark, Deflection | 8 | large | Windswept Hills, Windswept Gravelly Hills, Windswept Forest… |
| [Shire](shire) | Draft | Intimidation, Brick Break | 11 | large | Forest, Birch Forest, Old Growth Birch Forest… |
| [Belgian](belgian) | Draft | Storage Draft, Brick Break | 9 | large | Taiga, Old Growth Spruce Taiga, Old Growth Pine Taiga… |
| [Icelandic](icelandic) | Pony | Momentum, Winter Coat, Clear Head | 8 | small | Snowy Plains, Snowy Taiga, Ice Spikes… |
| [Mustang](mustang) | War | Wild Instincts, Hardy, Mending | 8 | medium | Plains, Savanna, Windswept Hills… |
| [Haflinger](haflinger) | Pony | Packhorse, Hearthlight | 5 | small | Snowy Slopes, Grove, Meadow… |
| [Morgan](morgan) | Western | Easy Keeper, Adaptable | 7 | small | Plains, Sunflower Plains, Forest… |
| [American Paint](american-paint) | Western | Trail Blazer, Spoils | 8 | medium | Plains, Sunflower Plains, Savanna… |
| [Appaloosa](appaloosa) | Western | Night Eyes, Herding, Feeding | 5 | medium | Plains, Wooded Badlands, Savanna Plateau… |
| [Giganteus](giganteus) | Wild | Mammoth Hitch, Forager, Broad Back, Earthshaker | 4 | large | Snowy Plains, Grove, Ice Spikes |
| [Przewalski's Horse](przewalski) | Wild | Momentum, Sidestep, Untouchable | 3 | small | Plains, Savanna, Windswept Hills… |
| [Tarpan](tarpan) | Wild | Fury, Rush, Vanish | 5 | small | Forest, Birch Forest, Flower Forest… |

Size decides the size of [mule](mules) foals. Several breeds also have one-off coats you unlock with a name tag; see [Named coats](../named-coats).

[Donkeys](donkeys), [mules](mules) and [undead horses](undead) have their own pages.

---

## Which breed lives where

Wild horses spawn on their own, apart from the normal horse herds. For donkeys see [Donkeys](donkeys#where-donkeys-spawn), for undead see [Undead horses](undead#how-they-spawn).

| Biome | Breeds |
|:---|:---|
| Badlands | [Arabian](arabian), [Mustang](mustang) |
| Birch Forest | [Morgan](morgan), [Shire](shire), [Tarpan](tarpan) (wild), [Thoroughbred](thoroughbred) |
| Cherry Grove | [Andalusian](andalusian) |
| Dark Forest | [Friesian](friesian), [Shire](shire) |
| Desert | [Arabian](arabian) |
| Eroded Badlands | [Arabian](arabian) |
| Flower Forest | [Andalusian](andalusian), [Tarpan](tarpan) (wild) |
| Forest | [Andalusian](andalusian), [Belgian](belgian), [Friesian](friesian), [Morgan](morgan), [Percheron](percheron), [Shire](shire), [Tarpan](tarpan) (wild), [Thoroughbred](thoroughbred) |
| Frozen Peaks | [Haflinger](haflinger), [Icelandic](icelandic) |
| Grove | [Giganteus](giganteus) (wild), [Haflinger](haflinger), [Icelandic](icelandic) |
| Ice Spikes | [Giganteus](giganteus) (wild), [Icelandic](icelandic) |
| Jagged Peaks | [Haflinger](haflinger), [Icelandic](icelandic) |
| Meadow | [Andalusian](andalusian), [Haflinger](haflinger), [Morgan](morgan), [Percheron](percheron), [Tarpan](tarpan) (wild), [Thoroughbred](thoroughbred) |
| Old Growth Birch Forest | [Shire](shire) |
| Old Growth Pine Taiga | [Belgian](belgian), [Clydesdale](clydesdale) |
| Old Growth Spruce Taiga | [Belgian](belgian), [Friesian](friesian), [Percheron](percheron) |
| Pale Garden | [Friesian](friesian) |
| Plains | [American Paint](american-paint), [Andalusian](andalusian), [Appaloosa](appaloosa), [Morgan](morgan), [Mustang](mustang), [Percheron](percheron), [Przewalski's Horse](przewalski) (wild), [Quarter Horse](quarter), [Tarpan](tarpan) (wild), [Thoroughbred](thoroughbred) |
| Savanna | [American Paint](american-paint), [Arabian](arabian), [Mustang](mustang), [Przewalski's Horse](przewalski) (wild), [Quarter Horse](quarter) |
| Savanna Plateau | [Appaloosa](appaloosa), [Arabian](arabian), [Przewalski's Horse](przewalski) (wild), [Quarter Horse](quarter) |
| Snowy Plains | [Giganteus](giganteus) (wild), [Icelandic](icelandic) |
| Snowy Slopes | [Haflinger](haflinger), [Icelandic](icelandic) |
| Snowy Taiga | [Icelandic](icelandic) |
| Sparse Jungle | [American Paint](american-paint), [Mustang](mustang) |
| Stony Peaks | [Haflinger](haflinger) |
| Sunflower Plains | [American Paint](american-paint), [Appaloosa](appaloosa), [Morgan](morgan), [Przewalski's Horse](przewalski) (wild), [Quarter Horse](quarter), [Thoroughbred](thoroughbred) |
| Taiga | [Belgian](belgian), [Friesian](friesian) |
| Windswept Forest | [Clydesdale](clydesdale), [Shire](shire) |
| Windswept Gravelly Hills | [Clydesdale](clydesdale) |
| Windswept Hills | [Clydesdale](clydesdale), [Mustang](mustang), [Przewalski's Horse](przewalski) (wild) |
| Windswept Savanna | [Arabian](arabian), [Przewalski's Horse](przewalski) (wild), [Quarter Horse](quarter) |
| Wooded Badlands | [Appaloosa](appaloosa), [Mustang](mustang) |

Modded biomes are covered too, through the common `c:` biome tags. See [Spawning](../spawning#modded-biomes).

---

## Related pages

- [Genetics & breeding](../genetics): passing breed and coat to foals
- [Spawning](../spawning): spawn weights, group sizes, and biome coverage
- [Horse Info screen](../horse-info-screen): reading a horse's breed and coat
- [Advancements](../advancements): **Gotta Tame 'Em All** wants all eighteen horse breeds
