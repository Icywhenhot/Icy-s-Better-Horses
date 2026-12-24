---
title: Genetics & breeding
nav_order: 11
---

# Genetics & breeding
{: .no_toc }

How foals inherit gender, breed, coat, and stats, how to breed toward a better horse, where mules come from, and how to stop a horse breeding at all.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## The four traits

Beyond [bond](ownership-and-bonding), every horse carries four pieces of identity:

| Trait | What it is |
|:---|:---|
| **Gender** | Male or female. Donkeys, mules and undead horses have one too. |
| **Breed** | One of the [eighteen horse breeds](breeds/), seven [donkey breeds](breeds/donkeys), a [mule](breeds/mules), or one of the [undead horses](breeds/undead). |
| **Mixed-breed** | A **(mix)** tag on foals whose parents were two different breeds. |
| **Coat** | One of its breed's own coat textures. |

All four are visible on the [Horse Info screen](horse-info-screen). Gender and breed also show in the quick overlay when you hold an [Upgraded Saddle](equipment/upgraded-saddle) and look at a horse.

{: .note }
> **Adding the mod to an existing world.** Nothing is deleted and no horse is lost, but every horse **does** change appearance once. The mod reads the vanilla coat it is already wearing, infers the closest matching breed from it, and then gives it one of that breed's own coats. Coats with no clean match are filed as [Mustang](breeds/mustang). Ownership, name, bond, gear, and inventory all carry over; only the look changes.

---

## Breeding rules

### Who can breed

- Tamed adults only, as in vanilla.
- **Mules and undead horses never breed.**
- A **gelded** horse never breeds. See [Gelding](#gelding).
- An undead horse can't be bred with anything, so a living horse paired with one gives nothing.

### Gender gate

Two horses of the **same gender won't breed**. Both go into love mode as normal, hearts and all, then pair off with nothing. When they give up you'll see:

> These horses are the same gender and can't breed.

{: .warning }
> **Both foods are still eaten.** Love mode is set the moment you feed, before the mod checks gender, so the hearts are not a promise. Check genders on the [info screen](horse-info-screen) *before* spending golden apples.

The gate only exists while `gender_breeding` is on. Set it to `no` in the [config](configuration) and any two horses pair up, vanilla style.

### Breeding foods

A tamed adult horse goes into love mode on a **golden carrot**, **golden apple** or **enchanted golden apple**. A server can change that list with `breeding_foods` in the [config](configuration#breeding-foods), for example to let plain apples breed horses. Foods taken off the list still heal and tame; they just won't start breeding.

A horse that bred recently is on cooldown and won't take a breeding food until it's ready again.

### What the foal inherits

| Trait | How it's decided |
|:---|:---|
| **Gender** | A coin flip, 50/50 male or female |
| **Breed** | Same breed: that breed. Different breeds: one parent's breed at random, 50/50, with a **(mix)** tag. Horse and donkey: a [mule](#mules) |
| **Coat** | See [the coat coin flip](#the-coat-coin-flip) |
| **Health, speed, jump** | The better parent's value plus a random roll, then held inside the foal's breed range. See [Breeding for better stats](#breeding-for-better-stats) |
| **Owner and bond** | If either parent's owner is online and within 16 blocks, the foal is born tame to them, with bond equal to the parents' average, up to 50 |

The foal's owner is the first parent's owner who qualifies. If that player is already at the server's [bonded horse limit](configuration), the foal is born untamed instead.

### Matching vs. mixed pairs

Breed two horses of the **same breed** and the foal inherits that breed cleanly. Two [Quarter Horses](breeds/quarter) always give a Quarter Horse.

Breed **different breeds** and the foal takes one parent's breed at random and gets a **(mix)** tag. That works across classes too: a Thoroughbred and a Shire give either a Thoroughbred (mix) or a Shire (mix). Two different [donkey breeds](breeds/donkeys) work the same way. Wild horses breed with ordinary horses like any other breed.

### The coat coin flip

**Same-breed pairs:** half the time the foal wears one of its parents' coats. The other half it comes out in a coat **neither parent wears**, drawn from the rest of its breed's coats. So a matched pair is not a guarantee: two black Shires will often throw a foal that is bay, roan, or something else entirely.

**Mixed pairs:** the foal takes the breed of one parent. Half the time it also wears that parent's coat; the other half it gets a different coat from that breed.

{: .note }
> If the parents already wear every coat the breed has, the foal takes one of theirs.

Breeding toward a specific coat therefore takes patience. Keep the foals wearing the coat you want and breed those together, and the half that inherits will hold the line while the other half keeps wandering.

[Named coats](named-coats) aren't inherited. They come from the name tag, not the parents.

{: .tip }
> Producing a mixed-breed foal earns **Best of Both Worlds**. Any successful breeding earns **Foal Play**. See [Advancements](advancements).

---

## Breeding for better stats

Stat inheritance is the part worth planning around:

```
foal stat = the better parent's stat + a roll from -0.5 to +1.0, held inside the breed's range
```

Each of health, speed and jump is worked out separately. For health the roll is in hit points, and for speed it is in blocks per second, the units the [info screen](horse-info-screen) shows. For jump the roll is applied to jump strength rather than height, so in blocks it is a little bigger than it looks: at worst about half a block to most of a block lower than the better parent, at best about 1.5 to 2 blocks higher, more on horses that already jump high.

Three consequences:

1. **The weaker parent doesn't drag the foal down.** Only the better of the two counts for each stat, so a mare with great speed and a stallion with great health can give a foal that's good at both.
2. **Most foals beat both parents.** Two thirds of the roll is above zero, so a line climbs a little every generation.
3. **The breed sets the ceiling and the floor.** A [Race](breeds/#what-each-class-is-worth) horse cannot be bred past Race top speed, and a [Draft](breeds/#what-each-class-is-worth) horse cannot be bred below Draft health. A mixed foal uses the range of whichever breed it landed on.

{: .note }
> Stats bred this way are **base** stats. Bond adds its bonus on top, so a foal's numbers on the info screen climb again as you bond it.

Servers can change all of this in a datapack: `data/icys-better-horses/better_horses/breeding.json` sets whether the foal starts from the best parent, the worst, the average or a random one (`"inherit"`), and the roll range for each stat (`speed_variance`, `jump_variance`, `health_variance`). The defaults are `best` and `[-0.5, 1]`.

### A practical breeding loop

1. Scan wild herds holding an [Upgraded Saddle](equipment/upgraded-saddle) and tame the best speed and jump stock you find.
2. Check genders on the [info screen](horse-info-screen). You need one of each.
3. Breed them with a breeding food. Keep the best foal and retire the weaker parent.
4. Repeat. Each generation nudges the line upward until it presses against the breed's ceiling.
5. Then [bond](ownership-and-bonding) the best result to 100 for a further **+75%** speed and **+50%** jump on top.

{: .note }
> Bonding and breeding stack. Breeding raises the base stat; bonding multiplies it. A maxed Race line at full bond is where **Built Different** becomes reachable.

---

## Mules

A horse and a [donkey](breeds/donkeys) give a **mule**. The full rules are on the [Mules](breeds/mules) page; the short version:

- **Size** is the average of the parents' body sizes (small, medium or large). If it falls between two sizes, a coin flip picks one.
- **Stats** are inherited like any foal, then held inside the mule range.
- **Coat** is one of the twelve mule coats at random.
- **Abilities**: for each bond tier (0, 40, 100) a coin flip decides whether the mule takes that tier's abilities from the horse parent or the donkey parent.
- A mule fathered by a [Mammoth or Pêga](breeds/donkeys#mammoth-donkey) jack gets extra speed, health and jump.
- Mules can't breed.

---

## Gelding

If you want to sell or give away a horse without handing over its bloodline, you can neuter it.

1. Hold **shears**.
2. **Sneak and use** them on a horse you own. A message asks you to confirm.
3. Do it again within **3 seconds**.

The horse is now a **Gelding** (male) or **Spayed Mare** (female), shown that way on the info screen, and it can never breed again. Any love mode it had is cancelled. It costs one point of shear durability and **can't be undone**.

It only works on a tamed **adult** that you own. Foals, mules and undead horses can't be gelded, and neither can someone else's horse. Gelding is on by default; servers can turn it off with `gelding` in the [config](configuration).

---

## Related pages

- [Breeds](breeds/): all the breeds, their coats and biome ranges
- [Mules](breeds/mules): mule sizes and the ability coin flip
- [Ownership & bonding](ownership-and-bonding): the multiplier on top of good stats
- [Horse Info screen](horse-info-screen): checking gender and stats before you breed
- [Advancements](advancements): the breeding goals
