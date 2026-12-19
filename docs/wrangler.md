---
title: The Wrangler
nav_order: 8.7
---

# The Wrangler
{: .no_toc }

A villager who keeps a pen of horses, donkeys and mules and sells them. He also sells tack and a cowboy outfit, takes his stock out for rides, and rides out against raiders.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Finding one

The Wrangler is a villager profession. His job site block is the **Saddle Rack**.

Villages can generate a **Wrangler House** in plains, desert, savanna, taiga and snowy villages. Each comes with a Saddle Rack, a villager to take the job, a chest, and a pen with two or three animals already in it. Houses only appear in newly generated villages, so explore new ground if you added the mod to an existing world.

You can also hire one yourself: place a Saddle Rack in a village and an unemployed villager will take the job, the same way they claim any workstation.

### The Saddle Rack

Crafted from 1 leather, 3 planks and 2 sticks:

```
 L
PPP
SS
```

It stands on the ground or hangs on a wall. Use a plain Saddle or an Upgraded Saddle on it to hang the saddle up, and use it with an empty hand to take it back. Breaking the rack drops the saddle too. Renamed or enchanted saddles won't hang.

---

## His stock

Each Wrangler keeps up to **6** pens. Every animal in a pen is for sale, and each one gets its own **Bill of Sale** in his trades.

The mix is roughly half horses, a quarter donkeys and a quarter mules. Horses and donkeys are breeds that live in the village's biome; mules come in all three sizes.

### Quality

A Wrangler doesn't sell scrubs. Each animal's speed, jump and health are rolled in the top part of its breed's range, and the better the Wrangler, the higher that floor sits:

| Wrangler level | Every stat is at least |
|:---|:---:|
| Novice | 60% of the way up its breed's range |
| Apprentice | 67.5% |
| Journeyman | 75% |
| Expert | 82.5% |
| Master | 90% |

When he levels up, animals already in his pens are raised to the new floor, and their bills are reissued with the new price.

### Restocking

When a Wrangler has fewer animals for sale than he has pens (and never fewer than 2), he gets a new one every **2** in-game days. First he looks for a wild horse within 24 blocks: untamed, unnamed and without a saddle. If he finds one he walks over, rides it back and pens it. If there isn't one, a new animal turns up in an empty pen.

A captured horse is re-rolled to his quality when it goes in the pen.

{: .warning }
> That includes a wild horse you're halfway through taming, if you leave it standing near a Wrangler's yard. Name it or saddle it and he'll leave it alone.

---

## Buying an animal

1. Trade with the Wrangler. Each Bill of Sale shows the animal's type, speed, jump and health on its tooltip.
2. Take the bill to that animal and use it on it.
3. The animal is tamed to you on the spot and the bill is used up.

Bills cost between **40** and **64** emeralds. The price depends on how good the animal's stats are for its breed: one that only just clears the novice floor costs 40, a perfect one costs 64. Like any villager trade, the price shifts with your reputation.

Each bill can only be bought once and never restocks. Once you've bought it the animal is reserved for whoever holds the bill: the Wrangler stops riding it and it no longer shows in his trades. Using a bill on the wrong animal tells you so and does nothing.

### What you can't do to stock

Until someone uses its bill, an animal in a Wrangler's pen belongs to him:

- You can't ride it, feed it, saddle it or tame it. Trying just tells you it belongs to the Wrangler.
- You can't put it on a lead.
- It can't climb out of a fence. Its step height is cut to 1 block while it's penned.

Hurting his stock annoys him: he likes you less, the same as hitting a villager, and his prices go up for you. Killing one annoys him a lot more.

### If he dies or quits

If the Wrangler dies, is turned into a zombie villager, despawns, loses his profession, or his Saddle Rack is broken, every animal he hadn't sold goes back to being an ordinary wild animal. They keep their stats.

Animals someone already bought a bill for stay reserved for that bill, and the bill still works.

---

## Rides

In daylight, a Wrangler with stock takes one of his animals out for a ride every 5 to 12 minutes. He walks up, whistles it over, mounts, and rides a loop of 4 to 7 points between 12 and 32 blocks from its pen, mixing walk, trot and at least one gallop. Then he brings it back, gets off, and leads it into its pen.

He won't go while he's sleeping or trading.

---

## Fighting raiders

When a raider comes within **22 blocks**, whether it's part of a raid, a pillager patrol, a [bandit](bandits) or a witch, the Wrangler takes a crossbow and fights. He jumps on the nearest of his horses, rides circles around the raider shooting, and every few seconds charges it with a [horse charge](combat#knocking-riders-off), which can knock a mounted bandit out of its saddle.

If he has no horse he can use, he shoots from the ground. Once nothing hostile has been in range for a few seconds he rides home, puts the horse back and puts the crossbow away. He doesn't drop it if he dies.

---

## Trades

Each level unlocks two trades, picked at random from these:

| Level | Trades |
|:---|:---|
| Novice | 20 wheat for 1 emerald, 22 carrots for 1 emerald, 3 emeralds for a lead |
| Apprentice | 1 emerald for 2 hay bales, 5 emeralds for horseshoes, 6 emeralds for a saddle, 6 leather for 1 emerald |
| Journeyman | 4 emeralds for leather horse armour, 8 emeralds for a horse medkit |
| Expert | 3 emeralds for 3 golden carrots, 10 emeralds for iron horse armour, 16 emeralds for an upgraded saddle |
| Master | 18 emeralds for a canister, 14 emeralds for golden horse armour, 28 emeralds for a Glidewing Harness |

On top of those, every Bill of Sale for his current stock, and the outfit below.

### The outfit

| Level | Item | Price |
|:---|:---|:---:|
| Apprentice | Cowboy Boots | 6 emeralds |
| Journeyman | Chaps | 9 emeralds |
| Journeyman | Cowboy Hat, or a Sombrero in savanna villages | 12 emeralds |
| Expert | Poncho, in the village's colour | 12 emeralds |

Each outfit trade can be used 3 times before he restocks. Ponchos come brown from desert villages, yellow from savanna, light blue from taiga, white from snowy villages, green from jungle, purple from swamp, and red from plains.

Wear the hat (or sombrero), poncho, chaps and boots together and any horse you ride runs **10%** faster. The pieces give no armour. Everything except the sombrero can be re-dyed by crafting it with a dye. [Bandits](bandits#loot) sometimes drop a hat.

---

## Tuning and turning it off

Every number on this page lives in `better_horses/ability/wrangler.json`. See [Datapack tuning](datapack-tuning#wrangler) for the full list.

- `{"house_weight": 0}` stops Wrangler Houses generating. Villages you already have keep theirs.
- `{"daily_rides": 0}` keeps Wranglers home.
- `{"fights_raiders": 0}` stops them fighting raiders.

[Turning things off](datapack-tuning#turning-things-off) has the datapack for all three.

---

## Related pages

- [Bandits](bandits): who he's fighting
- [Commands](commands#setting-up-a-wrangler-yard): `/horse wrangler`
- [Datapack tuning](datapack-tuning#wrangler): every Wrangler number
- [Genetics & breeding](genetics): what to do with a horse once you've bought it
