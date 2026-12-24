---
title: FAQ
nav_order: 16
---

# FAQ
{: .no_toc }

1. TOC
{:toc}

---

## Installing

### What do I need to run it?

For Minecraft **26.2**: Fabric Loader **0.19.3+**, **Java 25 or newer**, [Fabric API](https://modrinth.com/mod/fabric-api), and Icy's Lib **1.2.0** or newer. These docs cover mod version **2.5.0**.

### The game won't start and it mentions Icy's Lib.

Install Icy's Lib **1.2.0** or newer for Fabric 26.2. It provides the book screen the Stable Handbook opens in, and the mod won't load without it.

### Do I need Mod Menu and Cloth Config?

No. They're optional and only add the in-game settings screen. Without them, edit `config/icys-better-horses.json` directly. See [Configuration](configuration).

### Is it safe to add to an existing world?

Yes, nothing is deleted. Your horses keep their name, owner, bond, gear, and inventory.

They **do** change colour once, though. The mod reads the vanilla coat each horse is wearing, works out the closest matching breed from it, then gives it one of that breed's own coats. Coats that don't match anything become [Mustangs](breeds/mustang). It's a one-time change on first load and the new coat sticks. Vanilla donkeys become one of the seven donkey breeds the same way.

### What happens to my horses if I remove the mod?

They survive. Breed horses are saved in a form vanilla can read, with the mod's data kept in a backup tag. Without the mod they load as plain vanilla horses; put the mod back and they return with their breed, coat, stats, bond and owner. See [Managing your horses](managing-your-horses#your-horses-are-safe-if-the-mod-is-removed).

### Does it work on a server?

Yes. The gear toggles, `horse_exclusivity` and `horse_pvp` exist specifically for multiplayer, and the server's config applies to everyone who joins. See [Configuration](configuration).

### Will horses spawn in my modded biomes?

See [Spawning](spawning#modded-biomes). Breeds read biome tags, so a small datapack can add any biome to a breed's list.

### How do I turn off bandits or the Wrangler's houses?

Both are [datapack tuning](datapack-tuning) files. Set `patrol_chance` to `0` in `better_horses/ability/bandits.json` to stop bandit patrols, and `raid_bandits_per_wave` to `0` to keep them out of raids. Set `house_weight` to `0` in `better_horses/ability/wrangler.json` to stop new Wrangler houses.

The houses are added to the village pools when the world starts, so the change needs a restart rather than `/reload`, and villages that already generated keep theirs.

---

## Horses and ownership

### Why can't my friend ride my horse?

That's [owner-only riding](ownership-and-bonding#owner-only-riding), on by default. They *can* ride behind you as a second rider while you're in the saddle.

To let one specific friend ride on their own, run `/horse trust <player>`. To let *anyone* ride *anything*, set `horse_exclusivity` to `no`. See [Commands](commands).

### Does trusting someone give them my saddle and gear?

Yes. `/horse trust` hands over everything short of ownership: riding, the gear screen, the saddlebags, a cart's chest, shearing the saddle, hitching, and the command wheel. The only thing a trusted player can't do is disown the horse.

They can also ride it away and empty it, so only trust people you'd hand a lead to. See [Commands](commands#what-trust-actually-allows).

### Where is my horse?

Open the [roster](managing-your-horses) with <kbd>G</kbd> and select the horse. Its coordinates are printed under the 3D model, along with the dimension it's in on the list row.

### My horse won't come when I whistle.

Check these:

1. **Is its bond above 0?** A freshly tamed horse ignores the whistle entirely: *"Build some bond with this horse before it will answer your whistle."* One point is enough.
2. **Is it the active horse?** If you've marked one with **Set Active** on the [roster](managing-your-horses), only that one answers. Without one, the horse you rode last comes, then your nearest.
3. **Same dimension?** *"That horse is in another dimension."*
4. **Is it towing a cart?** *"Unhitch the cart before calling or teleporting this horse."* Mules are the exception.
5. **Is it out of range?** *"That horse is too far away to hear your whistle."* The server has set a `whistle_range`. See [Configuration](configuration#tuning).

The whistle doesn't teleport a far horse onto you: it turns up 8 to 12 blocks behind you and walks over, so turn around.
6. **Are you mounted?** While riding, <kbd>P</kbd> opens the info screen instead of whistling.
7. **Is one of your horses fighting?** Then <kbd>P</kbd> calls it off instead of summoning anything. Press it again once the fight is over.

### Why can't I ride the Wrangler's horses?

They aren't yours yet. Until you buy them, clicking one just says *"This horse belongs to the Wrangler."* Buy that horse's **Bill of Sale** from the Wrangler and use it on the horse to claim it. A bill only works on the horse it was written for. See [The Wrangler](wrangler).

If the bill doesn't take, check whether the server has an ownership limit (`max_bonded_horses`). At the limit you get *"You can't bond with any more horses. Disown one to make room."* and keep the bill.

### What does "Resting" mean on the roster?

The horse is in an unloaded chunk. It's fine. Owned horses are stored persistently and get restored when you call them.

### Can I get a disowned horse back?

Sort of. [Disowning](managing-your-horses#disown) releases the horse rather than deleting it, so it's still standing there, untamed. You can walk up and tame it again.

What you can't get back is the **bond**, the saved home, and its roster entry. A re-tamed horse starts from bond 0, so treat disowning as throwing away the hours you put in, not the animal.

### Why won't it let me disown a horse?

It's still wearing gear: *"Take your equipment off this horse before disowning it."* Strip the saddle and gear first. This also stops you accidentally throwing away five diamonds.

---

## Bonding

### How long does it take to reach 100 bond?

About **100 minutes** of standing within 10 blocks of it (+1 a minute). Riding adds +1 per 1,000 blocks, a [Name Tag](ownership-and-bonding#gaining-bond) gives +10 once, and golden apples, the favourite treat and brushing each give bond every five minutes. Big jumps, mounted kills and saving your horse add a few more a day.

### Why did my horse lose bond?

You hit it. Every hit you land on your own horse while you're not riding it costs **2** bond. Summoning a fallen horse back also costs 20 by default.

### What is the "???" next to Treat?

The horse's favourite treat, which you haven't found yet. Feed it foods horses like; when you hit the favourite you get +1 bond and the screen shows what it is. See [Favourite treat](ownership-and-bonding#favourite-treat).

### Do a second and third name tag give more bond?

No. The +10 is **once per horse**.

### Does bond gain work while I'm away?

Not the passive kind. The owner has to be online, within 10 blocks, in the same dimension. Park the horse near where you're building and it builds up while you play.

### Why is my bonded horse still slow?

Bond is a **percentage** bonus on the horse's own base stats, up to +75% speed and +50% jump at 100 bond. A slow horse bonded to 100 is still a slow horse. For real speed you need good base stats too, which means [breeding](genetics).

---

## Breeding

### My two horses won't breed.

Almost always the same gender: *"These horses are the same gender and can't breed."* They both go into love mode first, hearts and all, so the hearts aren't a promise. Check on the [info screen](horse-info-screen) *before* feeding golden apples, because both apples are consumed either way.

If you'd rather not think about it, turn `gender_breeding` off in the [config](configuration). Also check neither horse is a **Gelding** or **Spayed Mare**: [gelded](ownership-and-bonding#gelding) horses never breed.

### How do I get a better horse?

Each foal stat is the **better** parent's value plus a small roll, -0.5 to +1.0, clamped to the breed's class range. So most foals beat both parents, a weak partner doesn't drag them down, and no amount of breeding pushes a horse past its class ceiling. Full method: [breeding loop](genetics#a-practical-breeding-loop).

### How do I get a mule?

Breed a horse with a donkey. The mule's size comes from its parents. See [Breeds](breeds/).

### What is the (mix) tag?

The foal inherited two different breeds. Its breed came from one parent at random and its coat was re-rolled from that breed's palette. Producing one earns **Best of Both Worlds**.

---

## Gear

### Why can't I put a stabilizer and a cart on the same horse?

They **share one slot**. A horse tows a cart or wears a stabilizer, never both. Pick per trip: stabilizer for mountains, cart for hauling.

### Why won't the saddle come off?

Gear comes off in reverse order. If a cart is hitched: *"Unhitch the cart before taking the saddle off."* If the cart has a chest: shear the chest off first. The slot flashes **red** when you skip a step.

### Why won't the chest come off the cart?

It isn't empty. A loaded chest refuses removal rather than spilling its contents.

### My horse died. Is it gone?

No. It stays on your [roster](managing-your-horses#bringing-a-horse-back), marked **Fallen**, and **Summon** brings it back for 10 XP levels and 20 bond by default. Its gear drops where it died, so go back for it. A server can change the cost, or turn revival off.

### Where did my medkit go?

It fired. Medkits are **one use**, consumed the moment the horse drops below half health. Craft a replacement; an empty slot looks the same as a full one at a glance.

### Can I enchant horse gear?

Two pieces take enchantments from books at an anvil:

- **Horse armour** takes armour enchantments.
- **[Horseshoes](equipment/horse-hooves)** take Frost Walker, Feather Falling, Soul Speed, Depth Strider, Fire Aspect, Knockback and the mod's own **Momentum**.

### How do I get a Stagecoach?

Fit a [Horse Cart](equipment/horse-cart) to a horse, open it with <kbd>Left Alt</kbd>, and pick **Stagecoach** on the **Cart** tab. It's too heavy for one horse: lead a second horse to it on a lead and right-click the stagecoach. Then fit it with a bed, drawers, a furnace, a crafting table or chests. Sleeping in its bed earns **Room and Board**.

### How do I dye cowboy gear?

Put the hat, chaps or boots in a crafting grid with any dye. Ponchos are sold in a village's own colours and can be re-dyed the same way. The **sombrero** that savanna Wranglers sell can't be dyed. All the pieces come from [Wranglers](wrangler), and bandits sometimes drop a hat.

Wear hat (or sombrero), poncho, chaps and boots together and any horse you ride runs 10% faster.

### How do I get one of the special name-tag coats?

Name the horse with the right name. Each special coat belongs to one breed and one name. The list is on [Named coats](named-coats).

---

## Controls

### What are the default keys?

<kbd>P</kbd> whistle/info, <kbd>R</kbd> command wheel, <kbd>G</kbd> manage horses, <kbd>V</kbd> gear up, <kbd>Z</kbd> gear down, <kbd>H</kbd> rear, <kbd>Left Ctrl</kbd> free look, <kbd>Left Alt</kbd> open cart, <kbd>B</kbd> toggle charge. All rebindable in **Options → Controls → Icy's Better Horses**.

<kbd>P</kbd>, <kbd>Left Ctrl</kbd> and <kbd>Left Alt</kbd> clash with vanilla Social Interactions, Sprint, and whatever your other mods use. Minecraft flags clashes in red on the controls screen.

### How do I get the big wagon?

Put a cart on a **draft horse** ([Percheron](breeds/percheron), [Clydesdale](breeds/clydesdale), [Shire](breeds/shire), [Belgian](breeds/belgian)), then press <kbd>Left Alt</kbd> while looking at it and pick the **Wagon** on the **Cart** tab. Only draft horses can pull it. See [Horse Cart](equipment/horse-cart).

### How do I turn on auto-ride?

**Double-tap <kbd>W</kbd>** while riding. Tap any movement key to cancel.

### The horse turns when I move the mouse. Can I look around?

You already can. You get up to **90 degrees** of free look while stationary before the horse follows your gaze. Hold <kbd>Left Ctrl</kbd> (Free Look) to look all the way round while the horse keeps its heading.

### Can I change how the command wheel looks?

Yes. **Command wheel style** in the HUD config switches between the horseshoe (default) and the dial. See [Command wheel](command-wheel#the-two-styles).

---

## Still stuck?

Open an issue on [GitHub](https://github.com/Icywhenhot/Icy-s-Better-Horses/issues).
