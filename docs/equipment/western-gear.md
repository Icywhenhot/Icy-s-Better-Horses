---
title: Western gear
parent: Equipment
nav_order: 10
---

# Western gear
{: .no_toc }

Hats, ponchos, chaps and boots for the rider, plus the Saddle Rack and the Bill of Sale from the Wrangler's yard.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Where it comes from

None of the clothing can be crafted. You buy it from a **[Wrangler](../wrangler)**, the horse-selling villager whose workstation is the [Saddle Rack](#saddle-rack), and [bandits](../bandits) sometimes drop a hat. The only crafting is dyeing.

| Item | Wrangler level | Price | Other source |
|:---|:---|:---:|:---|
| [Cowboy Boots](#chaps-and-cowboy-boots) | Apprentice | 6 emeralds | |
| [Chaps](#chaps-and-cowboy-boots) | Journeyman | 9 emeralds | |
| [Cowboy Hat](#cowboy-hat) | Journeyman | 12 emeralds | Bandits, 5% when you kill one |
| [Sombrero](#sombrero) | Journeyman, savanna Wranglers only | 12 emeralds | |
| [Poncho](#poncho) | Expert | 12 emeralds | |

Each of these trades can be used 3 times before the Wrangler restocks.

All five are **decorative**. They take the armour slots but give **no armour points** at all, so you're trading protection for looks. Each one goes on like armour: right-click with it or drop it in the slot.

---

## The full outfit

Wear a hat (Cowboy Hat **or** Sombrero), a Poncho, Chaps and Cowboy Boots at the same time, then ride. Any horse you're **steering** runs **10% faster**. Colours don't matter.

The bonus is on the horse, not on you. It switches on within half a second of mounting and goes away when you get off or take a piece off. Passengers in the second seat don't give it, only the rider in control.

{: .note }
> The 10% is the `outfit_horse_speed` value in the mod's `wrangler.json` tuning file, so a pack or server can change it. See [Configuration](../configuration).

{: .tip }
> Wearing all four at once earns the **Howdy, Partner** advancement. You don't have to be riding for that.

---

## Cowboy Hat

The classic. **Dyeable**: craft it with any dye to change its colour, as many times as you like.

The Wrangler sells it in dark brown. **Bandits** wear hats in their own region's colours, and one killed by a player has a **5%** chance to drop its hat, already dyed. Desert, plains, savanna and taiga bandits wear hats; snow bandits don't, so they never drop one. The drop chance is `hat_drop_chance` in the `bandits.json` tuning file.

## Sombrero

Wranglers from **savanna** villages sell a Sombrero instead of a Cowboy Hat. It can't be dyed, but it counts as the hat for the full outfit.

## Poncho

Comes in all sixteen dye colours:

<div class="craft craft-shapeless" aria-label="The sixteen poncho colours">
<span class="slot" title="White"><img src="{{ '/assets/items/poncho_white.png' | relative_url }}" alt="White poncho"></span>
<span class="slot" title="Light Gray"><img src="{{ '/assets/items/poncho_light_gray.png' | relative_url }}" alt="Light gray poncho"></span>
<span class="slot" title="Gray"><img src="{{ '/assets/items/poncho_gray.png' | relative_url }}" alt="Gray poncho"></span>
<span class="slot" title="Black"><img src="{{ '/assets/items/poncho_black.png' | relative_url }}" alt="Black poncho"></span>
<span class="slot" title="Brown"><img src="{{ '/assets/items/poncho_brown.png' | relative_url }}" alt="Brown poncho"></span>
<span class="slot" title="Red"><img src="{{ '/assets/items/poncho_red.png' | relative_url }}" alt="Red poncho"></span>
<span class="slot" title="Orange"><img src="{{ '/assets/items/poncho_orange.png' | relative_url }}" alt="Orange poncho"></span>
<span class="slot" title="Yellow"><img src="{{ '/assets/items/poncho_yellow.png' | relative_url }}" alt="Yellow poncho"></span>
<span class="slot" title="Lime"><img src="{{ '/assets/items/poncho_lime.png' | relative_url }}" alt="Lime poncho"></span>
<span class="slot" title="Green"><img src="{{ '/assets/items/poncho_green.png' | relative_url }}" alt="Green poncho"></span>
<span class="slot" title="Cyan"><img src="{{ '/assets/items/poncho_cyan.png' | relative_url }}" alt="Cyan poncho"></span>
<span class="slot" title="Light Blue"><img src="{{ '/assets/items/poncho_light_blue.png' | relative_url }}" alt="Light blue poncho"></span>
<span class="slot" title="Blue"><img src="{{ '/assets/items/poncho_blue.png' | relative_url }}" alt="Blue poncho"></span>
<span class="slot" title="Purple"><img src="{{ '/assets/items/poncho_purple.png' | relative_url }}" alt="Purple poncho"></span>
<span class="slot" title="Magenta"><img src="{{ '/assets/items/poncho_magenta.png' | relative_url }}" alt="Magenta poncho"></span>
<span class="slot" title="Pink"><img src="{{ '/assets/items/poncho_pink.png' | relative_url }}" alt="Pink poncho"></span>
</div>

Unlike the other pieces, a poncho doesn't take a tint. Each colour is its own pattern. Craft any poncho with a dye to turn it into that colour's poncho.

A Wrangler sells the poncho of its village:

| Village | Poncho |
|:---|:---|
| Plains | Red |
| Desert | Brown |
| Savanna | Yellow |
| Taiga | Light blue |
| Snowy | White |
| Jungle | Green |
| Swamp | Purple |

## Chaps and Cowboy Boots

Both **dyeable**, the same way as the hat. Wranglers sell tan chaps and dark brown boots.

### Undyed items

Undyed gear looks the same in your inventory as it does when worn. The hat is dark brown, the poncho is red, the chaps are tan and the boots are dark brown. Once you dye a piece, it keeps that colour. Gear from Wranglers and bandits already has its colour.

---

## Saddle Rack

A wooden stand for showing off a saddle, and the **Wrangler's workstation**.

| | | |
|:---:|:---:|:---:|
| | Leather | |
| Planks | Planks | Planks |
| Stick | | Stick |

Any planks work. You get one rack.

- **Placing:** click a wall to hang it on the wall, or the floor to stand it up. A wall rack needs a solid block behind it; a standing one needs something solid under it. Break the support and the rack drops.
- **Hanging a saddle:** right-click it with a **Saddle** or an [Upgraded Saddle](upgraded-saddle). Right-click with an empty hand to take it back.
- **Breaking it** drops the rack and whatever saddle was on it.

{: .note }
> Only plain saddles hang. A renamed or otherwise modified saddle won't go on, because the rack only remembers *which* saddle it holds, not its details.

**Hiring a Wrangler:** place a Saddle Rack in a village and an unemployed villager can take it as a job site, the same way a farmer takes a composter. Wranglers also spawn in their own houses in plains, desert, savanna, taiga and snowy villages.

---

## Bill of Sale

You don't craft these. A Wrangler sells one **for each horse in its pens**. The bill names the horse's kind and lists its base speed, jump and health, so you know what you're buying before you pay.

Prices run from **40 to 64 emeralds**, higher for better horses.

To claim the horse, take the bill to that exact horse and **right-click it**. The horse is tamed to you and the bill is used up. Right-clicking one of the Wrangler's horses without a bill, or with the bill for a different horse, does nothing but tell you so:

> This horse belongs to the Wrangler.

> This bill of sale is for a different horse.

{: .tip }
> Claiming a horse with a bill earns the **Fair and Square** advancement.

---

## Related pages

- [The Wrangler](../wrangler): where all of this is sold
- [Bandits](../bandits): where the dropped hats come from
- [Recipes](../recipes): the Saddle Rack and dye recipes
- [Advancements](../advancements): Howdy, Partner, Fair and Square, Dead or Alive
- [Upgraded Saddle](upgraded-saddle)
