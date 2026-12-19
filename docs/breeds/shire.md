---
title: Shire
parent: Breeds
nav_order: 8
---

# Shire
{: .no_toc }

England's largest draft horse, taller than a Clydesdale and just as patient. Heavy feathering on all four legs.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Class: Draft

Slowest and toughest. Four rows of storage by default, a chest *and* a second rider, no cart penalty, pulls the large cart, resists knockback (60%, 75% at bond 40, 90% at bond 100), half the usual spook chance.

Chest: **4 rows**. Body size: **large**, which decides how big its [mule](mules) foals come out.

See [Breeds](index#what-each-class-shares) for what every class shares.

## Breed ability: Intimidation

Hostile mobs that have locked onto you but haven't been hit by you yet get snorted and stamped at. They drop their target and back off for 5 seconds. Once you or the horse has hit something, the Shire won't talk it down.

| Bond | Effect |
|:---|:---|
| 0 | works on hostiles within 10 blocks |
| 40 | radius grows to 16 blocks |
| 100 | **Brick Break**, same as the [Belgian](belgian)'s. Off by default |

### Brick Break

At a gallop with a rider on board, running into a wall of breakable blocks **three tall** punches a **three-wide, three-tall** hole you can ride through. The horse takes 2 hearts of damage, and it needs **30 seconds** before it can do it again. Walking into a wall does nothing; you need real speed when you reach it.

Only blocks in the `icys-better-horses:horse_breakable` tag break: cobblestone, mossy cobblestone, cobblestone walls, bricks, mud bricks, packed mud, dirt, coarse dirt, gravel, sand, red sand, terracotta, glass, glass panes, snow blocks, hay bales, pumpkins, melons, and **wood**: planks, logs, wooden fences, fence gates, slabs, stairs, doors, trapdoors, pressure plates and buttons. Stone, deepslate and ore are safe. It won't break blocks in spawn protection or claims you can't edit.

Brick Break is **off by default**. Turn on `shire_brick` under `abilities.breed` in the config, or tick it under Breed abilities in the Mod Menu screen. See [Configuration](../configuration).

## Coats

11 coats, each its own texture. Foals have their own versions of every coat.

| Coat |
|:---|
| Black |
| Bay |
| Brown |
| Dark Brown |
| Grey |
| Chestnut |
| Blue Roan |
| Bay with Blaze |
| Black with White Feather |
| Brown with White Feather |
| Roan with White Feather |

{: .note }
> The handbook shows these as a live model you can page through. If a coat is added to the mod, it appears there without the page being edited.

## Where to find them

Broadleaf and mixed forest:

- Forest
- Birch Forest
- Old Growth Birch Forest
- Windswept Forest
- Dark Forest

{: .tip }
> Hold an [Upgraded Saddle](../equipment/upgraded-saddle) and look at a wild horse to check its breed, gender, speed, and jump before you commit to taming it.

---

## Related pages

- [All breeds](./): the full comparison table
- [Genetics & breeding](../genetics): how Shire foals inherit coat and stats
- [Spawning](../spawning): how horse spawning works across biomes
