# Account Data Exporter — JSON schema

This document describes the JSON written by the Account Data Exporter RuneLite plugin.
[`example.json`](example.json) is a complete, illustrative sample.

## Output files

Written to `.runelite/account-data-exporter/`:

| File | Contents |
|------|----------|
| `latest.json` | The most recent snapshot, for any account. |
| `<RSN>.json` | The most recent snapshot for that account (RSN sanitised: `[^a-zA-Z0-9 _-]` → `_`). |

Files are written atomically (temp file + rename), so a reader never sees a half-written file.
Real output is minified; `example.json` is pretty-printed for readability.

## When it's written

A snapshot is produced on a game-tick heartbeat: starting 5 ticks after login, then every
`exportIntervalTicks` (default 5 ticks ≈ 3s). Each snapshot is a full document — there is no diffing.

## Versioning

| Field | Type | Meaning |
|-------|------|---------|
| `schemaVersion` | string | Semantic version of the data shape (e.g. `"1.7.0"`). Currently `1.7.0`. |
| `exportVersion` | string | Plugin/export build version (e.g. `"0.10.0"`). Informational. |

`schemaVersion` is semver: **major** = breaking shape change (rename/remove/retype a field, restructure a block); **minor** = a new top-level content block added; **patch** = additive fields on an existing block. `1.0.0` was the initial launch. Consumers should branch on the **major** component — minor and patch changes are backward-compatible (treat unknown fields/blocks as optional). Per-version additions (with example blocks) are logged in [SCHEMA_CHANGELOG.md](SCHEMA_CHANGELOG.md).

> Note: versions `1` (integer) predate this scheme and are equivalent to `1.0.0`. Consumers should accept either an integer or a semver string for `schemaVersion`.

## Section toggles & omission contract

Each data section has a config toggle (all default **on**). **A disabled section's key is omitted
entirely** — treat an absent key as "not exported". Null is never emitted (Gson drops nulls), so
absent and null are equivalent: "no data".

| Toggle (config key) | Section key(s) |
|---------------------|----------------|
| `exportCharacterMeta` | `status`, `location`, `animation` |
| `exportSkills` | `skills` |
| `exportInventory` | `inventory` |
| `exportEquipment` | `equipment` |
| `exportBank` | `bank` |
| `exportGrandExchange` | `grandExchange` |
| `exportQuests` | `quests` |
| `exportAchievementDiaries` | `achievementDiaries` |
| `exportCombatAchievements` | `combatAchievements` |
| `exportSlayer` | `slayer` |
| `exportHunterRumours` | `hunterRumours` |
| `exportCombat` | `combat` |
| `exportSeedVault` | `seedVault` |
| `exportLootingBag` | `lootingBag` |
| `exportExtraContainers` | `seedBox`, `tackleBox`, `forestryKit`, `huntsmansKit` |
| `exportPotionStorage` | `potionStorage` |
| `exportEffects` | `effects` |
| `exportGiantsFoundry` | `giantsFoundry` |
| `exportSailingIslands` | `sailingIslands` |

The identity/meta header and value totals (below) are always present.

## Units & conventions

- **gp values** (`value`, `*Value`, `*Estimate`): integer coins.
- **xp**: raw experience (e.g. `13034431`).
- **timestamps**: `timestamp` is epoch milliseconds; `timestampIso` is ISO-8601 UTC.
- **percentages** (`runEnergyPercent`, `specialAttackPercent`, `healthPercent`, `completionPercent`):
  `0.0`–`100.0` doubles.
- **durations** (`durationMs`): milliseconds.

---

## Top-level: identity & meta (always present)

| Field | Type | Notes |
|-------|------|-------|
| `schemaVersion` | string | Semver; see Versioning. |
| `exportVersion` | string | See Versioning. |
| `timestamp` | long | Epoch ms when the snapshot was built. |
| `timestampIso` | string | ISO-8601 UTC equivalent. |
| `rsn` | string | Display name of the logged-in account. |
| `world` | int | Current world number. |
| `gameState` | string | RuneLite `GameState` name (e.g. `LOGGED_IN`). |
| `combatLevel` | int | |
| `totalLevel` | int | Sum of real skill levels (excludes the OVERALL pseudo-skill). |
| `totalXp` | long | Sum of skill experience. |
| `accountType` | int | Raw IRONMAN varbit value. |
| `accountTypeName` | string | Slug: `normal`, `ironman`, `ultimate_ironman`, `hardcore_ironman`, `group_ironman`, `hardcore_group_ironman`, `unranked_group_ironman`. |
| `fps` | int | Client FPS at snapshot time. |
| `exportIntervalTicks` | int | The configured export interval. |
| `exportDirectory` | string | Absolute path the files were written to. |

## Value totals (always present)

| Field | Type | Notes |
|-------|------|-------|
| `carriedValue` | long | `inventory.value + equipment.value` (0 for sections that are off/unloaded). |
| `knownAccountValue` | long | `bank.value + carriedValue`. |
| `grandExchangeAccountValueEstimate` | long | Estimated gp tied up in active GE offers (see `grandExchange`). |
| `knownAccountValueWithGeEstimate` | long | `knownAccountValue + grandExchangeAccountValueEstimate`. |

---

## `status` (object)

| Field | Type | Notes |
|-------|------|-------|
| `runEnergyPercent` | double | 0–100. |
| `weight` | int | kg. |
| `specialAttackPercent` | double | 0–100 (normalised from the raw 0–1000 varp). |
| `specialAttackEnabled` | boolean | Whether special attack is toggled on. |

## `effects` (object)

Observed status effects, read straight from client vars on every export. Nothing is
inferred from timers, inventory or animations, and no durations are exported. Behind the
"Status effects" toggle. Like every section, it is only exported while logged in, so an
absent `effects` key means "unavailable", never "clear" or "no prayers". Added in 1.5.0.

| Field | Type | Notes |
|-------|------|-------|
| `poison.state` | string | `clear`, `poisoned` or `venomed`. |
| `poison.immunity` | string | `none`, `antipoison` or `antivenom`. Only non-`none` while `state` is `clear`. |
| `poison.raw` | int | The poison varp: `0` clear · `1`–`999999` poisoned · `≥ 1000000` venomed · `-38`–`-1` antipoison immunity · `< -38` antivenom immunity. |
| `antifire.antifire` | boolean | Antifire or extended antifire potion active (they share a varbit). |
| `antifire.superAntifire` | boolean | Super or extended super antifire potion active (they share a varbit). Dragonfire shields and other non-potion protection are not reflected. |
| `activePrayers` | string[] | RuneLite `Prayer` enum names (e.g. `PROTECT_FROM_MAGIC`, `RIGOUR`, `RP_ANNIHILATE`). `[]` means the prayers were read and none are on. Deadeye/Eagle Eye and Mystic Vigour/Mystic Might share a slot and are named by whichever is unlocked (the base prayer in LMS). |

## `location` (object)

| Field | Type | Notes |
|-------|------|-------|
| `loaded` | boolean | False when the world location isn't available (e.g. mid-load). |
| `worldX`,`worldY` | int | World tile coordinates. |
| `plane` | int | 0–3. |
| `regionId` | int | Region id. |
| `regionX`,`regionY` | int | Local coordinates within the region. |

## `animation` (object)

| Field | Type | Notes |
|-------|------|-------|
| `current` | int | Current animation id (`-1` = none). |
| `pose`,`idlePose` | int | Movement/idle pose animation ids. |
| `orientation`,`currentOrientation` | int | Facing direction (0–2047). |

## `combat` (object)

Event-driven (from hitsplats), not just sampled. A fight ends after 10s with no hit involving you.

| Field | Type | Notes |
|-------|------|-------|
| `inCombat` | boolean | True while a hit you dealt or took landed within the last 10s. |
| `target` | object \| absent | The actor you're interacting with (omitted when none). See below. |
| `durationMs` | long | Length of the current continuous fight. `0` when not in combat. |
| `damageDealt` | int | Sum of your hitsplats this fight. |
| `damageTaken` | int | Sum of hitsplats on you this fight. |

When `inCombat` is false, `target` is omitted and `durationMs`/`damageDealt`/`damageTaken` are `0`.

### `combat.target` (object)

| Field | Type | Notes |
|-------|------|-------|
| `type` | string | `"npc"` or `"player"`. |
| `id` | int | NPC id. **Omitted for player targets.** |
| `name` | string | NPC name. **Omitted for player targets.** |
| `combatLevel` | int | **Omitted for player targets.** |
| `healthPercent` | double | 0–100, from the target's health bar. Omitted when no bar is shown, or for players. |
| `healthPresent` | boolean | Whether a health bar was visible. **Omitted for player targets.** |

> **Player targets are deliberately redacted**: only `{"type":"player"}` is recorded — no name,
> level, or health — to avoid logging data about other players.
> Health is a **health-bar percentage, not exact HP** (the server doesn't send exact NPC HP).

---

## `skills` (object map)

Map of skill name → stat object. Excludes the OVERALL pseudo-skill; includes all real skills
(e.g. Sailing).

```json
"skills": { "Attack": { "level": 87, "boostedLevel": 87, "xp": 4347005 }, ... }
```

| Field | Type | Notes |
|-------|------|-------|
| `level` | int | Real (unboosted) level. |
| `boostedLevel` | int | Current boosted level. |
| `xp` | int | Experience. |

## `inventory` / `equipment` / `bank` (Container objects)

Same shape. Containers are only populated client-side once opened (notably the **bank**), so a
last-known-good copy is retained and served when the live container is unavailable.

| Field | Type | Notes |
|-------|------|-------|
| `loaded` | boolean | True if live or cached data is available; false if never seen this account. |
| `fromCache` | boolean | True when serving a retained copy rather than a live read. |
| `lastSeenTimestamp` | long | Epoch ms the data was last read live (`0` if never). |
| `value` | long | Total GE value of contents. |
| `itemCount` | int | Number of distinct item stacks. |
| `items` | array | List of item stacks (below). |

### item stack

| Field | Type | Notes |
|-------|------|-------|
| `slot` | int | Container slot index. |
| `id` | int | Item id. |
| `name` | string | Item name. |
| `quantity` | int | |
| `price` | long | Per-item GE price. |
| `value` | long | `price * quantity`. |
| `haPrice` | int | High-alchemy value per item (from the item definition). Added in 1.0.4. |
| `haValue` | long | `haPrice * quantity`. Added in 1.0.4. |

## `grandExchange` (object)

| Field | Type | Notes |
|-------|------|-------|
| `loaded` | boolean | Whether GE offer data was available. |
| `activeCount` | int | Number of non-empty offer slots. |
| `listedValueEstimate` | long | Σ `listedPrice * totalQuantity`. |
| `accountValueEstimate` | long | Estimated gp value held across offers (cash spent + market value of items owed). |
| `offers` | array | Active offers (below). |

### offer

| Field | Type | Notes |
|-------|------|-------|
| `slot` | int | GE slot (0–7). |
| `state` | string | RuneLite offer state name (e.g. `BUYING`, `SELLING`, `BOUGHT`). |
| `itemId` | int | |
| `itemName` | string | |
| `listedPrice` | long | Price per item the offer was listed at. |
| `marketPrice` | long | Current GE price. |
| `totalQuantity` | int | |
| `completedQuantity` | int | Bought/sold so far. |
| `remainingQuantity` | int | |
| `spent` | long | gp spent so far. |
| `listedValueEstimate` | long | `listedPrice * totalQuantity`. |
| `accountValueEstimate` | long | Per-offer contribution to the account value estimate. |

## `quests` (object)

| Field | Type | Notes |
|-------|------|-------|
| `notStarted`,`inProgress`,`finished`,`unknown` | int | Counts by state. |
| `total` | int | All quests. |
| `entries` | array | Per-quest entries. |

### quest entry

| Field | Type | Notes |
|-------|------|-------|
| `id` | string | RuneLite `Quest` enum name (stable id). |
| `name` | string | Display name. |
| `state` | string | `NOT_STARTED` \| `IN_PROGRESS` \| `FINISHED` \| `UNKNOWN`. |

## `achievementDiaries` (object)

| Field | Type | Notes |
|-------|------|-------|
| `completedTierCount` | int | Completed tiers across all regions. |
| `totalTierCount` | int | `regions * 4`. |
| `completionPercent` | double | 0–100, by claimed tiers. |
| `regions` | array | Per-region (below). |
| `tasksCompleted` | int | Completed tasks across all regions (1.5.1+). |
| `tasksTotal` | int | Total tasks across all regions: 492 (1.5.1+). |

### diary region

| Field | Type | Notes |
|-------|------|-------|
| `key` | string | Slug (e.g. `lumbridge_draynor`). |
| `name` | string | Display name. |
| `easy`,`medium`,`hard`,`elite` | object | Diary tier (below). |
| `completedTierCount` | int | 0–4, by claimed tiers. |
| `totalTierCount` | int | 4. |
| `allComplete` | boolean | All four tier rewards claimed. |
| `tasksCompleted` | int | Completed tasks in this region (1.5.1+). |
| `tasksTotal` | int | Tasks in this region (1.5.1+). |

### diary tier

| Field | Type | Notes |
|-------|------|-------|
| `complete` | boolean | The tier's reward has been **claimed**. |
| `value` | int | Raw reward varbit value. |
| `allTasksDone` | boolean | Every task in the tier is done, whether or not the reward is claimed yet (1.5.1+). |
| `tasksCompleted` | int | Completed tasks in the tier, from the game's count varbit (1.5.1+). |
| `tasksTotal` | int | Tasks in the tier. The client doesn't hold this, so it's the fixed count from the OSRS Wiki (1.5.1+). |
| `tasks` | array \| absent | `{ "name": string, "completed": bool }` per task (1.5.1+). `name` is a short label (e.g. `Steal Cake`), not the journal's full text. Omitted when the "Diary task list" config toggle is off; the counts above are always present. |

## `combatAchievements` (object)

| Field | Type | Notes |
|-------|------|-------|
| `completed` | int | Total completed tasks. |
| `total` | int | Total tasks. |
| `tiers` | array | Per-tier (Easy → Grandmaster). |

### CA tier

| Field | Type | Notes |
|-------|------|-------|
| `name` | string | `Easy`,`Medium`,`Hard`,`Elite`,`Master`,`Grandmaster`. |
| `completed` | int | Completed in this tier. |
| `total` | int | Tasks in this tier. |
| `tasks` | array \| absent | `{ "id": int, "name": string, "completed": bool }`. Omitted when the "Combat achievement task list" config toggle is off (1.0.2+); tier totals are always present. |

## `slayer` (object)

| Field | Type | Notes |
|-------|------|-------|
| `points` | int | Slayer reward points. |
| `tasksCompletedStreak` | int | Current streak. |
| `wildernessTasksCompleted` | int | |
| `currentTask` | object | Current assignment (below). |
| `unlocks` | object map | Reward-shop unlock name → varbit value (non-zero = purchased). |
| `taskExtensions` | object map | Extend-unlock name → varbit value. |
| `autoKill` | object map | Auto-kill toggle name → varbit value. |
| `blockLists` | object map | Per-master block lists (below). |
| `mortimer` | object | Mortimer-specific state (below). Added in 0.9.9. |

### `slayer.currentTask`

| Field | Type | Notes |
|-------|------|-------|
| `hasTask` | boolean | `taskId > 0 && amountRemaining > 0`. |
| `taskId` | int | |
| `name` | string \| null | Resolved from the SlayerTask DB table; null if unknown. |
| `amountRemaining` | int | |
| `initialAmount` | int | Originally assigned amount. |
| `areaId` | int | Konar slayer-area varp (0 = no area). |
| `areaName` | string \| null | Konar's required location, decoded from the SlayerArea DB table (the in-game slayer-helper name, e.g. `Taverley Dungeon`); null when `areaId` is 0 or unknown. |
| `assignedMasterId` | int | |
| `assignedMasterName` | string \| null | e.g. `Nieve`. |
| `bossId` | int | Boss-slayer-task id (0 if none). |
| `bossName` | string \| null | Boss name for a boss task, decoded via the SlayerTaskSublist → SlayerTask DB tables; null when `bossId` is 0 or unknown. |
| `modifier` | object \| null | The task's modifier; absent for every master except Mortimer. Same shape as `slayer.mortimer.taskChoices[].modifier`. Added in 0.9.9. |

### `slayer.blockLists` (map of master key → object)

Masters: `turael`, `mazchna`, `vannaka`, `chaeldar`, `konar`, `nieve`, `duradel`, `krystilia`, `mortimer`.

| Field | Type | Notes |
|-------|------|-------|
| `slots` | array | Block slots: `{ "slot": int, "blocked": bool, "taskId": int, "name": string\|null, "pointCost": int }`. Six slots (`slot` 1–6) for every master but `mortimer`, which has two. |
| `diarySlot` | object | The diary-granted block slot (`slot: 0`), same shape. **Absent for `mortimer`**, who has no diary slot — treat a missing key as "this master has none". |

`pointCost` is the slayer points a slot is bought for: `120` for Mortimer's two,
and `0` for every other master, whose slots are earned with quest points instead
(50 per slot). Nothing in the varbits reveals whether a Mortimer slot has
actually been purchased, so an unblocked slot is reported as empty either way.
Added in 0.9.9.

### `slayer.mortimer` (object)

Mortimer (added to the game 29 July 2026) does not fit the shape the other
masters share, so his state is exported separately. He keeps his own task
counter, offers a *choice* of assignments rather than one, and attaches a
modifier to each.

| Field | Type | Notes |
|-------|------|-------|
| `tasksCompleted` | int | His own streak — his tasks leave `tasksCompletedStreak` untouched. Also what gates his unlocks. |
| `modifiersRaw` | int | Unlocked-modifier varp, exported verbatim; the bit layout is undocumented, so it is passed through rather than decoded. |
| `rolledMasterId` | int | The master the pending choice was rolled against (0 = nothing rolled). |
| `taskChoices` | array | Always three entries, one per choice slot (below). The third only fills once he offers three. |
| `modifierUnlocks` | array | His progression ladder — each modifier and whether `tasksCompleted` has reached it (below). |

#### `slayer.mortimer.taskChoices[]`

| Field | Type | Notes |
|-------|------|-------|
| `choice` | int | 1–3. |
| `offered` | boolean | False for an empty choice slot — the third before it unlocks, or all three when no roll is pending. |
| `taskId` | int | |
| `name` | string \| null | Resolved from the SlayerTask DB table. |
| `bossId` | int | Boss-slayer-task id (0 if none). |
| `bossName` | string \| null | |
| `modifier` | object \| null | Null when the offer carries no modifier. |

#### `slayer.mortimer.modifierUnlocks[]`

Mortimer's modifiers are not all available from the start: each unlocks at a
number of tasks completed *for him*, so his offers improve as `tasksCompleted`
rises (and a third task choice opens up on the way). Thresholds are read from the
SlayerModifiers table's requirement column rather than hardcoded, so they follow
the game if Jagex retunes them.

| Field | Type | Notes |
|-------|------|-------|
| `id` | int | Matches `modifier.id` when this modifier is rolled on a task. |
| `name` | string \| null | e.g. `Task Quantity`. |
| `description` | string \| null | The in-game description. |
| `tasksRequired` | int | Tasks completed for Mortimer before it unlocks. |
| `unlocked` | boolean | `tasksCompleted >= tasksRequired`. |

The array is empty until the game's cache tables are available, the same as the
`name` lookups elsewhere in this schema — it fills on a later export.

#### `modifier`

| Field | Type | Notes |
|-------|------|-------|
| `id` | int | |
| `name` | string \| null | Resolved from the SlayerModifiers DB table, e.g. `Task Quantity`. |
| `value` | int | Raw magnitude; its unit depends on the modifier (points, extra kills, a percentage). |
| `negative` | boolean | True when the modifier is a penalty rather than a bonus — `value` alone does not say which. |

## `seedVault` / `lootingBag` (objects)

Same container shape as `bank` (loaded/fromCache/items with prices + high-alch).
Both only load client-side when opened (seed vault) or checked (looting bag),
and are retained last-known-good like the bank. Added in 1.2.0.

## `seedBox` / `tackleBox` / `forestryKit` / `huntsmansKit` (objects)

Same container shape and semantics — each loads when opened/checked and is
retained last-known-good. Behind the "Storage containers" toggle. Added in 1.3.0.

## `potionStorage` (object)

Same container shape and last-known-good semantics as `bank`; loads once the
bank is opened. Finished potions are one stack of the **1-dose** item with
`quantity` = stored doses and `price` = the **per-dose** price (the 4-dose GE
price ÷ 4, falling back to the next highest dose with a price, since 1-dose GE
prices are often off per dose); unfinished potions use the unf item with `quantity` =
count; stored vials are a `Vial` stack. Behind the "Potion storage" toggle.
Not included in `knownAccountValue` (like the other storage containers); add
`potionStorage.value` yourself if you want it counted. Added in 1.4.0.

## `bankTags` (object, integration)

Read from RuneLite's built-in **Bank Tags** plugin config. `available` is false
when the player has no tag tabs. Added in 1.1.0.

| Field | Type | Notes |
|-------|------|-------|
| `available` | boolean | |
| `tabs` | array | `{ "tag": string, "iconItemId": int, "itemIds": int[] }` per tag tab, in in-game tab order. |

## `inventorySetups` (object, integration)

Read from the **Inventory Setups** hub plugin's config (V3 storage). `available`
is false when no setups are saved. Added in 1.1.0.

| Field | Type | Notes |
|-------|------|-------|
| `available` | boolean | |
| `setups` | array | Per saved setup (below), in the plugin's own order. |

### Inventory setup

| Field | Type | Notes |
|-------|------|-------|
| `name` | string | |
| `notes` | string \| null | |
| `favorite` | boolean | |
| `iconItemId` | int | 0 = default icon. |
| `spellbook` | int | 0 standard, 1 ancient, 2 lunar, 3 arceuus, 4 none. |
| `inventory` | array | `{ "slot": int (0-27, row-major 4 wide), "id": int, "name": string, "quantity": int, "fuzzy": bool }` — empty slots omitted. |
| `equipment` | array | Same shape; `slot` is the RuneLite equipment slot id. |
| `runePouch`/`boltPouch`/`quiver` | array | Same shape; empty when not part of the setup. |
| `additionalItemIds` | int[] | The setup's "additional filtered items". |

## `hunterRumours` (object)

Hunter Rumour state. **The game exposes no var for this**, so it is read from the Hunter Rumours
plugin's saved config (`geel9/runelite-hunter-rumours`). If that plugin isn't installed or hasn't
tracked anything for the account, `available` is `false` and the other fields are omitted.

| Field | Type | Notes |
|-------|------|-------|
| `available` | boolean | False when no Hunter Rumours data exists for the account. |
| `backToBack` | string | Back-to-back mode state (e.g. `DISABLED`). |
| `activeHunter` | object | The currently-active master (below). |
| `currentRumour` | object | The active master's assigned rumour (below). |
| `caught` | int | Creatures caught toward the current rumour. |
| `finished` | boolean | Whether the current rumour is complete and ready to hand in. |
| `pity` | object | Pity progress for the current rumour (below). |
| `assignments` | array | One entry per master (below). |

### hunter ref (`activeHunter`, `assignments[].hunter`)

| Field | Type | Notes |
|-------|------|-------|
| `npcId` | int | Master NPC id (13121–13126). |
| `name` | string | e.g. `Aco`. |
| `tier` | string | `NOVICE` \| `ADEPT` \| `EXPERT` \| `MASTER`. |

### rumour ref (`currentRumour`, `assignments[].rumour`)

| Field | Type | Notes |
|-------|------|-------|
| `key` | string | Stored enum key, e.g. `ORANGE_SALAMANDER`. |
| `name` | string | Creature display name. |
| `trap` | object | `{ "name": string, "pityThreshold": int, "pityThresholdWithOutfit": int }`. |

### `hunterRumours.pity`

| Field | Type | Notes |
|-------|------|-------|
| `threshold` | int | Catches that guarantee completion (no outfit). |
| `thresholdWithOutfit` | int | With the full hunter outfit equipped. |
| `catchesUntilPity` | int | `max(0, threshold - caught)` — upper bound; the outfit lowers it. |

> Pity is **not** an exact "catches remaining" — the real requirement is randomised per assignment.
> `threshold`/`thresholdWithOutfit` are the guaranteed-by bounds; treat `catchesUntilPity` as a ceiling.

### assignment (`assignments[]`)

| Field | Type | Notes |
|-------|------|-------|
| `hunter` | object | Hunter ref. |
| `rumour` | object \| null | Rumour ref, or null if not yet discovered for this master. |
| `known` | boolean | Whether this master's rumour has been discovered. |
| `active` | boolean | Whether this is the currently-active master. |

---

## `giantsFoundry` (object)

Giants' Foundry reward-shop state, read from client vars. Behind the "Giants' Foundry" toggle.
Added in 1.6.0.

| Field | Type | Notes |
|-------|------|-------|
| `reputation` | int | Foundry Reputation balance (Kovac's shop currency). |
| `mouldsUnlocked` | int | Purchasable moulds unlocked, 0–15. |
| `mouldsTotal` | int | 15. The 18 free moulds (6 per part) aren't listed. |
| `moulds` | array | All 15 purchasable moulds, locked ones included: `{ "name": string, "type": "forte" \| "blade" \| "tip", "unlocked": bool }`. |

Not exported: the sword in progress (temperature changes constantly) and the Smiths' Uniform,
double ammo mould and colossal blade, which are items and show up in the item containers.

---

## `sailingIslands` (object)

Sailing island progress, read from client vars. Behind the "Sailing islands" toggle.
Added in 1.7.0.

| Field | Type | Notes |
|-------|------|-------|
| `amenitiesBuilt` | int | Island amenities built, 0 to 29. |
| `amenitiesTotal` | int | 29. |
| `amenities` | array | All 29 amenities, unbuilt ones included: `{ "island": string, "name": string, "built": bool }`. `name` is unique per island (Deepfin Point has `Bank chest 1` and `Bank chest 2`). |
| `schematicsLearned` | int | Lost schematics learned, 0 to 12. |
| `schematicsTotal` | int | 12. |
| `schematics` | array | All 12 lost schematics, see below. |

Each entry in `schematics`:

| Field | Type | Notes |
|-------|------|-------|
| `name` | string | Schematic name without the "schematic" suffix, e.g. `Gale catcher`. |
| `learned` | boolean | Whether the schematic is learned. |
| `lockboxIsland` | string \| absent | Island with the lockbox that holds it. Absent for `Ballistic attractor` and `Bosun's workbench`, which come from NPCs. |
| `lockboxOpened` | boolean \| absent | Whether that lockbox has been opened. Absent for the same two. |

Not exported: small keys and medallion fragments, which are items and show up in the item containers.

## Notes for consumers

- **Absent = no data.** A missing section key means it's toggled off (or, for `combat.target`, not
  applicable). Don't distinguish absent from null.
- **`fromCache` matters for bank/inventory/equipment.** If `fromCache` is true, the data is as of
  `lastSeenTimestamp`, not "now".
- **Health is a percentage, not exact HP.**
- **Player combat targets carry no identifying data** by design.
