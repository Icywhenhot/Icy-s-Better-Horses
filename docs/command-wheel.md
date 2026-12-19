---
title: Command wheel
nav_order: 4
---

# The command wheel
{: .no_toc }

Five orders for the horse in front of you.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Opening it

Look at a tamed horse and press <kbd>R</kbd>. The wheel opens with five commands. Click one to give the order, or click outside the wheel to close it without changing anything.

The wheel works on horses you own and on horses whose owner has [trusted](commands) you, within 12 blocks. Donkeys and mules take the same orders.

## The two styles

The wheel comes in two looks. Pick one with **Command wheel style** in the HUD part of the [config](configuration), or set `radial_style` in the config file.

| Style | Looks like | How you pick |
|:---|:---|:---|
| **Horseshoe** (default) | A horseshoe with five nails | Move the mouse toward a nail. The nail glows and a label pops out beside it. |
| **Dial** | A ring split into five wedges | Hover a wedge. It lifts outward. |

Both send the same five commands. The horseshoe puts them on its nails in this order: Follow and Wander on the upper left and right, Stay and Return Home below them, and Set Home on the bottom nail.

---

## The five commands

### Follow

The horse trails after you, stopping about **3 blocks** away so it doesn't shove you around. It moves at 1.2× its normal walking pace, so a bonded horse keeps up well.

A horse also switches to Follow when you [whistle](managing-your-horses#the-whistle) for it.

### Stay

The horse holds position and won't wander off. Use it when you're going somewhere a horse can't follow: down a ravine, into a cave, through a one-block gap.

### Wander

The horse grazes and roams inside a **32×32 area** centred where you gave the order (16 blocks each way). If it drifts past the edge it walks back in. Good for a pasture where you want it to look alive without leaving.

This is also what your horse does by default when you get off it.

### Set Home

Saves the horse's current position as its **home**, then puts it on Stay. You'll see:

> Home location set.

Each horse remembers one home. Setting a new one replaces the old.

### Return Home

Sends the horse back to its saved home. It walks there in stages of 32 blocks; if home is still further than that after a stage, or it gets stuck, it skips ahead to home. Once it arrives it switches to Stay. With no home set:

> No home set for this horse.

{: .tip }
> To send a horse home from anywhere without it walking, use **Send Home** on the [roster](managing-your-horses#send-home).

---

## Command reference

| Command | Effect | Notes |
|:---|:---|:---|
| **Follow** | Trails you, stops at about 3 blocks | 1.2× walking pace |
| **Stay** | Holds position | Survives you logging out |
| **Wander** | Roams a 32×32 area | Centred where the order was given |
| **Set Home** | Saves this spot as home | Also switches the horse to Stay |
| **Return Home** | Goes back to the saved home | Needs a home. Switches to Stay on arrival. |

---

## Related pages

- [Ownership & bonding](ownership-and-bonding): trust and bond
- [Managing your horses](managing-your-horses): the whistle and sending a horse home from anywhere
