---
title: Recipes
nav_order: 13
---

# Recipes
{: .no_toc }

Every craft in the mod, in one page.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Full material cost

What it takes to fully equip one horse, from scratch:

| Item | Materials |
|:---|:---|
| [Upgraded Saddle](equipment/upgraded-saddle) | 5 diamonds, 1 saddle, 3 copper |
| [Horseshoes](equipment/horse-hooves) | 7 copper, 1 leather |
| [Horse Medkit](equipment/horse-medkit) | 3 wool, 2 golden carrots, 1 regen potion, 3 golden apples |
| [Glidewing Harness](equipment/horse-stabilizer) | 18 copper, 4 gold, 1 leather *(includes 2 canisters)* |
| [Horse Cart](equipment/horse-cart) | 10 planks, 8 sticks, 2 slabs *(includes 2 wheels)* |
| [Stable Handbook](equipment/stable-handbook) | 1 book, 1 piece of Better Horses gear |

Copper is the backbone of the tack room, so budget around **28 copper ingots** for a full kit with both a stabilizer and hooves.

---

## Upgraded Saddle

{% include craft.html id="upgraded_saddle" %}

Unlocks all five gear slots. → [Details](equipment/upgraded-saddle)

---

## Horseshoes

{% include craft.html id="horse_hooves_gear" %}

Powder snow walking, halved fall damage, and seven enchantments including the mod's own Momentum. → [Details](equipment/horse-hooves)

---

## Horse Medkit

{% include craft.html id="horse_medkit_gear" %}

One-shot auto-heal below half health. Wool can be any colour. → [Details](equipment/horse-medkit)

---

## Canister

{% include craft.html id="canister" %}

You need **two** per stabilizer, and one refuels a spent stabilizer on an anvil. → [Details](equipment/canister)

---

## Glidewing Harness

{% include craft.html id="horse_stabilizer_gear" %}

Slows long falls and can cancel the damage. Wears out after about 2 minutes of gliding. → [Details](equipment/horse-stabilizer)

---

## Wheel

{% include craft.html id="wheel" %}

Component only. You need **two** per cart, and any wood type works. → [Details](equipment/wheel)

---

## Horse Cart

{% include craft.html id="horse_cart_gear" %}

One item, three bodies: Buggy, Wagon or [Stagecoach](equipment/stagecoach), picked on the cart screen. Any wood type. → [Details](equipment/horse-cart)

---

## Stable Handbook

{% include craft.html id="stable_handbook" %}

**Shapeless:** 1 Book + any one piece of Better Horses gear.

Qualifying items: Upgraded Saddle, Horseshoe, Horse Medkit, Canister, Glidewing Harness, Wheel, Horse Cart. A plain chest doesn't count any more.

A Wheel is only planks and sticks, so this is still craftable on day one. → [Details](equipment/stable-handbook)

---

## Saddle Rack

<div class="craft">
  <div class="craft-grid" role="img" aria-label="Crafting grid for Saddle Rack">
    <span class="slot slot-empty"></span>
    <span class="slot" title="Leather"><img src="{{ '/assets/items/leather.png' | relative_url }}" alt="Leather" loading="lazy"></span>
    <span class="slot slot-empty"></span>
    <span class="slot" title="Planks (any wood)"><img src="{{ '/assets/items/planks.png' | relative_url }}" alt="Planks (any wood)" loading="lazy"></span>
    <span class="slot" title="Planks (any wood)"><img src="{{ '/assets/items/planks.png' | relative_url }}" alt="Planks (any wood)" loading="lazy"></span>
    <span class="slot" title="Planks (any wood)"><img src="{{ '/assets/items/planks.png' | relative_url }}" alt="Planks (any wood)" loading="lazy"></span>
    <span class="slot" title="Stick"><img src="{{ '/assets/items/stick.png' | relative_url }}" alt="Stick" loading="lazy"></span>
    <span class="slot slot-empty"></span>
    <span class="slot" title="Stick"><img src="{{ '/assets/items/stick.png' | relative_url }}" alt="Stick" loading="lazy"></span>
  </div>
  <span class="craft-arrow" aria-hidden="true">&rarr;</span>
  <div class="craft-result">
    <span class="craft-result-name">Saddle Rack</span>
  </div>
</div>
<p class="craft-legend"><span class="craft-qty">1&times;</span>Leather · <span class="craft-qty">3&times;</span>Planks (any wood) · <span class="craft-qty">2&times;</span>Stick</p>

Hangs a Saddle or Upgraded Saddle, on a wall or standing on the floor, and is the Wrangler's workstation. → [Details](equipment/western-gear#saddle-rack)

---

## Dyeing western gear

The [western gear](equipment/western-gear) can't be crafted, only bought or looted. What you can craft is a colour change:

| Recipe | Result |
|:---|:---|
| Cowboy Hat + any dye | Dyed Cowboy Hat |
| Chaps + any dye | Dyed Chaps |
| Cowboy Boots + any dye | Dyed Cowboy Boots |
| Poncho (any colour) + one dye | Poncho in that dye's colour, one for each of the sixteen dyes |

The hat, chaps and boots take a tint like leather armour, and you can re-dye them as often as you like. The Sombrero can't be dyed.

---

## Tag-based ingredients

Several recipes accept tags rather than specific items, so modded materials work too:

| Recipe | Tag | Means |
|:---|:---|:---|
| [Wheel](equipment/wheel), [Horse Cart](equipment/horse-cart), [Saddle Rack](equipment/western-gear#saddle-rack) | `#minecraft:planks`, `#minecraft:wooden_slabs` | Any wood type, mixed freely |
| [Horse Medkit](equipment/horse-medkit) | `#minecraft:wool` | Any colour |
| [Stable Handbook](equipment/stable-handbook) | `#icys-better-horses:stable_handbook_ingredients` | Any of the seven gear items |
| Hat, chaps and boot dyeing | `#minecraft:dyes` | Any dye |

---

## Related pages

- [Equipment overview](equipment/): what each piece is for and when it's worth making
- [Western gear](equipment/western-gear): the outfit, the Saddle Rack and the Bill of Sale
- [Configuration](configuration): disabling gear server-side
