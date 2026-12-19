---
title: Horse Cart
parent: Equipment
nav_order: 7
---

# Horse Cart
{: .no_toc }

One cart item, three bodies. A light Buggy with a plough, a big Wagon for heavy horses, and a two-horse Stagecoach you can sleep in.
{: .fs-5 .fw-300 }

1. TOC
{:toc}

---

## Crafting

{% include craft.html id="horse_cart_gear" %}

Make the wheels first. Any wood type works throughout.

---

## Hitching it to a horse

The cart slots into the **harness slot** of an [Upgraded Saddle](upgraded-saddle). Once fitted it appears behind your horse and rolls along as you ride.

Quickest method: **right-click the horse while holding the cart**. It goes straight on, provided the horse wears an Upgraded Saddle and that slot is empty.

Every horse, donkey and mule can pull the Buggy and the Stagecoach. The one exception is the **Miniature Donkey**, which can't take a cart at all.

{: .warning }
> The cart **shares its slot with the [Glidewing Harness](horse-stabilizer)**. A horse tows a cart or wears a harness, never both. Hauling cargo means giving up your fall protection, so pick your route accordingly.

---

## Cart types

The cart item remembers which body it has. Switch between them on the **Cart** tab of the [cart screen](#the-cart-screen): flip through the bodies with the **<** and **>** arrows, then press **Switch to this cart**.

| | Buggy | Wagon | [Stagecoach](stagecoach) |
|:---|:---:|:---:|:---:|
| Who can pull it | Any cart horse | Draft horses, donkeys, mules, Giganteus | Any cart horse, **plus a second horse** |
| Seats behind the driver | 2 | 4 | Up to 4 |
| Seats left with a chest fitted | 0 | 2 | Depends on fittings |
| Cargo | 54 slots | **90 slots** | 54 in the drawers, plus up to two 36-slot side chests |
| Takes a plough | Yes | No | No |
| Shades undead riders | No | Yes, with the tarp up | No |

The driver's bench up front always seats two: whoever sits down first drives.

If the swap isn't allowed, the switch button greys out and shows the reason instead:

| Button says | What to do |
|:---|:---|
| Drafts and donkeys | This horse can't pull the Wagon |
| Too many riders | Unload some passengers |
| Take the plough off | Shear the plough off first |
| Empty the outer columns | Move items out of the chest columns the smaller cart doesn't have |
| No room here | A parked cart needs space around it to grow |
| Unhitch the second horse | Only when leaving the Stagecoach: sneak and right-click the second horse with an empty hand |

---

## Passengers

The Buggy seats **four**:

| Position | Seats | Notes |
|:---|:---:|:---|
| Driver's bench (front) | 2 | Whoever sits down **first drives the horse** |
| Bed (rear) | 2 | Lost if a chest is fitted |

The cart accepts **anything a boat would**. Animals that wander into the bed climb aboard on their own, so you can herd livestock in and drive them home instead of leading them one at a time. Once you're driving, an animal can ride shotgun in the free seat beside you.

{: .note }
> Auto-boarding can be switched off with `cart_pickup` in the [config](../configuration). With it off no cart picks up mobs, whatever its own Riders tab says. Which mobs are eligible is a tag, `icys-better-horses:cart_cargo_blocked` to keep something out and `icys-better-horses:cart_cargo_allowed` to let something oversized in. See [datapack hooks](../configuration#datapack-hooks).

### Unloading

- **Sneak + right-click an animal** to set that one down.
- Press **Unload all** on the cart screen's **Riders** tab to set everything down at once.

---

## The cart screen

**Sneak + right-click the cart**, or press **Open Cart** (default <kbd>Left Alt</kbd>) while riding it or looking at it, to open the cart's own screen. With a cart hitched, the horse's inventory also gets a small cart icon that opens it. It has three tabs:

| Tab | What it's for |
|:---|:---|
| **Cargo** | The cart's chest. Locked until a chest is fitted |
| **Cart** | Pick the body (**Buggy**, **Wagon** or **Stagecoach**), see its seats and slots, fit a chest, plough or Stagecoach fittings, and fold the Wagon's **tarp** away |
| **Riders** | Whether the cart picks up mobs on its own, and which kinds: **Passive** (cows, sheep, villagers), **Neutral** (wolves, bees, llamas, spiders), **Hostile** (zombies, skeletons, creepers). Plus **Unload all** |

A parked cart opens the same screen.

---

## Fitting a chest

**Right-click the cart with a Chest** in hand to mount it in the bed, or drop it into the chest slot on the **Cart** tab.

Open the [cart screen](#the-cart-screen) and its **Cargo** tab is the chest. On the Buggy you get a full **double chest** of storage, and the lid swings up while you're browsing.

{: .note }
> The chest fills the bed, so a Buggy hauling cargo carries **no back-seat passengers**. The driver's bench still seats two.

### Taking the chest off

**Shears** remove the chest and drop it beside the horse.

Empty it first, because a loaded chest refuses to come off rather than spilling across the road:

> Empty the cart's chest before shearing it off.

---

## The Wagon

Pick the **Wagon** on the **Cart** tab and the cart swaps to a longer body on a bigger frame. A parked cart can switch too, if there's room around it.

Only heavy pullers can take it:

- the four draft breeds: [Percheron](../breeds/percheron), [Clydesdale](../breeds/clydesdale), [Shire](../breeds/shire) and [Belgian](../breeds/belgian)
- every donkey except the Miniature Donkey
- every mule
- the **Giganteus**, through its Mammoth Hitch ability

Ask any other horse and it refuses:

> Only draft horses and donkeys can pull the large cart.

| | Buggy | Wagon |
|:---|:---:|:---:|
| Bed seats | 2 | **4** |
| Bed seats with a chest | 0 | **2** |
| Chest size | Double chest, 54 slots | **90 slots** |
| Takes a plough | Yes | No |
| Shades riders from the sun | No | **Yes** |

{: .tip }
> The Wagon has a tarp roof, so **undead riding in it don't burn in daylight**. It's a safe way to haul zombies or a zombie villager you're taking home to cure. Fold the tarp away on the **Cart** tab and the Wagon is open to the sky like the Buggy.

{: .note }
> This is the reason to raise a draft horse. They're the slowest class in the mod, and the Wagon is what they're for: six seats and ninety slots is a moving base camp.

---

## The Stagecoach

The third body is a closed coach with doors, a roof, a bed and room for a furnace and a crafting table. It needs **two horses**. It has its own page: [Stagecoach](stagecoach).

---

## Fitting a plough

**Right-click the Buggy with any hoe** and a plough drops down behind the bed. From then on, driving the cart over **grass, dirt, coarse dirt, rooted dirt, podzol or mycelium** turns a **three-block-wide** strip into farmland behind you, one pass, no dismounting. It reaches two blocks up or down and follows the tilt of the cart, so it keeps working uphill and downhill.

Fit a **shovel** instead and the same plough lays a **three-wide dirt path** as you drive.

Grass, ferns, flowers and bushes in the way are cut and dropped, and the ground under them is tilled. Crops are left alone unless `plough_crops` is on in the [config](../configuration). Anything else sitting on the ground, a block or a torch, makes the plough skip that spot. It also respects claim and spawn protection: anything the driver couldn't till by hand, the plough leaves alone.

{: .note }
> Which blocks it turns is the `icys-better-horses:ploughable` tag, so a pack can add its own soil types. See [datapack hooks](../configuration#datapack-hooks).

{: .note }
> Only the Buggy takes a plough. A cart wearing a plough refuses to switch to the Wagon or the Stagecoach until you shear it off.

### Wear

The hoe on the cart takes **one point of durability per block turned**, and it keeps its enchantments while it's on there, so **Unbreaking** and **Mending** are worth having. When it finally breaks, the plough drops off the cart with it.

### Taking the plough off

**Shears**, the same as the chest. If the cart has both fitted, the shears take the **plough first** and the chest on the next click.

---

## Parking a cart on its own

**Right-click the ground** with the cart to stand one up by itself, shafts down, no horse needed. It keeps whichever body it had.

A parked Buggy or Wagon is **decoration** and nobody rides it, but a **Chest** and a **plough** both fit it exactly as they do a hitched one (a parked plough turns nothing, of course). That makes it a good-looking storage prop for a stable, market stall, or camp. A parked Stagecoach still has working seats, storage and a bed.

To pick it back up, **hit it a few times**, like a boat. Breaking one drops whatever was fitted to it: the chest and everything inside, and the plough's hoe.

If the horse pulling a cart dies, the cart is left standing where it was, with its chest and plough still on.

---

## Removal order

Gear comes off in the reverse order it went on. The slot **flashes red** if you try to skip a step:

1. **Shear the plough** off, if one is fitted
2. **Shear the chest** off the cart
3. **Unhitch the cart**
4. **Then** the saddle can come off

The relevant messages:

> Shear the chest off the cart before unhitching it.

> Unhitch the cart before taking the saddle off.

---

## Related pages

- [Stagecoach](stagecoach): the two-horse body
- [Wheel](wheel): the component you need two of
- [Glidewing Harness](horse-stabilizer): the alternative use for this slot
- [Upgraded Saddle](upgraded-saddle): required to hitch a cart at all
- [Recipes](../recipes)
