---
title: Horse Info screen
nav_order: 5
---

# The Horse Info screen
{: .no_toc }

Everything about the horse under you, on one page.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Opening it

Press <kbd>P</kbd> **while mounted** to open a profile of the horse you're riding. It works on donkeys, mules and undead horses too.

On foot the same key [whistles](managing-your-horses#the-whistle) your horse instead, so the screen only opens from the saddle.

---

## What it shows

The title is the horse's name if it has one, otherwise *Horse Info*.

| Field | Meaning |
|:---|:---|
| **Gender** | Male or Female, or **Gelding** / **Spayed Mare** for a [gelded](ownership-and-bonding#gelding) horse |
| **Breed** | The breed, donkey breed, mule or undead variant. A cross-bred horse gets a **(mix)** tag. |
| **Coat** | The coat's name, from the breed's palette |
| **Bond** | Current value out of 100, with a bar |
| **Speed** | Blocks per second, with a bar |
| **Jump** | Height in blocks, with a bar |
| **Health** | Maximum hit points, with a bar |
| **Treat** | The horse's [favourite treat](ownership-and-bonding#favourite-treat), or **???** until you've found it |

Speed and jump include the bond bonus, so they rise as you bond.

### Mule lineage

On a mule, hover over the **Breed** line for its family tree: which horse breed and which donkey breed it came from, and which abilities it took from each parent at bond 0, 40 and 100. Tiers you haven't reached yet stay hidden.

## Reading the bars

Each bar fills toward the best value any horse in the mod can reach, not this horse's own maximum:

| Stat | Full bar at |
|:---|:---|
| Speed | **29.75 blk/s** |
| Jump | **16.45 blocks** |
| Health | **60 HP** |

No horse fills all three. The speed bar belongs to a fully bonded skeleton horse, the jump bar to a fully bonded Race horse or mule, and the health bar to a Giganteus. A draft horse showing a third of the speed bar is not a bad draft horse. If a datapack changes the stat ranges, the bars follow.

A short bar means room to grow. Some of that comes from [bonding](ownership-and-bonding#what-bond-gives-you), worth up to +75% speed and +50% jump at 100 bond, and the rest from [breeding](genetics) better stock within the breed's range.

---

## Disowning from the saddle

A **Disown Horse** button sits at the bottom. It does the same as the [roster's](managing-your-horses#disown) button: after a confirmation the horse goes back to the wild. It refuses while the horse still carries any gear, and the button flashes red.

---

## The quick stats overlay

You don't have to mount a horse to size it up. **Hold an [Upgraded Saddle](equipment/upgraded-saddle) and look at any horse**, wild or tamed, and a **Horse Stats** panel appears at the top of the screen:

- Gender
- Breed
- Speed in blocks per second
- Jump height in blocks

It works on donkeys, mules and undead horses too, and on horses you don't own, including a [Wrangler's](wrangler) stock. If you run Jade, the panel moves down so it doesn't cover Jade's tooltip.

{: .tip }
> Scanning a herd with the saddle in hand costs nothing and saves a lot of wasted taming. Look for the breed you want *and* a high starting speed, because bonding multiplies what's already there.

---

## Related pages

- [Ownership & bonding](ownership-and-bonding): how to raise those bars
- [Breeds](breeds/): what each breed brings
- [Genetics & breeding](genetics): where gender, breed and coat come from
- [Managing your horses](managing-your-horses): the roster view of every horse you own
