---
title: Combat
nav_order: 8.5
---

# Combat
{: .no_toc }

A horse at a gallop is a weapon. It also kicks, defends you, knocks riders out of the saddle, and panics when things go badly.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Running them down

A horse at a full **gallop** in a straight line hits whatever you steer it into, with no swing of your own.

The charge needs about **a second** of straight movement to arm and keeps building for **three**. Turning sharply or stopping resets the wind-up; slower straight movement and jumps keep it building. It only fires on the ground, with a rider aboard, and at a true gallop: free riding, or the **Gallop** [gait](riding#gaits).

### The charge meter

A meter sits beside your hotbar while you gallop and fills as the charge winds up. A full meter means the next thing you touch gets all of it. After a hit it refills over about **five seconds**, and the horse slows for a moment after the impact.

A bond-100 [Percheron](breeds/percheron) skips that wait whenever its charge kills, so it can run straight through a group.

The **Toggle Horse Charge** key (default <kbd>B</kbd>) turns your own charge off and on. On a server it only changes it for you. The meter's position is set in the [HUD config](configuration#hud-and-screens).

### How hard it lands

The base hit is **7** damage, scaled by the horse's [class](breeds/index):

| Class | Charge and kick | Knockback |
|:---|:---:|:---:|
| War | 1.5x | 1.2x |
| Wild | 1.5x, 1.65x at bond 40, 1.8x at bond 100 | 1.2x |
| Donkey | 1.5x | 1.0x |
| Zombie | 1.5x | 1.0x |
| Draft | 1.25x | 2.0x |
| Mule | 1.25x | 1.0x |
| Western | 1.0x | 1.0x |
| Pony | 0.75x | 0.8x |
| Skeleton | 0.75x | 1.0x |
| Race | 0.6x | 0.8x |

- **Horse armour** adds a quarter of its armour points on top, up to **3** damage. A [Clydesdale](breeds/clydesdale) wears it better and gets up to **5**.
- Speed and wind-up scale the whole hit. A charge that has only just armed, at the slowest gallop, lands at about 0.6 times the number above. A long straight run at full speed lands at 1.75 times.
- Nothing lands harder than **30**.

These multipliers come from the class files, so a server can change them with a [datapack](datapack-tuning#class-files).

### What it will not hit

- You, and anyone riding with you
- Players you [trust](commands#trusting-a-player)
- Other horses you own
- Anything on your team, or allied to the horse
- Targets in front of the horse only: something beside or behind it is left alone

Players also follow the server's own PvP rules. With `pvp=false` in `server.properties`, or friendly fire off between team mates, a horse can't hurt them either.

With `horse_pvp` off in the [config](configuration#combat-toggles), a charge or kick can't hurt **any** player, or any animal a player owns. Horses still run down mobs exactly as before.

---

## Knocking riders off

Charge into a mob that is riding something, or into a mount that is carrying someone, and there's a **50%** chance the rider comes off. Each rider is only rolled once per charge.

This is how you deal with mounted [bandits](bandits): put one on the ground and it has to walk back to its horse before it can ride again. It works both ways, so a bandit's charge can put you on the ground too.

Every charge in the mod uses the same roll: yours, a horse [defending you](#coming-to-your-aid), a bandit's, and a [Wrangler's](wrangler#fighting-raiders). Servers can change the chance with `dismount_chance` in [`horse_charge.json`](datapack-tuning#ability-files).

---

## Enchanted horseshoes

Three enchantments on [horseshoes](equipment/horse-hooves) are about fighting. They need the `hooves` option on.

| Enchantment | Max | What it does |
|:---|:---:|:---|
| **Fire Aspect** | II | Every charge and kick sets the target on fire for 4 seconds per level. Flames trail from the hooves while the charge meter is up |
| **Knockback** | II | Charges and kicks throw targets further. At level II they also go up into the air |
| **Momentum** | II | The mod's own enchantment. The charge winds up faster: full power after about 2.4 seconds at level I and 2 seconds at level II, instead of 3 |

Fire Aspect and Knockback also work on the hits a loose horse lands while [defending you](#coming-to-your-aid).

---

## Kicks

Come at a horse from behind and it kicks, with the same class multiplier as the charge. Owned or wild, saddled or loose, they all do it. The attacker has to be close, within about a block and a half of its hindquarters. Explosions never trigger a kick.

Its owner, anyone the owner trusts, and whoever is in the saddle never get kicked. After a kick, a horse that isn't already defending someone bolts for about three seconds.

---

## Coming to your aid

When something hurts you, every horse you own within **16 blocks** knows about it.

A loose horse at **bond 40** or better goes for your attacker. It opens with a charge (the same 50% chance to unseat a mounted attacker), then keeps kicking until the fight is over. It breaks off if it drops below about a third of its health, or if the fight drags more than **32 blocks** from where it started. Below bond 40 a loose horse won't fight for you.

A horse told to **Stay** stays, the same way a sitting dog stays sat.

### Calling them off

Your **Horse Whistle** key (default <kbd>P</kbd>) breaks off every horse you own that is fighting or already bolting. They don't trot back to you: calling them off sends them running for about **three seconds**, which is the point, since it pulls a horse out from under something far too big for it. Whistle again once they've put some ground between themselves and the fight.

---

## Spooked

The horse under you reacts the other way: when you get hit, it may panic and throw you off.

| Bond | Spook chance |
|:---|:---:|
| 0 to 39 | 10% |
| 40 to 99 | 7% |
| 100 | 5% |

[Draft](breeds/index) horses spook half as often and the three wild breeds twice as often. War horses, donkeys and undead horses never do. Mules spook like any other horse. A horse won't dump you in midair or after a long drop.

### Storms and blasts

Lightning or a creeper going off within **16 blocks** scares a horse ten times as much as a hit. A green horse always bolts, throwing you if you're riding it. Bond **40** cuts that to **70%**, bond **100** to **50%**.

Draft horses bolt half as often, war horses and donkeys never, and a loose horse you've told to **Stay** holds its ground. This happens even with `horse_spook` or `horse_combat` turned off.

### Hazards

A loose horse that gets hurt by cactus, a berry bush, fire, a campfire, lava, magma, powder snow or a dripstone spike bolts away from it, instead of standing there taking damage like a vanilla horse can. This one follows `horse_spook`.

---

## Looting from the saddle

Anything you kill while riding an [American Paint](breeds/american-paint) drops as if your weapon had **Looting I**, **II** at bond 40 and **III** at bond 100. It doesn't stack with a Looting weapon, you get whichever is higher. Turn it off with `paint_looting` in the [ability toggles](configuration#ability-toggles).

---

## When a horse dies

If an owned horse dies, its owner gets the death message in chat, the same line you'd see for a player ("was slain by Zombie" and so on), as long as they're online. It follows the `showDeathMessages` game rule, and servers can switch it off with `horse_death_message`.

Mobs and players killed by a horse get their own death messages too: "was trampled by" for a charge and "was kicked to death by" for a kick.

---

## Turning it off

`horse_combat` in the [config](configuration#combat-toggles) turns all of this off at once, except storms and blasts. Each part has its own switch too: `horse_charge`, `horse_kick`, `horse_defend`, `horse_spook` and `horse_pvp`.

---

## Related pages

- [Breeds](breeds/): class multipliers and the abilities that change a fight
- [Bandits](bandits): mounted raiders that charge back
- [Configuration](configuration#combat-toggles): the combat switches
- [Datapack tuning](datapack-tuning): class damage, spook chances and the unseat chance
- [Riding improvements](riding#gaits): getting into a gallop
