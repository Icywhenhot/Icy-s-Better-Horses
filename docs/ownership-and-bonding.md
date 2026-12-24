---
title: Ownership & bonding
nav_order: 3
---

# Ownership & bonding
{: .no_toc }

Taming makes a horse yours. Bond is how it comes to trust you.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Claiming a horse

Tame a horse the vanilla way and it becomes **owned** by you the moment taming completes. There's no separate claiming step. You'll see *"You've bonded with this horse!"* (or donkey, or mule), and ownership switches on the rest of the mod for that animal.

There are three other ways to end up owning one:

- **Breeding.** A foal is claimed automatically by a parent's owner standing within 16 blocks. See [Foals](#foals).
- **Buying.** A [Wrangler](wrangler) sells a Bill of Sale for each horse in the yard. Use the bill on its horse and the horse is yours.
- **Commands.** An operator can hand a horse to a player with [`/horse set`](commands).

An owned horse stays registered to your account. It shows up on your [horse roster](managing-your-horses) whether it's next to you, waiting at home, or in another dimension.

### How many horses you can own

By default there's no limit. A server can cap it with `max_bonded_horses` in the [config](configuration#tuning). At the cap:

- Taming another horse fails. The horse throws you and you see *"You can't bond with any more horses. Disown one to make room."*
- A Bill of Sale won't work, and you keep the bill.
- Foals you breed are born untamed.
- You can't summon a fallen horse back from the roster.

Disown one from the [roster](managing-your-horses#disown) to make room.

## Owner-only riding

Only the owner can take the reins. Another player who tries to mount an owned horse as the primary rider is **bucked off immediately** and sees:

> This horse doesn't trust you enough to ride.

The same protection covers the horse's inventory and its saddle:

| Action by a non-owner | Result |
|:---|:---|
| Mount as primary rider | Bucked off |
| Open the horse's gear screen | *"This horse won't let you access its gear."* |
| Shear off the saddle | *"This horse refuses to let you remove its saddle."* |
| Ride as a **second** rider | Allowed, but only while an allowed rider is already in the saddle |

{: .note }
> Running a shared stable? Set `horse_exclusivity` to off in the config and any player can ride any owned horse. See [Configuration](configuration).

### Letting a friend ride

You don't have to choose between "nobody" and "everybody". Trust a specific player and they can ride every horse you own:

```
/horse trust Alex
```

Trust is granted per player, so it covers horses you tame later too. `/horse untrust` takes it back and bucks them off if they're riding at the time, and `/horse trusted` lists who you trust. A trusted friend is treated as you are: they can ride, open the gear screen, use the saddlebags and a cart's chest, shear the saddle and give commands. The one thing they can't do is disown the horse. See [Commands](commands#what-trust-actually-allows).

---

## The bond system

Every owned horse tracks a **bond** value from **0 to 100**. Bond is saved with the horse and survives restarts, whistling and revival (revival costs some, see [Bringing a horse back](managing-your-horses#bringing-a-horse-back)).

### Gaining bond

Most sources only count for the owner: a trusted friend riding your horse adds nothing. The name tag and the brush are the exceptions, and work whoever uses them.

| Source | Bond | Limit |
|:---|:---|:---|
| Standing near your horse | **+1** per minute | Within **10 blocks**, same dimension |
| Riding it | **+1** per 1,000 blocks | Distance counts while you're on it, in any seat. Swimming and teleports don't count. |
| Big jumps | **+1** per 10 big jumps | Up to **2** bond a day. You must be steering, charge the jump nearly full, and rise at least 2 blocks. |
| Mounted kills | **+1** per hostile mob you kill while riding it | Up to **3** a day |
| Saving it | **+2** when you kill a mob that hurt your horse in the last 5 seconds | Up to **2** a day |
| Name Tag | **+10** | Once per horse. The first time you name it counts. |
| Golden Apple | **+2** | Once every **5 minutes**. It still feeds and breeds the horse in between. |
| Favourite treat | **+1** | Once every **5 minutes**. See [Favourite treat](#favourite-treat). |
| Brush | **+1** | Right-click with a vanilla Brush, once every **5 minutes** per horse |

"A day" is one Minecraft day, and every horse keeps its own count.

Standing near the horse is the steady trickle: about **100 minutes** from 0 to 100 on its own. Riding, a name tag and the odd golden apple or brushing cut that down a lot.

Some breeds bond at a different rate. A [Morgan](breeds/morgan) bonds 1.5 times as fast from every source, and twice as fast from bond 40. The wild breeds (Giganteus, Przewalski's horse and Tarpan) bond at **half** speed.

{: .tip }
> Both passive numbers, the amount and the interval, are in the [config](configuration#tuning). Everything else in this table, from the 1,000 blocks to the daily caps, is in `bond.json` and can be changed with a [datapack](datapack-tuning).

### Losing bond

| Cause | Bond |
|:---|:---|
| Hitting your own horse while you're not riding it | **-2** per hit |
| Summoning it back after it dies | **-20** by default (`revive_bond_loss`) |
| Disowning it | Drops to **0** |

### Favourite treat

Every horse secretly loves one food. It's picked at random from wheat, sugar, apples, golden carrots and the snack list below. Feed your horse a food it likes and, if it's the favourite, it eats it, you gain bond, and the **Treat** row on the [Horse Info screen](horse-info-screen) stops showing **???**. After that you know what to carry.

Zombie horses always prefer rotten flesh.

### Snacks

Horses eat more than vanilla lets them. **Carrots, potatoes, beetroot, melon slices, sweet berries, glow berries** and **sugar cane** all heal a hurt horse, grow a foal, and make a wild horse easier to tame. On their own they don't give bond, unless one happens to be the favourite treat. The list is the `icys-better-horses:horse_snacks` item tag, so a datapack can add more.

Hold any food a horse likes within 8 blocks of it and it turns to watch you and tilts its head, begging.

### What bond gives you

Every full 20 points adds **+15%** movement speed and **+10%** jump strength, applied to the horse's base stats:

| Bond | Speed bonus | Jump bonus |
|:---:|:---:|:---:|
| 0-19 | None | None |
| 20-39 | +15% | +10% |
| 40-59 | +30% | +20% |
| 60-79 | +45% | +30% |
| 80-99 | +60% | +40% |
| 100 | **+75%** | **+50%** |

Servers can change these amounts with a [datapack](datapack-tuning#bondjson).

Because the bonus is a percentage of the horse's own stats, a fast horse gains more raw speed from bonding than a slow one. A well-bred [Thoroughbred](breeds/thoroughbred) at 100 bond is far quicker than a bonded draft horse.

### Ability tiers

Separately from the stat bonus, bond has three **ability tiers**:

| Bond | Tier | What changes |
|:---:|:---:|:---|
| 0-39 | Starting | The breed's starting abilities work |
| 40-99 | Earned trust | Stronger class and breed abilities. A loose horse will defend you. It spooks less. |
| 100 | Full bond | The breed's final abilities, and spooking at its lowest |

Each breed's page lists what unlocks at 40 and 100. Wild breeds also have a habit of bucking their rider off: now and then below bond 40, rarely from 40, and never at 100.

{: .tip }
> Hitting 100 bond earns the **Ride or Die** advancement. See [Advancements](advancements).

### The stat ceilings

The [Horse Info screen](horse-info-screen) draws each stat as a bar that fills toward the best any horse in the mod can reach:

| Stat | Full bar |
|:---|:---|
| Speed | 29.75 blocks/second |
| Jump | 16.45 blocks |
| Health | 60 HP |

No single horse hits all three. The speed bar belongs to a fully bonded skeleton horse, the jump bar to a fully bonded Race horse or mule, and the health bar to a Giganteus. A datapack that changes the stat ranges moves the ceilings with it.

---

## Foals

When two horses breed, the foal is claimed by the first parent's owner who is standing within **16 blocks** of it and has room under the [ownership limit](#how-many-horses-you-can-own). Nobody close enough means an untamed foal.

A claimed foal starts with the **average of both parents' bond**, rounded down and capped at **50**. Parents at 100 and 40 give a foal at 50.

### Gelding

With `gelding` on in the config, the owner can neuter an adult horse: **sneak and use Shears on it twice** within 3 seconds. The first use asks you to confirm. Afterwards a stallion shows as a **Gelding** and a mare as a **Spayed Mare**, and it can never breed again. It can't be undone.

It doesn't touch bond or stats. It's for selling or giving away a horse without handing over the bloodline. Mules and undead horses can't be gelded, and neither can foals. See [Genetics & breeding](genetics).

---

## When your horse dies

If you're online, you get the horse's death message in chat, the same line vanilla prints for a player, such as *"Comet was slain by Zombie"*. It needs the `showDeathMessages` game rule on, and the server can turn it off with `horse_death_message` in the [config](configuration).

The horse isn't gone. It stays on your roster as **Fallen** and can be [summoned back](managing-your-horses#bringing-a-horse-back).

---

## Whistling for your horse

Press <kbd>P</kbd> (the Horse Whistle key) on foot and one horse responds: your **active** horse if you've picked one, otherwise the horse you rode last, otherwise your nearest. Full details are on [Managing your horses](managing-your-horses#the-whistle).

{: .warning }
> **A horse at bond 0 will not answer.** A horse you tamed a minute ago ignores you and tells you why:
>
> > Build some bond with this horse before it will answer your whistle.
>
> One point of bond is enough. Stand near it for a minute or hand it a name tag.

---

## Related pages

- [Commands](commands): trusting other players with your horses
- [Command wheel](command-wheel): follow, stay, wander and home commands
- [Managing your horses](managing-your-horses): the roster and the whistle
- [Horse Info screen](horse-info-screen): reading a horse's stats and treat
- [Genetics & breeding](genetics): passing traits to foals
- [Datapack tuning](datapack-tuning): changing the bond numbers
