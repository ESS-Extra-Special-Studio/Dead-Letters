Dead Letters 1.1.1
Added:
Optional story/note placement filters: dimensions, biomes, loot_tables (with * wildcards), required_stories, required_stages (soft GameStages/AStages).
Dimension and biome filters accept * wildcards the same way loot_tables do (e.g. ad_astra:*).
Debug `/deadletters debug stories` lists each story's dimension filter and the player's current dimension.
Fixed:
Integrated singleplayer no longer strips placement filters when the story registry syncs to the client (dimension/biome/loot filters work again for loot rolls).
First Lootr chest guarantee is only consumed when a filter-eligible part-1 note actually drops.

Dead Letters 1.1.0
Changed:
Compatible with AzureLib 3.2.0; azurelib dependency range widened to [3.1.8,3.3).

## Dead Letters 1.0.6

### Changed
- Requires Lootr Liaison 1.3.0. The dependency id is now `lootr_liaison`.

## 1.0.5

Fixed:
Dedicated servers sync story/note definitions to clients so letters show story name + part instead of plain "Dead Letter", and right-click reading works.
Custom stories under config/deadletters/stories accept jar/datapack layout (notes/part_n.json) as well as flat part_n.txt|json.
Player story progress, notebook archive, and chest-inject flags now survive death/respawn.
Placed letters drop as items when their support is broken (or the block is otherwise removed), not only when a player breaks them by hand.
First Lootr chest guarantee counts toward maxNotesPerChest so it no longer stacks an extra note on top of the normal inject.
Custom story overrides remove prior datapack notes for that story id; part order always follows the part_N filename.
Changed:
Placing letters or the scrapbook requires sneak + right-click by default (placement.notesRequireSneak / placement.scrapbookRequireSneak); plain right-click opens/reads.
Common config comments regrouped like RadioTowers (section banners, start-here loot options, clearer placement/custom-story help); key paths unchanged.

# Changelog

All notable changes to Dead Letters will be documented in this file.

## 1.0.4

- Requires **Extra Special Core 2.0.0+** (range `[2.0.0,3.0)`). Compatible with ESC **2.0.1**.
- Rebuild for the ESC 2.x pack rollout (previous CurseForge builds still declared `<2.0` and failed to load beside ESC 2.0.1).

## 1.0.3

- **ESS domain swap** â€” Java packages moved from `uk.creatopia.unboundâ€¦` to `uk.co.extraspecialstudioâ€¦`.

## 1.0.2

Update by: Extra_Special_K

Changed:

-Note reader and scrapbook screens migrated to EscScreen anchor layout.
-Title bar, scroll regions, and footer buttons use ESC panel reserves and resize cleanly at any GUI scale.
-Requires ExtraSpecialCore 1.2.0+, range [1.0.0,2.0).

Fixed:

-Scrapbook now paginates multi-page story parts the same way as the note reader â€” all pages of a part are shown when cycling, not just the first page.

## 1.0.1

Update by: Extra_Special_K

Changed:

-Integrated ExtraSpecialCore (ESC) as a required dependency for shared UI building blocks.
-Updated note reader screen integration to use ESC panel/button helpers so UI behavior and styling stay aligned with the rest of the mod suite.
-Release/version bump for ESC-compatible pack testing.

