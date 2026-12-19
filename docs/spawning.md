---
title: Spawning
nav_order: 12
---

# Spawning
{: .no_toc }

Horses now live almost everywhere: mountains, taigas, deserts, snowfields, badlands. Wild horses, donkeys and undead horses each have their own rules on top.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## What changed

In vanilla, horses spawn in exactly five biomes:

- Plains
- Sunflower Plains
- Savanna
- Savanna Plateau
- Windswept Savanna

Better Horses adds horse spawns to **every biome that any of its [fifteen herd breeds](breeds/) calls home**, around thirty vanilla biomes, spanning deserts, badlands, taigas, forests, meadows, snowfields, and mountain peaks.

Where you explore decides what you find. When a horse spawns, it picks one of the breeds that live in that biome, weighted by each breed's spawn weight (5 for every breed by default). The [breeds index](breeds/#which-breed-lives-where) has a biome-to-breed lookup table.

On top of the herds:

- The three [wild horses](#wild-horses) have their own spawns.
- [Donkeys](#donkeys) spawn in their own biomes as one of seven breeds.
- [Undead horses](#undead-horses) appear around players at night.
- **Mules never spawn naturally.** You breed them. See [Mules](breeds/mules).

---

## Spawn parameters

| Setting | Default | Config key |
|:---|:---|:---|
| Spawn weight | **5** | `tuning.spawn_weight` |
| Group size | **2-6** horses | `tuning.spawn_group_min` / `_max` |
| Minimum creature spawn probability | **0.10** | `tuning.spawn_probability_floor` |

All three are editable. Setting the weight to `0` stops the mod adding horse, wild horse and donkey spawns, which is what you want if another mod in the pack manages animal spawning. Biomes that already spawn horses or donkeys keep them, and undead horses aren't affected. See [Configuration](configuration#tuning).

Two rules keep this from being intrusive:

1. **Biomes that already have horses are left alone.** If a biome spawns horses in vanilla, or another mod already added them, Better Horses doesn't stack a second entry on top. No double spawn rates in the plains.
2. **The probability floor only applies where it's needed.** If a biome had no horses *and* a creature spawn probability below 0.10, it's raised to 0.10 so horses actually appear. Biomes already above that keep their own value.

### Herds

Wild horses that are close to each other form a herd of up to 12 behind one lead horse. They graze near each other, then walk or trot to a new spot as a group, and stragglers catch up.

Once in a while the whole herd breaks into a gallop across open ground. Hitting one of them sends them all running from you, the one you hit included. A herd with one of the [wild horses](#wild-horses) in it also bolts together when you come near holding a weapon. Donkeys herd with other donkeys, and they don't bolt.

Only untamed horses herd, whatever their breed. A horse leaves its herd for good once you tame it, and for as long as you have it mounted or leashed. A horse you disown goes feral again and can join one. Servers can switch herds off with `wild_herds` in the [config](configuration).

### Turning one breed off

Each breed has a `spawn_weight` in its datapack file, `data/icys-better-horses/better_horses/breed/<breed>.json`. Set it to `0` and that breed stops being picked for natural spawns. See [datapack hooks](configuration#datapack-hooks).

---

## Where horses can spawn

A horse needs light level **above 8**, so daylight or a well-lit area, same as vanilla animals, plus one of these blocks underneath:

| Category | Blocks |
|:---|:---|
| Standard | Anything in the `animals_spawnable_on` tag (grass and friends) |
| Ground | Dirt, sand, gravel, stone, terracotta |
| Cold | Snow, snow blocks, powder snow, ice, packed ice |

That block list is what makes mountain and snow spawning work. Vanilla horses need grass; a Better Horses [Icelandic](breeds/icelandic) can spawn on packed ice in an Ice Spikes biome, and a [Haflinger](breeds/haflinger) on the stone of a Jagged Peak. The same rules apply to wild horses.

---

## Wild horses

The [Giganteus](breeds/giganteus), [Przewalski's Horse](breeds/przewalski) and [Tarpan](breeds/tarpan) are not part of the normal herd roll. Each has its own spawn entry:

| Breed | Weight | Group | Biomes |
|:---|:---:|:---:|:---|
| Giganteus | 1 | 1 | Snowy Plains, Grove, Ice Spikes |
| Przewalski's Horse | 2 | 2-4 | Plains, Sunflower Plains, Savanna, Savanna Plateau, Windswept Savanna, Windswept Hills |
| Tarpan | 2 | 2-4 | Forest, Birch Forest, Flower Forest, Meadow, Plains |

The Giganteus always turns up alone. Their biome lists are tags in `data/icys-better-horses/tags/worldgen/biome/spawns_wild/`.

## Donkeys

Every biome in a donkey breed's list gets a donkey spawn (weight 1, groups of 1 to 3) unless it already spawns donkeys. Each donkey picks one of the breeds that live in that biome. A donkey that spawns somewhere no breed lives becomes a random breed.

| Breed | Biomes |
|:---|:---|
| Andalusian | Plains, Sunflower Plains, Meadow |
| Asinara | Stony Shore, Windswept Savanna |
| Mammoth | Plains, Savanna |
| Miniature | Flower Forest, Meadow, Cherry Grove |
| Pêga | Savanna, Savanna Plateau |
| Poitou | Swamp |
| Zamorano-Leonés | Windswept Hills, Windswept Gravelly Hills, Windswept Forest |

The tags are `spawns/<breed>_donkey`, for example `spawns/poitou_donkey`.

## Undead horses

Undead horses don't use normal spawning at all. At night, every 30 seconds, each player has a small chance of one appearing 24 to 48 blocks away, depending on the biome they stand in: sculk horses in the Deep Dark, strays in snowy biomes, husks in deserts and badlands, drowned on the ocean floor, and skeleton or zombie horses in plains and meadows. Only one of each kind spawns within 96 blocks of you at a time.

The full table of chances and riders is on [Undead horses](breeds/undead#how-they-spawn).

---

## Modded biomes

Out of the box, modded biomes get horses through the common **`c:` biome tags** that most biome mods use. Each herd breed has a second list of convention tags, used only for biomes from other mods:

| Breed | Convention tags |
|:---|:---|
| Thoroughbred | `c:is_plains`, `c:is_forest`, `c:is_birch_forest` |
| Arabian | `c:is_desert`, `c:is_badlands`, `c:is_savanna` |
| Quarter Horse | `c:is_plains`, `c:is_savanna` |
| Friesian | `c:is_dark_forest`, `c:is_forest`, `c:is_taiga` |
| Andalusian | `c:is_plains`, `c:is_forest`, `c:is_floral` |
| Percheron | `c:is_plains`, `c:is_forest` |
| Clydesdale | `c:is_windswept`, `c:is_hill` |
| Shire | `c:is_forest`, `c:is_birch_forest`, `c:is_dark_forest` |
| Belgian | `c:is_taiga`, `c:is_forest` |
| Icelandic | `c:is_snowy`, `c:is_icy` |
| Mustang | `c:is_plains`, `c:is_savanna`, `c:is_badlands`, `c:is_windswept` |
| Haflinger | `c:is_mountain` |
| Morgan | `c:is_plains`, `c:is_forest`, `c:is_birch_forest` |
| American Paint | `c:is_plains`, `c:is_savanna` |
| Appaloosa | `c:is_plains`, `c:is_plateau` |

These are a fallback. If a modded biome is also listed in a breed's main tag, only the main tags are used to pick the breed.

Wild horses and donkeys only use their own lists. Undead horses also read `c:is_snowy` (strays), `c:is_desert` (husks) and `c:is_plains` (skeleton and zombie horses).

### Adding biomes by hand

If you want a modded biome to host a particular breed, add it to that breed's main tag with a datapack:

```
data/icys-better-horses/tags/worldgen/biome/spawns/mustang.json
```

```json
{
  "replace": false,
  "values": [
    "biomesoplenty:prairie",
    "terralith:yellowstone"
  ]
}
```

`"replace": false` matters. It adds your biomes to the mod's own list instead of wiping it, so vanilla plains still work.

There are fifteen herd tags, one per breed: `spawns/thoroughbred`, `spawns/icelandic`, `spawns/shire`, and so on. The modded fallback lists live in `spawns_modded/<breed>`. Put a biome in one tag and that breed can spawn there. Put the same biome in several and the game rolls between them, weighted by each breed's `spawn_weight`.

{: .tip }
> Match the breed to the biome rather than dumping every breed into every modded biome. An [Icelandic](breeds/icelandic) belongs in a modded snowfield, a [Shire](breeds/shire) in a modded old-growth wood.

You don't need a separate "turn horses on here" step. The umbrella tags `icys-better-horses:spawns_horses` and `spawns_horses_modded` just include the per-breed tags, so a biome in any one of them is a horse biome.

---

## Finding a specific breed

1. Look up the breed on its page, or use the [biome lookup table](breeds/#which-breed-lives-where).
2. Travel to one of its biomes.
3. Hold an [Upgraded Saddle](equipment/upgraded-saddle) and look at each horse to read its breed off the overlay before taming.

Some breeds are much easier than others. Plains alone hosts eight herd breeds plus two wild ones, so a plains herd is a lottery. Narrow biomes are more predictable: an [Arabian](breeds/arabian) in the desert, a [Friesian](breeds/friesian) in a pale garden, an [Icelandic](breeds/icelandic) on the snowy taiga.

{: .tip }
> Chasing **Gotta Tame 'Em All** (own all eighteen horse breeds)? Work through the biome table rather than wandering. [Cherry Grove](breeds/andalusian), [Pale Garden](breeds/friesian), [Eroded Badlands](breeds/arabian) and [Stony Peaks](breeds/haflinger) each host exactly one herd breed. For the [Giganteus](breeds/giganteus), search Snowy Plains, Grove and Ice Spikes; it is rare and always alone.

---

## Related pages

- [Breeds](breeds/): every breed, with biome ranges
- [Undead horses](breeds/undead): night spawns
- [Genetics & breeding](genetics): breeding what you catch
- [Advancements](advancements): **Gotta Tame 'Em All**
