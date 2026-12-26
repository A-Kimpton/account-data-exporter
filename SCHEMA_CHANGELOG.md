# Schema changelog

Shape changes to the export JSON, tracked by **`schemaVersion`** (semver — see
[SCHEMA.md](SCHEMA.md) for the rules and the full current schema). This logs only
changes to the data *shape*; plugin builds that don't change the shape bump
`exportVersion` instead and aren't listed here.

`1.0.0` is the initial launch (the baseline schema in SCHEMA.md) and isn't
enumerated; entries below cover everything since.

Bump rules: **major** = breaking change · **minor** = new top-level content block ·
**patch** = additive fields on an existing block.

---

## 1.7.0: Sailing islands

**Minor** · one new top-level content block · backward-compatible.

`sailingIslands`: which of the 29 island amenities are built, and for the 12 lost schematics
whether each is learned and its lockbox opened. Toggle default on.

```json
"sailingIslands": {
  "amenitiesBuilt": 9, "amenitiesTotal": 29,
  "amenities": [ { "island": "Vatrachos Island", "name": "Pottery oven", "built": false }, "..." ],
  "schematicsLearned": 1, "schematicsTotal": 12,
  "schematics": [ { "name": "Gale catcher", "learned": false, "lockboxIsland": "Anglers' Retreat", "lockboxOpened": false }, "..." ]
}
```

---

## 1.6.0 — Giants' Foundry

**Minor** · one new top-level content block · backward-compatible.

`giantsFoundry`: Foundry Reputation and the unlock state of all 15 purchasable moulds
(5 fortes, 5 blades, 5 tips). Toggle default on.

```json
"giantsFoundry": {
  "reputation": 1383, "mouldsUnlocked": 15, "mouldsTotal": 15,
  "moulds": [ { "name": "Stiletto Forte", "type": "forte", "unlocked": true }, "..." ]
}
```

---

## 1.5.1 — diary task progress

**Patch** · additive fields on `achievementDiaries` · backward-compatible.

Each diary tier gains `allTasksDone` (every task done, claimed or not; `complete`
still means the reward is claimed), `tasksCompleted`, `tasksTotal`, and a `tasks`
list of `{ name, completed }` (behind the new "Diary task list" toggle, default on).
Regions and the block itself gain `tasksCompleted` / `tasksTotal` rollups (492 tasks
overall).

```json
"easy": {
  "complete": true, "value": 1, "allTasksDone": true, "tasksCompleted": 10, "tasksTotal": 10,
  "tasks": [ { "name": "Essence Mine", "completed": true }, { "name": "Steal Cake", "completed": true }, "..." ]
}
```

---

## 1.5.0 — status effects

**Minor** · one new top-level content block · backward-compatible.

`effects`: poison/venom state (with antipoison/antivenom immunity and the raw varp),
antifire and super antifire potion protection, and the list of active prayers by
`Prayer` enum name. An empty `activePrayers` is an observed "none on"; an absent
block means unavailable. Toggle default on.

```json
"effects": {
  "poison": { "state": "venomed", "immunity": "none", "raw": 1000004 },
  "antifire": { "antifire": false, "superAntifire": true },
  "activePrayers": ["PROTECT_FROM_MAGIC", "RIGOUR"]
}
```

---

## 1.4.0 — potion storage

**Minor** · one new top-level content block · backward-compatible.

`potionStorage`: the bank's potion storage as a container. Finished potions are
the 1-dose item with `quantity` = doses and `price` = per-dose price (4-dose GE
price ÷ 4, falling back to the next highest dose with a price); unfinished
potions are counted as items at their own price; vials are a `Vial` stack.
Toggle default on.

```json
"potionStorage": {
  "loaded": true, "fromCache": false, "lastSeenTimestamp": 1794501939446,
  "value": 8685225, "itemCount": 2,
  "items": [
    { "slot": 0, "id": 143, "name": "Prayer potion(1)", "quantity": 4378, "price": 1950, "value": 8537100, "...": "..." },
    { "slot": 1, "id": 229, "name": "Vial", "quantity": 49375, "price": 3, "value": 148125, "...": "..." }
  ]
}
```

---

## 1.3.0 — storage kit containers

**Minor** · four new top-level content blocks · backward-compatible.

`seedBox`, `tackleBox`, `forestryKit`, `huntsmansKit`: same container shape and
last-known-good semantics as the bank. One "Storage containers" toggle covers
all four (default on).

---

## 1.2.0 — seed vault + looting bag containers

**Minor** · two new top-level content blocks · backward-compatible.

`seedVault` and `lootingBag`: same container shape as `bank` (items with
prices/high-alch, loaded/fromCache last-known-good semantics — the vault loads
when opened, the bag when checked). New Section toggles, default on. Consumers
use these to know an item is owned even when it isn't in the bank.

---

## 1.1.0 — integrations: bank tags + inventory setups

**Minor** · two new top-level content blocks · backward-compatible.

The plugin config gained an **Integrations** section (Hunter rumours moved
there; new toggles for both blocks, default on).

| Block | Source | Notes |
|-------|--------|-------|
| `bankTags` | RuneLite built-in Bank Tags plugin | Tag tabs with name, icon item id, and tagged item ids. |
| `inventorySetups` | Inventory Setups hub plugin (V3 storage) | Each saved setup with items in their container positions (inventory/equipment/rune pouch/bolt pouch/quiver), name resolved at export time, notes/favorite/spellbook/icon. |

---

## 1.0.4 — high-alch prices + bank tabs

**Patch** · additive fields · backward-compatible.

| Field | Type | Notes |
|-------|------|-------|
| `inventory/equipment/bank.items[].haPrice` | int | High-alchemy value per item. |
| `inventory/equipment/bank.items[].haValue` | long | `haPrice * quantity`. |
| `bankTabSizes` | int[9] | Sizes of bank tabs 1–9 (varbits `bank_tab_1..9`). Container order is tab 1..9 first, then the main tab — item→tab derives from cumulative sizes. |

---

## 1.0.3 — quest points

**Patch** · one additive field · backward-compatible.

| Field | Type | Notes |
|-------|------|-------|
| `quests.questPoints` | int | The player's quest points (QP varp). Consumers use it e.g. to know which slayer block slots are unlocked (one per 50 QP). |

---

## 1.0.2 — combat achievement task list is now optional

**Patch** · an existing field may now be absent · backward-compatible for consumers
that already treat missing fields as "not exported" (as SCHEMA.md instructs).

The plugin gained a **"Combat achievement task list"** config toggle (default on).
When off, `combatAchievements.tiers[].tasks` is omitted and only the per-tier
`completed`/`total` counts are exported — the task list dominates snapshot size
(~550 entries). No new fields.

| Field | Change |
|-------|--------|
| `combatAchievements.tiers[].tasks` | May be absent (config toggle off). Counts remain. |

Plugin builds `0.6.0+` also skip writing snapshots whose content hasn't changed
(a heartbeat write still lands at least every 2 minutes while logged in). This is
a behaviour change, not a shape change — noted here because consumers polling
file mtimes will see far fewer updates while the player idles.

---

## 1.0.1 — decoded slayer area + boss names

**Patch** · additive fields on the existing `slayer.currentTask` block · backward-compatible.

Konar tasks carry a raw `areaId` and boss tasks a raw `bossId` that previously had
to be decoded against the game cache by the consumer. The exporter now decodes
both at export time (the same DB-table lookups RuneLite's Slayer plugin uses) and
ships the human-readable name beside each id.

| Field | Type | Notes |
|-------|------|-------|
| `slayer.currentTask.areaName` | string \| null | Konar's required kill location, decoded from `areaId`. `null` when `areaId` is `0`. |
| `slayer.currentTask.bossName` | string \| null | Boss for a boss-slayer task, decoded from `bossId`. `null` when `bossId` is `0`. |

Example — `slayer.currentTask` for a Konar "Blue dragons in Taverley Dungeon"
assignment. (The `areaId`/`areaName` pairing is illustrative: the name is read
from the game cache at export time, so it always matches whatever `areaId` holds.)

```json
{
  "hasTask": true,
  "taskId": 28,
  "name": "Blue dragons",
  "amountRemaining": 122,
  "initialAmount": 150,
  "areaId": 51,
  "areaName": "Taverley Dungeon",
  "assignedMasterId": 8,
  "assignedMasterName": "Konar quo Maten",
  "bossId": 0,
  "bossName": null
}
```

Non-Konar, non-boss tasks keep `areaId: 0` / `bossId: 0` with `areaName` and
`bossName` set to `null` (as in [example.json](example.json)):

```json
{
  "hasTask": false,
  "taskId": 18,
  "name": "Trolls",
  "amountRemaining": 0,
  "initialAmount": 180,
  "areaId": 0,
  "areaName": null,
  "assignedMasterId": 5,
  "assignedMasterName": "Nieve",
  "bossId": 0,
  "bossName": null
}
```
