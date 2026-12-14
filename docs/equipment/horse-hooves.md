---
title: Horseshoe
parent: Equipment
nav_order: 2
---

# Horseshoe
{: .no_toc }

Everyday tack for rough country, and the one piece of saddle gear you can enchant.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Crafting

{% include craft.html id="horse_hooves_gear" %}

Cheap enough to shoe every horse you own.

---

## What it does

Put it in the **Horseshoe** slot of an [Upgraded Saddle](upgraded-saddle). The shoes show up on the horse's hooves.

| Effect | Detail |
|:---|:---|
| **Powder snow walking** | The horse walks across powder snow instead of falling through |
| **Fall damage reduction** | Halves fall damage |

That makes shoes the default choice for mountains, snowy biomes, and anywhere the terrain is vertical. For *big* drops you want the [Glidewing Harness](horse-stabilizer) instead. Shoes reduce fall damage; the harness can cancel it.

---

## Enchanting

Horseshoes take seven enchantments. Apply them at an **anvil** with enchanted books, or put the shoe straight on an **enchanting table**, where it rolls the ones that aren't treasure enchantments.

| Enchantment | Max level | On the horse |
|:---|:---:|:---|
| **Frost Walker** | II | Freezes water into frosted ice as the horse runs over it |
| **Feather Falling** | IV | Each level cuts another 12% off the fall damage left after the shoe's halving |
| **Soul Speed** | III | Faster on soul sand and soul soil: +40.5% at level I, +10.5% per level after that |
| **Depth Strider** | III | Moves better through water, a third of the way per level |
| **Fire Aspect** | II | Kicks and charges set the target on fire for 4 seconds per level. Flames trail from the hooves while a charge is building |
| **Knockback** | II | Kicks and charges shove targets further. Level II also throws them upward |
| **Momentum** | II | Added by the mod. The [charge](../combat) winds up 25% faster per level |

Frost Walker and Depth Strider can't go on the same shoe, the same as on boots.

{: .note }
> Momentum, Feather Falling, Depth Strider and Knockback can all come from the enchanting table. Frost Walker and Soul Speed are treasure enchantments, so you need books. Fire Aspect only goes on with a book at an anvil.

### Frost Walker

A horse in Frost Walker shoes leaves a trail of **frosted ice** behind it as it runs over water, the same as a player in frost-walker boots. Rivers, lakes, and coastline stop being obstacles. You just ride across.

The freeze radius grows with the enchantment level. The trail is sampled along the horse's movement so fast horses don't outrun the ice and drop through gaps.

{: .warning }
> Frost Walker freezes water. **Lava is still lava.** Riding into it will kill your horse regardless of what it's wearing.

### Momentum

The mod's own enchantment, only for horseshoes. A horse builds up its charge by galloping in a straight line. With Momentum it gets there faster: the wind-up is divided by 1.25 at level I and 1.5 at level II. See [Combat](../combat) for how charging works.

{: .note }
> The enchantment is unrelated to the **Momentum** breed ability that Percherons, Icelandics and Przewalski's horses have. That one lets them push through cobwebs, berry bushes, soul sand and honey.

---

## Disabling

Horseshoes can be switched off server-side with the `hooves` config toggle. Disabled, the item stays craftable and still shows on the horse, but it gives no effects and none of its enchantments work. See [Configuration](../configuration).

---

## Related pages

- [Glidewing Harness](horse-stabilizer): for falls shoes can't save you from
- [Combat](../combat): charging and kicking
- [Riding improvements](../riding): the rest of the terrain handling
- [Recipes](../recipes)
