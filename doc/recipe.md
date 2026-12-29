# Infusing recipes

This page is for modpack and datapack developers who want to add their own recipes to the
Experience Infuser. It applies to Minecraft 1.20.1 and works the same on Fabric and Forge.

An infusing recipe takes **one or two input items** and, optionally, **experience**. It instantly
gives **an item, experience, or both**.

- [Quick start](#quick-start)
- [Format](#format)
- [Matching rules](#matching-rules)
- [NBT](#nbt)
- [Examples](#examples)
- [Troubleshooting](#troubleshooting)

## Quick start

Put each recipe in its own JSON file in a datapack:

```
my_datapack/
├── pack.mcmeta
└── data/
    └── my_pack/
        └── recipes/
            └── coal_to_diamond.json
```

`pack.mcmeta` (1.20.1 uses pack format 15):

```json
{
  "pack": {
    "pack_format": 15,
    "description": "My infusing recipes"
  }
}
```

`coal_to_diamond.json`, the smallest useful recipe:

```json
{
  "type": "experience_infuser:infusing",
  "inputs": [
    { "ingredient": { "item": "minecraft:coal_block" } }
  ],
  "result": { "item": "minecraft:diamond" }
}
```

Run `/reload` to apply changes without restarting. The recipe's ID comes from its path, here
`my_pack:coal_to_diamond`.

## Format

### Recipe

| Field | Required | Default | Description |
|---|---|---|---|
| `type` | yes | | Always `"experience_infuser:infusing"` |
| `inputs` | yes | | List of 1 or 2 [inputs](#input) |
| `experience_cost` | no | none | [Experience](#experience) taken from the player |
| `result` | see below | none | [Item](#result) the player gets |
| `experience_reward` | see below | none | [Experience](#experience) given when the result is taken |

A recipe needs a `result`, an `experience_reward` above 0, or both.

### Input

| Field | Required | Default | Description |
|---|---|---|---|
| `ingredient` | yes | | Item, tag or list, in the [vanilla format](#ingredient) |
| `count` | no | `1` | Items needed, from 1 to the item's stack size |
| `action` | no | `"consume"` | What happens to the input, see [Actions](#actions) |
| `damage` | no | `1` | Durability lost per craft. Only with `"action": "damage"` |
| `nbt` | no | none | Data the item must have, see [NBT](#nbt) |
| `remainder` | no | the item's own | What is returned, see [Remainder](#remainder). Only with `"action": "consume"` |
| `copy_nbt` | no | `false` | Copies this item's data to the result, see [Copying NBT](#copying-nbt) |

### Ingredient

| Form | Example |
|---|---|
| Item | `{ "item": "minecraft:diamond" }` |
| Tag | `{ "tag": "minecraft:logs" }` |
| Any of several | `[ { "item": "minecraft:apple" }, { "tag": "minecraft:logs" } ]` |

If your pack supports both loaders, note that common tags usually have different names, for example
`forge:ingots/iron` on Forge and `c:iron_ingots` on Fabric.

### Actions

| Action | Effect |
|---|---|
| `"consume"` | Uses up `count` items |
| `"damage"` | Keeps the item, but it loses `damage` durability |
| `"keep"` | Needs the item but doesn't change it, useful for molds and catalysts |

To use up a tool completely, use `"consume"`.

Rules for `"damage"`:

- `count` must be 1, and the item must have durability. Items without durability in a tag never match.
- The tool must survive. It needs **more** durability left than `damage`, otherwise the recipe
  doesn't match.
- The loss is always exact: the Unbreaking enchantment is ignored.
- Unbreakable tools (`{Unbreakable:1b}`) work and lose nothing.

### Remainder

Some items leave something behind when consumed, like an empty bucket from a lava bucket.

| Value | Returned per craft |
|---|---|
| left out | The item's normal remainder, once for each item consumed |
| `"none"` | Nothing |
| `{ "item": "...", "count": 1, "nbt": "..." }` | Exactly this. `count` and `nbt` are optional |

A custom remainder is the total for one craft and is **not** multiplied by the input's `count`.

Potions have no normal remainder in Minecraft, so set `{ "item": "minecraft:glass_bottle" }` if you
want the bottle back.

Returned items go to the input slot if they fit, otherwise to the player.

### Result

| Field | Required | Default | Description |
|---|---|---|---|
| `item` | yes | | Item ID |
| `count` | no | `1` | From 1 to the item's stack size |
| `nbt` | no | none | Data added to the item, see [NBT](#nbt) |

### Experience

Use **either** levels or points, not both:

```json
{ "levels": 5 }
```

```json
{ "points": 100 }
```

The amount is a whole number, 0 or more. Points are usually better for precise balancing, because a
level is worth more points the higher the player's level is.

## Matching rules

1. **Order doesn't matter.** Either input can be in either slot.
2. **A recipe with one input needs the other slot to be empty.**
3. **Extra items are fine.** A stack may be larger than `count`; the rest stays in the slot.
4. **If several recipes match**, the one that needs the most items in total is used. If that's equal,
   the recipe whose ID sorts first is used.

For example, with one recipe for 1 coal and another for 4 coal, a stack of 3 uses the first and a stack
of 9 uses the second.

## NBT

NBT is written **as text**, in the same syntax as the `/give` command. This keeps number types exact:
`3s` (short) and `3` (int) are different values and don't match each other.

Use single quotes inside the text, so you don't have to escape double quotes:

```json
"nbt": "{Potion:'minecraft:strong_healing'}"
```

To see an item's data in game, hold it and run `/data get entity @s SelectedItem`.

**On an input**, the item must contain everything listed, and may contain more. For example,
`{Potion:'minecraft:healing'}` still matches a potion that also has a custom name.

**On a result**, the data is added to the created item.

### Copying NBT

With `"copy_nbt": true`, the result receives the input's data, such as enchantments, custom name and
damage. Use it for upgrades.

- Only one input per recipe can use it, and the recipe needs a `result`.
- If the result has its own `nbt`, those values win. Lists such as `Enchantments` are replaced, not
  combined.
- Damage is copied too, but the result always keeps at least 1 durability. To repair the item instead,
  set `"nbt": "{Damage:0}"` on the result.

> **Warning: `copy_nbt` can duplicate items.** Some items store other items in their NBT, such as filled
> shulker boxes, bundles and many modded backpacks. The mod doesn't prevent this, so avoid these
> combinations for such items:
>
> - **`copy_nbt` with `"action": "keep"` or `"damage"`:** the original item stays, and the result gets a
>   copy of its contents.
> - **`copy_nbt` with a result `count` above 1:** every resulting item gets its own copy of the contents.
>
> Both are safe for data that isn't valuable by itself, such as a custom name. Remember that tags can
> include container items added by other mods.

## Examples

### Tool that gets damaged

4 diamonds, any pickaxe (loses 25 durability) and 5 levels give 2 diamond blocks and 50 points.

```json
{
  "type": "experience_infuser:infusing",
  "inputs": [
    {
      "ingredient": { "item": "minecraft:diamond" },
      "count": 4
    },
    {
      "ingredient": { "tag": "minecraft:pickaxes" },
      "action": "damage",
      "damage": 25
    }
  ],
  "experience_cost": { "levels": 5 },
  "result": { "item": "minecraft:diamond_block", "count": 2 },
  "experience_reward": { "points": 50 }
}
```

### Catalyst that is kept

The heart of the sea is needed but not used up.

```json
{
  "type": "experience_infuser:infusing",
  "inputs": [
    { "ingredient": { "item": "minecraft:prismarine_shard" }, "count": 8 },
    { "ingredient": { "item": "minecraft:heart_of_the_sea" }, "action": "keep" }
  ],
  "experience_cost": { "points": 100 },
  "result": { "item": "minecraft:sea_lantern", "count": 4 }
}
```

### Storing experience in an item

```json
{
  "type": "experience_infuser:infusing",
  "inputs": [
    { "ingredient": { "item": "minecraft:glass_bottle" } }
  ],
  "experience_cost": { "points": 10 },
  "result": { "item": "minecraft:experience_bottle" }
}
```

### Experience only

There is no `result`, so the player only gets experience.

```json
{
  "type": "experience_infuser:infusing",
  "inputs": [
    { "ingredient": { "item": "minecraft:emerald" }, "count": 8 }
  ],
  "experience_reward": { "levels": 1 }
}
```

### Specific potion, returning the bottle

```json
{
  "type": "experience_infuser:infusing",
  "inputs": [
    {
      "ingredient": { "item": "minecraft:potion" },
      "nbt": "{Potion:'minecraft:strong_healing'}",
      "remainder": { "item": "minecraft:glass_bottle" }
    },
    { "ingredient": { "item": "minecraft:apple" } }
  ],
  "result": { "item": "minecraft:golden_apple" }
}
```

### Consuming a bucket completely

Without `"remainder": "none"`, the empty bucket would be returned.

```json
{
  "type": "experience_infuser:infusing",
  "inputs": [
    { "ingredient": { "item": "minecraft:lava_bucket" }, "remainder": "none" }
  ],
  "result": { "item": "minecraft:obsidian" }
}
```

### Upgrade that keeps enchantments

```json
{
  "type": "experience_infuser:infusing",
  "inputs": [
    { "ingredient": { "item": "minecraft:diamond_pickaxe" }, "copy_nbt": true },
    { "ingredient": { "item": "minecraft:netherite_ingot" } }
  ],
  "experience_cost": { "levels": 10 },
  "result": { "item": "minecraft:netherite_pickaxe" }
}
```

### Enchanted result

```json
{
  "type": "experience_infuser:infusing",
  "inputs": [
    { "ingredient": { "item": "minecraft:diamond_sword" } },
    { "ingredient": { "item": "minecraft:quartz" }, "count": 32 }
  ],
  "experience_cost": { "levels": 15 },
  "result": {
    "item": "minecraft:diamond_sword",
    "nbt": "{Enchantments:[{id:'minecraft:sharpness',lvl:3s}]}"
  }
}
```

## Troubleshooting

A broken recipe is skipped and doesn't affect the others. Search the server log (or the game log in
singleplayer) for `Parsing error loading recipe`; the next line gives the reason:

| Message | Fix |
|---|---|
| `Unknown field '...' in input` | Check the spelling and that the field is in the right place |
| `Unknown item '...'` | Check the item ID and that its mod is installed |
| `Input count ... is more than the stack size of ...` | Lower `count` |
| `Action 'damage' needs an item with durability` | Use `consume` or `keep` |
| `'damage' is only allowed with action 'damage'` | Add `"action": "damage"` |
| `'remainder' is only allowed with action 'consume'` | Remove `remainder` |
| `... must have either 'points' or 'levels'` | Use exactly one of them |
| `Recipe needs a 'result' or an 'experience_reward'` | Add at least one |
| `Invalid nbt '...'` | Test the same text with `/give` |

If the recipe loads but doesn't work:

- **Look for `Unknown field '...' in infusing recipe ...` in the log.** Unknown top-level fields are
  ignored with a warning, so a misspelled `experience_cost` makes the recipe free.
- **Check tag names.** Tags can't be checked while loading, so a wrong tag simply never matches.
- **Check the other slot.** It must be empty for recipes with one input.
- **Check NBT number types**, for example `lvl:3s` instead of `lvl:3`.
- **Check the tool's durability.** It must have more left than `damage`.
