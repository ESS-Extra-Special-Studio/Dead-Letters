Copy these folders into config/deadletters/stories/ then restart or run /reload.

Each story folder contains:
- story.json
- part_N.txt OR part_N.json (part_1 required, no gaps)

story.json fields:
- id (required): unique story id, e.g. "my_story"
- name (optional): display name shown in UI
- max_order (optional): max expected part number
- weight (optional): story weight for loot selection
- texture_slot (optional, 1..6): choose one of the built-in provided parchment variants (T01..T06)
- page_texture (optional): full ResourceLocation to a GUI page texture PNG for this story, e.g.
  "my_pack:textures/item/story_pages/my_story_page.png"
- page_texture_lined (optional, true/false): set true if your custom page_texture uses lined-paper
  geometry (red margin + fixed horizontal rules) so text alignment uses lined metrics
- dimensions (optional list): only drop in these dimensions; ids or * wildcards,
  e.g. ["minecraft:the_nether", "ad_astra:*"]
- biomes (optional list): biome ids, * wildcards, or #tags at the chest,
  e.g. ["#minecraft:is_nether", "minecraft:soul_sand_valley"]
- loot_tables (optional list): chest loot table ids; * wildcards ok, e.g. "minecraft:chests/bastion_*"
  (with Lootr + Lootr Liaison, the table id is stamped on the chest at finalize; Lootr info is a fallback)
- required_stories (optional list): other story ids that must be fully read first
- required_stages (optional list): GameStages / AStages stage names (soft); if set and neither
  mod is loaded, this story will not drop (fail closed)

Omit any filter list (or use []) for unrestricted. Same filter keys may appear on part_N.json;
a present key on a note overrides the story for that field only.

Texture behavior summary:
- If page_texture is set and exists in loaded resources, Dead Letters uses it.
- Otherwise it uses built-in dead_letters story pages by slot.
- If texture_slot is set, that slot is used.
- If texture_slot is NOT set, slot is derived from a stable hash of story id (does not shift when
  other stories are added/removed).

Using your own textures:
- Place your texture in a resource pack or mod assets (not in config folder).
- Example path in pack: assets/my_pack/textures/item/story_pages/my_story_page.png
- Then set page_texture to: "my_pack:textures/item/story_pages/my_story_page.png"

Part file formats:
- part_N.txt: first line = title, remaining non-empty lines = body
- part_N.json:
  {
    "id": "my_story_01",      // optional, defaults to storyId_order
    "title": "Part title",    // optional
    "weight": 1,              // optional
    "body": ["line 1", "line 2"],
    "dimensions": ["minecraft:the_end"]   // optional note-level override
  }
