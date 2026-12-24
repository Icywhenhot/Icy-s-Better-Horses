---
title: Getting started
nav_order: 2
---

# Getting started
{: .no_toc }

From a wild horse to a fully equipped mount.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Default controls

Three keys do most of the work, and six more cover riding. All nine are rebindable in **Options → Controls → Icy's Better Horses**, or through Mod Menu if you have it installed.

| Key | Name | What it does |
|:---|:---|:---|
| <kbd>P</kbd> | Horse Whistle / Info | Calls your active horse. While mounted, opens the [Horse Info screen](horse-info-screen) instead. Calls horses off a fight. |
| <kbd>R</kbd> | Horse Command Wheel | Opens the [radial command menu](command-wheel) while looking at a horse you own. |
| <kbd>G</kbd> | Manage Horses | Opens the [roster](managing-your-horses) of every horse you own, wherever they are. |
| <kbd>V</kbd> | Gear Up | Shifts up through the [gaits](riding#gaits) while riding. |
| <kbd>Z</kbd> | Gear Down | Shifts back down, all the way to a halt. |
| <kbd>H</kbd> | Rear | Makes the horse you're riding, or looking at, [rear up](riding#rearing). |
| <kbd>Left Ctrl</kbd> | Free Look | Held: look anywhere without the horse [turning](riding#free-look). |
| <kbd>Left Alt</kbd> | Open Cart | Opens the [cart](equipment/horse-cart#the-cart-screen) you're riding or looking at. |
| <kbd>B</kbd> | Toggle Horse Charge | Turns your own [charge](combat) on or off. |

{: .warning }
> <kbd>P</kbd>, <kbd>Left Ctrl</kbd> and <kbd>Left Alt</kbd> clash with vanilla Social Interactions, Sprint, and common third-party binds. Minecraft shows clashes in red on the controls screen; rebind whichever side you use more.

---

## 1. Find a horse worth taming

Horses spawn across far more of the world than vanilla: mountains, taigas, deserts, badlands, snowy biomes, cherry groves and more. Each biome has its own [breeds](breeds/), so where you look decides what you find. See [Spawning](spawning) for the full list.

There's more than horses out there. Seven donkey breeds replace the vanilla donkey, three wild breeds (Giganteus, Przewalski's horse and Tarpan) roam in herds and are harder to tame, and undead horses turn up in the dark. If you'd rather buy than tame, find a village with a [Wrangler](wrangler) and buy a Bill of Sale for one of the horses in the yard.

{: .tip }
> Craft an [Upgraded Saddle](equipment/upgraded-saddle) early and **hold it while looking at a horse**. A Horse Stats panel appears at the top of the screen showing gender, breed, speed and jump. Check the stock before you spend time taming.

## 2. Tame it

Tame the horse the vanilla way, mounting it until hearts appear. The moment it's tamed it becomes **owned** by you and every Better Horses system switches on for it. You'll see *"You've bonded with this horse!"*

An owned horse answers only to you. Anyone else who tries to take the reins is bucked off. They can still ride *behind* you as a second rider. To share your horses with one friend, use [`/horse trust`](commands). Servers can turn owner-only riding off; see [Configuration](configuration).

{: .note }
> In **Creative mode**, using a saddle on a horse tames it instantly. Handy when testing.

## 3. Start bonding

Bond runs from **0 to 100**. Every 20 points makes your horse 15% faster and 10% better at jumping, up to **+75%** speed and **+50%** jump at full bond, and bond 40 and 100 unlock the breed's stronger abilities. Get it off zero early: a horse at bond 0 won't answer your whistle.

| Source | Bond |
|:---|:---|
| Standing within 10 blocks of your horse | **+1 per minute** |
| Riding it | **+1 per 1,000 blocks** |
| Naming it with a Name Tag | **+10**, once per horse |
| Feeding it a Golden Apple | **+2**, once every five minutes |
| Feeding it its favourite treat | **+1**, once every five minutes |
| Brushing it with a vanilla Brush | **+1**, once every five minutes |

Big jumps, mounted kills and saving your horse from an attacker add more. Hitting your own horse costs 2. The full list is on [Ownership & bonding](ownership-and-bonding).

## 4. Give it orders

Look at your horse and press <kbd>R</kbd> to open the [command wheel](command-wheel):

- **Follow**: trails after you
- **Stay**: waits exactly where it is
- **Wander**: grazes within a 32×32 area
- **Set Home**: marks this spot as home, and switches to Stay
- **Return Home**: sends it back to that spot

Setting a home means you can whistle your horse from anywhere and send it back when you're done.

## 5. Gear it up

The [Upgraded Saddle](equipment/upgraded-saddle) is the gateway to everything else. Craft it from a vanilla saddle, five diamonds and three copper ingots, and it opens **five gear slots** on the horse screen:

| Slot | Item | Why you want it |
|:---|:---|:---|
| Chest | Chest or Ender Chest | Storage that grows with the horse's class and bond, or your shared ender inventory |
| Horseshoe | [Horseshoes](equipment/horse-hooves) | Walk on powder snow, softer falls, and they take enchantments |
| Medkit | [Horse Medkit](equipment/horse-medkit) | Heals your horse the moment it drops below half health |
| Harness | [Glidewing Harness](equipment/horse-stabilizer) or [Horse Cart](equipment/horse-cart) | Glide down long falls, or tow a cart |
| Carpet | Any vanilla carpet | Cosmetic: a per-breed blanket in that colour, drawn in place of the saddle |

The **harness slot is shared with the [Horse Cart](equipment/horse-cart)**, so a horse tows a cart or wears a harness, never both. A cart can be a buggy, a large wagon (draft horses only) or a two-horse **Stagecoach**.

Every recipe is on the [Recipes](recipes) page.

## 6. Ride better

Once you're mounted, a stack of quality-of-life changes kick in: four gaits, double-tap <kbd>W</kbd> to cruise, look around without steering, ride straight through leaves, and float across water instead of sinking. See [Riding improvements](riding).

For the full western look, Wranglers sell a cowboy hat, poncho, chaps and boots. Wear all four and any horse you ride runs 10% faster.

---

## Where to go next

- [Breeds](breeds/): a field guide to every horse, donkey, mule and undead horse
- [Genetics & breeding](genetics): how foals inherit breed, coat and stats
- [Horse carts](equipment/horse-cart): haul cargo and passengers
- [The Wrangler](wrangler) and [Bandits](bandits): who you'll meet on the road
- [Advancements](advancements): goals to chase
- [Configuration](configuration) and [Datapack tuning](datapack-tuning): changing how it all works
