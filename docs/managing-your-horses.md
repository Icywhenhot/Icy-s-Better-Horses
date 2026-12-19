---
title: Managing your horses
nav_order: 6
---

# Managing your horses
{: .no_toc }

The roster, the whistle, and getting a horse back when it's far away or dead.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Opening the roster

Press <kbd>G</kbd> to open **Your Horses**. It lists every horse, donkey and mule registered to you, wherever it is: following you, parked at home, or standing in another dimension.

If you haven't tamed anything yet:

> You don't have any horses yet.

Long lists scroll, with an arrow at whichever edge has more rows behind it. Selecting a horse shows a live 3D preview on the right, so you can tell your six chestnut mares apart at a glance.

{: .note }
> A server can switch the roster off with `horse_management`. Pressing <kbd>G</kbd> then shows *"The horse management screen is turned off"*. The whistle key and the info screen still work.

---

## What each row shows

Each row has the horse's name, and under it its gender (Gelding and Spayed Mare included) and where it is:

| Second line | Meaning |
|:---|:---|
| A dimension, e.g. **Overworld** | The horse is loaded right now |
| **Resting** | The horse is in an unloaded chunk. It's safe and still answers the whistle. |
| **Fallen** | The horse died. It can be [summoned back or forgotten](#bringing-a-horse-back). |

Your active horse has a small coloured marker at the left edge of its row.

On the right of each row are its buttons: **Whistle**, **Send Home** and a **Disown** pennant. A fallen horse shows **Summon** and **Forget** instead.

## The preview pane

Under the 3D model, three lines describe the selected horse:

| Line | Meaning |
|:---|:---|
| **X, Y, Z** | Where the horse is standing |
| **Bond N** | Current bond out of 100 |
| **Home set** / **No home** | Whether the horse has a saved home |

For a horse loaded near you the coordinates follow it live. For a resting horse it's the last place it stood before its chunk unloaded, which is where it still is. Coordinates are in the horse's own dimension, so a horse resting in the Nether at `120, 68, -340` is at Nether coordinates.

The **Set Active** button sits below the preview. It marks this horse as the one your <kbd>P</kbd> whistle calls, and reads **Active** once it is.

---

## The whistle

Press <kbd>P</kbd> on foot to whistle. One horse answers:

1. your **active** horse, if you've set one on the roster;
2. otherwise the horse you rode last, if it's loaded and in range;
3. otherwise your nearest loaded horse in range;
4. otherwise the last horse you rode, even if it's resting.

The **Whistle** button on the roster calls that particular horse instead.

What happens next depends on where the horse is:

| Where the horse is | What it does |
|:---|:---|
| Loaded, within 32 blocks | Switches to **Follow** and walks to you |
| Loaded, further than 32 blocks | Appears **8 to 12 blocks behind you**, out of your line of sight where it can find a spot, and comes trotting up |
| Resting in an unloaded chunk | Same as above: it's brought out of storage and turns up behind you |

So you hear the whistle, turn around, and there's your horse on its way. Either way it ends up on **Follow**. If a villager or other mob was riding it, they're thrown off.

### Whistle range

By default the whistle reaches **anywhere** in the same dimension. A server can shorten it with `whistle_range` in the [config](configuration#tuning). The slider goes from 16 blocks up to 4,096 in steps, then **Infinite**. With a range set, a resting horse answers only if the last place it stood is within range.

### Only one horse comes back

Calling a resting horse loads a fresh copy of it from storage next to you. The mod tracks which copy is current, so if the chunk with the old body loads later, the old body is removed. You never end up with two of the same horse.

### When the whistle doesn't work

| Message | What it means |
|:---|:---|
| *Build some bond with this horse before it will answer your whistle.* | It's at bond 0. One point is enough. See [bonding](ownership-and-bonding#gaining-bond). |
| *That horse is in another dimension.* | The whistle never crosses dimensions. Go there and call it. |
| *That horse is too far away to hear your whistle.* | It's outside the server's whistle range. Get closer. |
| *Unhitch the cart before calling or teleporting this horse.* | A horse towing a [cart](equipment/horse-cart) can't be whistled or sent home. **Mules** are the exception: they bring the cart with them. |
| *There is no safe space for this horse nearby.* | Nowhere to put it down. Step out of the cave or off the ledge and try again. |
| *That horse can't be found any more.* | The horse no longer exists, usually removed by an admin. A horse that died shows as **Fallen** instead. |

The messages say donkey or mule when that's what you're calling.

While you're mounted, <kbd>P</kbd> opens the [Horse Info screen](horse-info-screen) instead. If any of your horses is fighting or bolting, <kbd>P</kbd> calls them all off instead of summoning anything; see [Combat](combat#calling-them-off).

---

## Orders and home

The [command wheel](command-wheel) (<kbd>R</kbd> while looking at your horse) gives the everyday orders:

| Order | What the horse does |
|:---|:---|
| **Follow** | Walks after you and stops about 3 blocks away |
| **Stay** | Holds its spot, even after you log out |
| **Wander** | Grazes within 16 blocks of where you gave the order |
| **Set Home** | Saves its current spot as home and switches to Stay |
| **Return Home** | Walks home, then switches to Stay |

When you get off your own horse it starts to **wander** around that spot. A server can make it follow you or stay instead with `dismount_command` in the [config](configuration#tuning).

### Send Home

**Send Home** on the roster puts the horse straight back at its saved home, without walking, and sets it to Stay. It works on a resting horse too. If it never had a home:

> No home set for this horse.

Set one first with **Set Home** on the wheel. A horse whose home is in another dimension won't go: *"That horse's home is in another dimension."*

{: .tip }
> Set a home at your base. Then whistle the horse to you anywhere, ride out, and send it home from the roster when you're done.

---

## Disown

The **Disown** pennant releases the horse back into the wild. A dialog asks *"Are you sure? \<name\> goes back to the wild."* with **Disown** and **Cancel**.

The horse itself isn't deleted. It stays where it is, untamed, and starts grazing. What it loses is everything that made it yours: ownership, its bond, its saved home and its place on your roster.

{: .warning }
> **The bond does not come back.** You can tame the same horse again, but it starts from bond 0.
>
> You can't disown a horse that's still carrying anything: *"Take your equipment off this horse before disowning it."* That covers the saddle, armour, gear slots, the chest and its contents, a banner, and a cart's chest or plough. The button flashes red until it's bare.

The [Horse Info screen](horse-info-screen) has the same **Disown** button for the horse you're riding.

---

## Bringing a horse back

A horse that dies stays on the roster, darkened and marked **Fallen**, with two buttons:

| Button | What it does |
|:---|:---|
| **Summon** | Brings the horse back two blocks in front of you, for **10 XP levels** by default. Free in Creative. The cost shows next to the button, in red if you can't afford it. |
| **Forget** | Removes it from the roster for good, after a confirmation: *"\<name\> will be gone for good."* |

The preview shows what the horse will come back with, for example *Bond 60 → 40*: it loses **20 bond** by default, never going below 0. Everything else is the same horse, with the same name, breed, coat, gender and stats. It comes back at full health and on Follow.

{: .warning }
> **Gear doesn't come back.** A horse drops its saddle, armour, chest and everything in it where it dies, as in vanilla. The summoned horse arrives bare, so go back for the pile. A cart it was towing stays where it fell.

Summoning fails if you're at the server's [ownership limit](ownership-and-bonding#how-many-horses-you-can-own) or short of levels (*"You don't have enough levels to summon this horse."*). The server sets the cost with `revive_xp_levels` and `revive_bond_loss`, and `horse_revival` turns it off so a dead horse stays dead. See [Configuration](configuration#tuning).

---

## Your horses are safe if the mod is removed

Breed horses are saved in a form vanilla Minecraft can read, with all the mod's data tucked into a backup tag. If you remove the mod for a while, they load as plain vanilla horses (skeleton and zombie horses as their vanilla versions) instead of being deleted. Put the mod back and they come back as they were, with breed, coat, stats, bond and owner.

---

## Related pages

- [Ownership & bonding](ownership-and-bonding): bond, trust and the ownership limit
- [Command wheel](command-wheel): follow, stay, wander and home
- [Horse Info screen](horse-info-screen): the detailed stat view
- [Riding improvements](riding): the inventory switcher and what happens when you dismount
- [Advancements](advancements): **Stable Genius** wants ten horses at once
