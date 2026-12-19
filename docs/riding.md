---
title: Riding improvements
nav_order: 8
---

# Riding improvements
{: .no_toc }

The pile of small fixes that make a horse feel like transport instead of a chore.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Gaits

Press **gear up** (default <kbd>V</kbd>) while riding to shift up through four gaits, and **gear down** (default <kbd>Z</kbd>) to shift back toward a halt. The gait you land on prints over your hotbar. Footfall pattern, stride length and the way the body rocks all change with the gear, so you can see which one you're in without reading it.

| Gear | Gait | Pace | Footfall |
|:---|:---|:---|:---|
| 1 | Walk | ~1.9 blk/s | Four beats, lateral |
| 2 | Trot | ~4.4 blk/s | Two beats, diagonal pairs |
| 3 | Canter | ~6.8 blk/s | Three beats, with a leading foreleg |
| 4 | Gallop | Full speed | Four beats, with a moment of suspension |

Gear up stops at **Gallop** and gear down stops at a **halt**; neither wraps around. Once a gait is set the horse holds it on its own, so you only steer.

{: .note }
> Gears 1 to 3 are **fixed paces**, not a percentage of the horse. A plodding Shire and a bonded Thoroughbred both trot at the same speed, which is the point: it's a cruise control for riding in company or down a narrow path. Only **Gallop** hands the horse its full stat, so a fast horse is only fast in top gear. If the horse's own top speed is below the gear's pace, the gear can't push it past what it has.

Holding <kbd>W</kbd> or <kbd>S</kbd> hands speed control back to you and the horse animates to whatever pace you actually ride at. Let go and the selected gait takes over again. Double-tapping <kbd>W</kbd> for [auto-ride](#auto-ride) clears the gait outright, and so does getting off the horse or onto another one.

{: .note }
> The [Icelandic](breeds/icelandic) has no trot. Gear 2 gives you its **tölt** instead: a four-beat lateral gait that stays smooth in the saddle at a speed where other breeds are bouncing you around. Gears 3 and 4 canter and gallop as normal.

## Auto-ride

**Double-tap <kbd>W</kbd>** while riding to switch on auto-ride. The horse keeps moving forward on its own and you only steer with the mouse. Useful for long overland trips where you'd otherwise be holding <kbd>W</kbd> for ten minutes.

Tap any movement key again to take back full manual control.

## Free look

Mounting no longer snaps your camera to the horse's facing. Instead, **the horse turns to match you**.

While standing still you get up to **90 degrees** of free look before the horse starts to follow your gaze, so you can scan the horizon, check behind you, or line up a shot without dismounting. The moment you press a movement key the horse takes your facing again.

For the other 270 degrees, **hold the Free Look key** (default <kbd>Left Ctrl</kbd>). While it's held the horse ignores your camera completely and keeps its own heading, so you can look straight behind you at a gallop. Let go and it lines back up.

## Rearing

Press the **Rear key** (default <kbd>H</kbd>) to make a horse rear up: the one you're riding, or the one you're looking at within 12 blocks. It has to be a horse you may handle, yours or one whose owner trusts you, and it ignores you while somebody else holds the reins. It needs to be on the ground, and a war horse with its class perk intact refuses to rear when hurt.

It's cosmetic, and it's the vanilla rear animation the mod otherwise suppresses so that jumping looks like jumping. The horse neighs as it goes up; `rear_neigh` in the [config](configuration) keeps it quiet. A bond-100 [Friesian](breeds/friesian) turns the rear into **Dressage**, throwing back every hostile in front of it.

## Jumping

Hold jump to charge as in vanilla. Instead of vanilla's rear-up, the horse plays a proper jump: it gathers, takes off, tucks its legs over the obstacle and lands. Big drops get a landing of their own. How high a horse can jump is the **Jump** figure on the [Horse Info screen](horse-info-screen), and bond raises it.

Nearly full-charge jumps that clear 2 blocks or more also build [bond](ownership-and-bonding#gaining-bond).

## Getting off

You dismount on the side you're looking toward, instead of wherever the game finds room first. Look at the bank before stepping off a horse in a river.

Your own horse then starts to [wander](command-wheel#wander) around where you left it. A server can make it follow you or stay put instead with `dismount_command` in the [config](configuration#tuning).

## The inventory switcher

Opening your inventory on horseback shows the horse's screen, as in vanilla. A small icon just left of the window jumps between the two without dismounting:

- On the **horse** screen it shows a horse. Click it, or press <kbd>Ctrl</kbd> + your inventory key, to open your **own** inventory, with your armour, offhand and crafting grid.
- On **your** inventory it shows your face. Click it, or press the same keys, to go back to the horse.

With a [cart](equipment/horse-cart) hitched, a second icon under the first opens the cart's screen.

## The HUD while riding

Your **hunger bar stays visible** in the saddle, with the horse's hearts stacked above it, and the **XP bar** shows unless you're holding jump or winding up a charge. The [charge meter](combat#the-charge-meter) and the [Glidewing Harness](equipment/horse-stabilizer) fuel gauge sit beside the hotbar; both can be moved in the [HUD config](configuration#hud-and-screens).

When one of the horse's breed abilities kicks in, a small banner on the right of the screen names it and shows whether it's ready or recovering. `ability_banners` in the HUD config hides them.

## The horse gets out of your way

Two changes keep the horse from blocking your view:

- **Look down** and the horse fades to nearly invisible, so it doesn't cover the block you're mining or placing.
- **While ridden**, the horse's head drops forward and out of your sightline.

## Step height and mining

- Horses step up **1.125 blocks**, so they walk straight up a full block without jumping. Ponies and donkeys step up **2 blocks**. While someone is riding, every horse gets another **0.1** on top.
- Mounted block-breaking is **75%** of your on-foot speed, instead of vanilla's 20%.

---

## Terrain handling

### Water

Horses **float instead of sinking**: in water deeper than a block they rise to the surface, and they climb out at the bank instead of getting stuck. A ridden horse swims about an eighth faster than in vanilla, up to 6 blocks a second, so rivers and lakes stop being walls.

Skeleton horses and drowned horses are different: they sink and walk along the bottom. See their pages under [Breeds](breeds/).

### Leaves

Leaf blocks **lose collision while you're riding**. No more grinding to a halt in a forest canopy or taking the long way around a jungle. You ride straight through. `leaf_passthrough` in the [config](configuration) puts the collision back.

### Powder snow

Fit [Horseshoes](equipment/horse-hooves) and your horse walks on powder snow instead of falling through it. Hooves also soften fall damage, and they accept the **Frost Walker** enchantment for freezing a path across open water.

---

## Two riders

Two players can share one horse. The **first rider keeps the reins** and does the steering; the second gets a back seat along for the trip.

Combined with [owner-only riding](ownership-and-bonding#owner-only-riding), this means a friend can ride with you but can never take your horse out from under you. Servers can disable multi-riding entirely. See [Configuration](configuration).

{: .note }
> Want to carry more passengers? A [Horse Cart](equipment/horse-cart) has a two-seat driver's bench plus seats in the back. The large wagon and the Stagecoach carry more.

---

## Creative mode

Using a saddle, vanilla or [upgraded](equipment/upgraded-saddle), on a horse in Creative mode **tames it instantly**, no hearts required. Meant for testing builds and stables without grinding through taming.

---

## Quick reference

| Improvement | Detail |
|:---|:---|
| Gaits | <kbd>V</kbd> shifts up to walk, trot, canter, gallop; <kbd>Z</kbd> shifts down to a halt |
| Auto-ride | Double-tap <kbd>W</kbd>; any movement key cancels |
| Free look | Up to 90° while stationary; hold <kbd>Left Ctrl</kbd> for full |
| Rear | <kbd>H</kbd> on the horse you ride or look at |
| Jump | A real takeoff and landing instead of the vanilla rear |
| Dismount | On the side you're looking toward; the horse wanders there by default |
| Inventory switcher | <kbd>Ctrl</kbd> + inventory key swaps the horse screen for your own |
| HUD | Hunger and XP bars stay visible in the saddle |
| Camera | Horse fades when you look down; head drops while ridden |
| Step height | 1.125 blocks (2 for ponies and donkeys), +0.1 while ridden |
| Mounted mining | 75% of on-foot speed |
| Water | Floats, and swims faster than vanilla (skeleton and drowned horses sink) |
| Leaves | No collision while riding |
| Powder snow | Walkable with [Horseshoes](equipment/horse-hooves) |
| Passengers | 2 per horse, owner drives |
| Creative taming | Instant with any saddle |

---

## Related pages

- [Horse carts](equipment/horse-cart): buggy, wagon and Stagecoach
- [Horseshoes](equipment/horse-hooves): snow walking and Frost Walker
- [Glidewing Harness](equipment/horse-stabilizer): surviving the drop off a cliff
- [Configuration](configuration): turning multi-riding off
