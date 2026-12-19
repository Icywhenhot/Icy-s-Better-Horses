---
title: Datapack tuning
nav_order: 15.5
---

# Datapack tuning
{: .no_toc }

The numbers behind classes, bonding, breeding, every ability, bandits and the Wrangler are plain JSON files. A datapack can change any of them, and `/reload` applies the change without a restart.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## How it works

The mod ships its tuning as data files:

```
data/icys-better-horses/better_horses/bond.json
data/icys-better-horses/better_horses/breeding.json
data/icys-better-horses/better_horses/class/<class>.json
data/icys-better-horses/better_horses/ability/<name>.json
```

To change something, put a file with the same path in a datapack. **Only write the keys you want to change.** Every key you leave out keeps the mod's default, so a file that only says `{"patrol_chance": 0.2}` changes that one number and nothing else.

- `/reload` re-reads every tuning file and applies it straight away, to horses that already exist as well as new ones. The one exception is `house_weight`, see [below](#turning-things-off).
- On a server the loaded values are sent to every player when they join and after each `/reload`, so players don't need the datapack themselves.
- Mistakes don't break anything. A key that doesn't exist, a value of the wrong type or a number outside the allowed range is reported in the server log as a `[tuning]` warning, and the mod uses the default (or the nearest allowed value) instead. The log also says how many files were loaded and how many warnings there were.
- Changing a stat range doesn't re-roll horses that already exist. It changes what new horses roll and what [`/horse set`](commands#stats-stay-inside-the-breeds-range) clamps to.

{: .note }
> Use the `icys-better-horses` namespace, exactly as in the paths above. Class and ability files are picked by file name, so another namespace also works, but only one file per name is ever read: if two packs ship `ability/bandits.json` in different namespaces, the one whose namespace sorts last alphabetically wins and the other is ignored completely. `bond.json` and `breeding.json` are only read from `icys-better-horses`.

### Numbers by bond tier

Many values can change with bond. Those accept either one number, used at every bond level, or a list of up to three:

```json
{ "speed_bonus": [0.35, 0.5, 0.5] }
```

The three values are for bond tier 1, 2 and 3, which by default means bond 0 to 39, 40 to 99, and 100. A shorter list repeats its last value. `bond.json` moves the tier lines.

Durations are in **ticks**: 20 ticks is one second, 24000 is one Minecraft day. Chances are 0 to 1, so `0.25` is 25%.

---

## Turning things off

Bandits and the Wrangler have no config switch. They're turned off with a datapack. This one does all of it:

```
my_tweaks/
  pack.mcmeta
  data/icys-better-horses/better_horses/ability/bandits.json
  data/icys-better-horses/better_horses/ability/wrangler.json
```

`bandits.json`:

```json
{
  "patrol_chance": 0,
  "raid_bandits_per_wave": 0
}
```

`wrangler.json`:

```json
{
  "house_weight": 0,
  "daily_rides": 0,
  "fights_raiders": 0
}
```

Use a normal `pack.mcmeta` for your Minecraft version, drop the folder into the world's `datapacks` folder, and keep only the lines you want.

| Key | File | What `0` does |
|:---|:---|:---|
| `patrol_chance` | `bandits.json` | No more bandit patrols. Pillager patrols spawn as they would without the mod |
| `raid_bandits_per_wave` | `bandits.json` | No bandits join raids |
| `house_weight` | `wrangler.json` | No more Wrangler Houses in villages |
| `daily_rides` | `wrangler.json` | Wranglers stop taking their stock out for rides. They still ride out to catch wild horses for their pens, and to fight raiders unless that's off too |
| `fights_raiders` | `wrangler.json` | Wranglers ignore raiders |

{: .warning }
> `house_weight` is read once, when the world loads, because that's when village pieces are put together. After changing it, quit to the title screen and reopen the world, or restart the server. `/reload` isn't enough. Villages that already generated keep their Wrangler Houses either way, and you can still hire a Wrangler with a Saddle Rack.

Existing bandits and Wranglers aren't removed. Bandits already in the world stay until they're killed or despawn.

---

## bond.json

How bond works. Bond is gained passively too, which is set in the [config](configuration#tuning), not here.

| Key | Default | What it does |
|:---|:---:|:---|
| `max_bond` | `100` | Highest bond a horse can reach, 1 to 10000 |
| `tier_two` | `40` | Bond needed for tier 2 abilities |
| `tier_three` | `100` | Bond needed for tier 3 abilities. Must not be below `tier_two` |
| `growth_every` | `20` | Bond per growth step |
| `growth_steps` | `5` | Most growth steps a horse can take |
| `growth_speed` | `0.15` | Speed added per step, as a fraction of the horse's base speed |
| `growth_jump` | `0.15` | Jump added per step, the same way |
| `growth_health` | `0` | Health added per step, the same way |
| `ride_blocks` | `1000` | Blocks the owner has to ride the horse for each riding bonus |
| `ride_bond` | `1` | Bond gained each time |
| `jumps_per_bond` | `10` | Full-power jumps by the owner for each point of bond |
| `jump_daily_cap` | `2` | Most bond from jumping per day |
| `kill_bond` | `1` | Bond for killing a hostile mob from the saddle |
| `kill_daily_cap` | `3` | Most mounted kills that count per day |
| `save_bond` | `2` | Bond for killing something that just hurt your horse |
| `save_daily_cap` | `2` | Most saves that count per day |
| `hit_loss` | `2` | Bond lost when the owner hits the horse |
| `treat_bond` | `1` | Bond for feeding the horse its favourite treat |
| `treat_cooldown` | `6000` | Ticks before the treat counts again |
| `golden_apple_bond` | `2` | Bond for a golden apple |
| `golden_apple_cooldown` | `6000` | Ticks before a golden apple counts again |
| `foal_cap` | `50` | A foal starts with the average of its parents' bond, but never more than this |

---

## breeding.json

How foals inherit stats.

| Key | Default | What it does |
|:---|:---:|:---|
| `inherit` | `best` | Which parent's stat the foal starts from: `best`, `average`, `random_parent` or `worst` |
| `speed_variance` | `[-0.5, 1]` | Random change added on top, in blocks per second, as `[min, max]` |
| `jump_variance` | `[-0.5, 1]` | The same for jump, in the mod's own jump units (6 make one point of jump strength) |
| `health_variance` | `[-0.5, 1]` | The same for health, in hit points |

With the defaults a foal takes the better parent's stat and usually comes out a little better, sometimes a little worse.

---

## Class files

`class/<class>.json`, one per class: `race`, `war`, `western`, `draft`, `pony`, `wild`, `donkey`, `mule`, `skeleton`, `zombie` and `none`. Keys left out keep the class's own value.

| Key | Range | What it does |
|:---|:---|:---|
| `min_speed`, `max_speed` | 0 to 100 | Speed range in blocks per second |
| `min_health`, `max_health` | 1 to 1024 | Health range in hit points |
| `min_jump`, `max_jump` | blocks | Jump range in blocks |
| `bash_damage` | tiers | [Charge and kick](combat#how-hard-it-lands) multiplier on the base 7 damage |
| `bash_knockback` | 0 to 100 | Knockback multiplier for charges. Kicks use half |
| `spook_chance` | tiers, 0 to 1 | Chance to throw the rider when the rider is hit. A single number is used at bond 0, and tiers 2 and 3 get 70% and 50% of it |
| `chest_rows` | 0 to 6 | Default storage rows, for breeds that don't set their own |
| `chest_and_riders` | true/false | Can carry a chest and a second rider at once |
| `large_cart` | true/false | Can pull the large carts |
| `steady` | true/false | Doesn't rear up when it's hurt |
| `medkit_multiplier` | tiers, 1 to 100 | How much more a medkit heals this class |
| `knockback_resistance` | tiers, 0 to 1 | Knockback resistance |
| `heal_interval` | tiers, ticks | Heals 1 HP this often. `0` means no passive healing |
| `powder_snow` | true/false | Walks on powder snow |
| `road_bonus` | tiers | Speed bonus on `horse_road` blocks, as a fraction of base speed |
| `ridden_speed_bonus` | tiers | Speed bonus while ridden, as a fraction of base speed |
| `fall_damage_waiver` | blocks | Falls shorter than this do no damage |
| `step_height` | 0 to 10 | Blocks it steps up without jumping |
| `armor_multiplier` | -1 to 10 | Scales the horse's armour and armour toughness. `-0.25` means a quarter less |

The class perks that read these can still be switched off one by one in the [config](configuration#ability-toggles). A war horse's immunity to spooking comes from its `war_steady` perk, not from these files.

Breeds can also have their own speed, health and jump range in their [breed file](configuration#what-a-breed-is), which wins over the class range.

---

## Ability files

`ability/<name>.json`. Most belong to one breed's abilities; a few cover systems.

### bandits

`ability/bandits.json`, for [bandits](bandits).

| Key | Default | Range | What it does |
|:---|:---:|:---|:---|
| `patrol_chance` | `0.5` | 0 to 1 | Chance a pillager patrol is bandits instead |
| `armor_chance` | `0.4` | 0 to 1 | Chance an ordinary bandit's horse wears armour. Captains always do |
| `leather_weight` | `40` | 0 to 1000 | How often that armour is leather |
| `copper_weight` | `25` | 0 to 1000 | Copper |
| `iron_weight` | `20` | 0 to 1000 | Iron |
| `gold_weight` | `12` | 0 to 1000 | Gold |
| `diamond_weight` | `3` | 0 to 1000 | Diamond |
| `ring_radius` | `3.5` | 2 to 12 | How far out bandits circle their target, in blocks |
| `hat_drop_chance` | `0.05` | 0 to 1 | Chance a bandit drops its hat when a player kills it |
| `charge_cooldown` | `160` | 20 to 6000 | Ticks a bandit waits between charges |
| `raid_bandits_per_wave` | `2` | 0 to 12 | Bandits added to each raid wave |
| `raid_first_wave` | `2` | 1 to 10 | First wave that gets bandits |
| `raid_leader_chance` | `0.3` | 0 to 1 | Chance per wave that a bandit takes over as the wave's leader |

### wrangler

`ability/wrangler.json`, for [the Wrangler](wrangler).

| Key | Default | Range | What it does |
|:---|:---:|:---|:---|
| `bill_min_price` | `40` | 1 to 64 | Emeralds for the worst animal he'll sell |
| `bill_max_price` | `64` | 1 to 64 | Emeralds for a perfect one |
| `stock_quality` | `0.6` | 0 to 1 | How far up its breed's range a novice Wrangler's stock rolls. Also the point where the price starts climbing |
| `master_stock_quality` | `0.9` | 0 to 1 | The same for a master. Levels in between are spread evenly |
| `stock_horse_weight` | `2` | 0 to 100 | How often new stock is a horse |
| `stock_donkey_weight` | `1` | 0 to 100 | A donkey |
| `stock_mule_weight` | `1` | 0 to 100 | A mule |
| `pen_step_height` | `1.0` | 0.5 to 3 | Highest step a penned animal can climb |
| `restock_days` | `2` | 0.05 to 100 | In-game days between new animals |
| `house_weight` | `16` | 0 to 200 | How often villages pick a Wrangler House. Read when the world loads |
| `daily_rides` | `1` | 0 to 1 | `0` stops the Wrangler's rides |
| `fights_raiders` | `1` | 0 to 1 | `0` stops him fighting raiders |
| `outfit_horse_speed` | `0.1` | 0 to 1 | Speed bonus for a rider in the full cowboy outfit |

### horse_charge and medkit

| File | Key | Default | What it does |
|:---|:---|:---:|:---|
| `horse_charge` | `dismount_chance` | `0.5` | Chance a charge [knocks a rider off](combat#knocking-riders-off) |
| `medkit` | `use_below_health` | `0.5` | A medkit fires when the horse drops below this share of its health |
| `medkit` | `effect_ticks` | `600` | How long the medkit's effect lasts |

### Breed abilities

Defaults are listed as written in the shipped files. A list is per bond tier.

| File | Used by | Keys and defaults |
|:---|:---|:---|
| `top_end` | Thoroughbred | `speed_bonus` [0.35, 0.5, 0.5], `duration` [60, 60, 100], `cooldown` 100 |
| `endurance` | Arabian | `max_bonus` [0.1, 0.2, 0.2], `ramp_ticks` [400, 400, 240], `stop_grace` [0, 0, 40], `decay_per_tick` 0.001 |
| `standstill_burst` | Quarter Horse | `settle_ticks` 20, `duration` 100, `cooldown` [200, 200, 160], `speed_bonus` [0.3, 0.45, 0.45] |
| `friesian_presence` | Friesian | `calm_radius` 12, `mount_calm_radius` 24, `calms_hostiles` [0, 1, 1], `dressage_radius` 5, `dressage_push` 1.1 |
| `second_chance` | Andalusian | `resistance_ticks` 100, `resistance_level` [1, 2, 2] |
| `ironclad` | Clydesdale | `resistance_ticks` 100, `resistance_level` 1, `armor_per_barding_point` 0.25 |
| `intimidation` | Shire | `fear_ticks` 100, `snort_cooldown` 40, `radius` [10, 16, 16], `owner_reach` 16, `push` 0.42 |
| `brick_break` | Shire, Belgian | `min_speed` 0.3, `wall_height` 3, `cooldown` 600, `self_damage` 4 |
| `wild_instincts` | Mustang | `alert_radius` 15, `alert_cooldown` 120, `glow_ticks` 60, `self_heal_every` [300, 160, 160], `rider_heal_every` [0, 200, 100], `heal_amount` 2 |
| `easy_keeper` | Morgan | `bond_multiplier` [1.5, 2, 2], `step_bonus` 0.5 |
| `stock_horse` | Appaloosa | `feed_every` 100, `herd_radius` 20, `feed_radius` 12, `herd_stop_distance` 5, `herd_speed` 2 |
| `wild` | Giganteus, Przewalski, Tarpan (wild class) | `max_temper` 150, `giganteus_max_temper` 200, `bond_multiplier` 0.5, `buck_check_ticks` 200, `buck_chance` [0.1, 0.04, 0], `wary_radius` 12, `weapon_radius` 20 |
| `earthshaker` | Giganteus | `graze_every` 100, `graze_heal` 2, `min_drop` 3, `radius` 4, `damage` 30, `launch` 0.9 |
| `sidestep` | Przewalski | `dodge_chance` 0.25, `untouchable_ticks` 40 |
| `fury` | Tarpan | `fury_ticks` 100, `fury_multiplier` 2, `rush_ticks` 100, `rush_level` [1, 2, 2], `vanish_health` 0.25, `vanish_ticks` 100, `vanish_cooldown` 1200, `vanish_radius` 32 |
| `donkey_guard` | Donkey class | `radius` 12 |
| `skittish` | Miniature Donkey | `ride_ticks` 100 |
| `farm_companion` | Miniature Donkey | `twin_radius` 16, `twin_chance` 0.25 |
| `mammoth_worker` | Mammoth Donkey | `brace_knockback_resistance` 1, `brace_damage_taken` 0.8, `haste_radius` 12, `haste_level` 1 |
| `mule_sire` | Mammoth and Pêga Donkeys | `speed_bonus_min` 0.5, `speed_bonus_max` 1.5, `health_bonus_min` 2, `health_bonus_max` 4, `jump_bonus_min` 0.25, `jump_bonus_max` 0.5 |
| `pega_companion` | Pêga Donkey | `medkit_refund_chance` 0.4, `rally_ticks` 300, `rally_speed` 0.25, `rider_hunger` 0.75 |
| `thick_hide` | Poitou Donkey | `melee_damage_taken` [0.9, 0.8, 0.8] |
| `winter_feet` | Zamorano Donkey | `snow_speed_bonus` [0, 0.2, 0.5], `ice_friction` 0.6 |
| `rotten_rations` | Zombie horses | `fuel_ticks` 400, `fueled_damage_bonus` 0.15, `weakness_ticks` [0, 80, 100], `weakness_level` [1, 1, 2], `hunger_ticks` [0, 0, 100] |
| `frost_charge` | Stray horses | `slowness_ticks` 100, `slowness_level` 2 |
| `sculk_hush` | Sculk horses | `warden_range` 48, `broken_ticks` 600 |
| `sun_baked` | Husk horses | `fire_resistance_ticks` 60 |
| `drowned_rider` | Drowned horses | `dash_cooldown` 200, `dash_ticks` 8, `dash_speed` 0.9 |

Each key's allowed range is checked on load; a value outside it is pulled back in and logged.

---

## Related pages

- [Configuration](configuration): the config file, ability switches and breed files
- [Bandits](bandits) and [the Wrangler](wrangler): what the two biggest files control
- [Combat](combat): class damage and spook chances in play
- [Commands](commands): `/horse set` follows the loaded stat ranges
