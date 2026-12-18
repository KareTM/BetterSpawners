"""Build docs/index.html from the BetterSpawners recipe definitions."""
from html import escape
import json
from pathlib import Path

PROJECT = Path(__file__).resolve().parents[1]
DOCS = PROJECT / "docs"
RECIPES = PROJECT / "src/main/resources/recipes.json"
ICONS = {"IRON_BARS": "shard", "SPAWNER_SHARD": "shard", "REPLICA_SHARD": "shard"}
DESCRIPTIONS = {
    "fakeShard": "Replica Shards fill spare slots when you craft a spawner. Only Spawner Shards count toward its level.",
    "locator": "Right-click with the locator to point it at the nearest spawner within 200 blocks, at Y=64 or lower. It can find both natural and placed spawners. If it finds none, you hear a splash and the target resets to world spawn. Wait 30 seconds before trying again.",
    "altar": "Place the altar where you can bring mobs within 15 blocks of it. Add a Dragon Egg or a Replica Egg on top before marking mobs.",
    "fakeEgg": "Use a Replica Egg if you do not have a Dragon Egg. Both eggs work on the altar. With a Mob Matrix installed, a Dragon Egg takes fewer kills.",
    "basicMatrix": "An altar with this matrix needs 40 kills with a Replica Egg, or 20 with a Dragon Egg.",
    "advancedMatrix": "An altar with this matrix needs 15 kills with a Replica Egg, or 5 with a Dragon Egg.",
    "masterMatrix": "An altar with this matrix needs 5 kills with a Replica Egg, or just 1 with a Dragon Egg.",
}


def icon_for(material):
    return ICONS.get(material, material.lower().replace("_", "-"))


def name_for(material):
    return material.replace("_", " ").title()


def sprite(icon):
    asset = DOCS / "assets" / f"{icon}.png"
    if not asset.is_file():
        raise ValueError(f"Missing illustration for {icon}")
    return f'<img class="sprite" src="./assets/{icon}.png" width="48" height="48" alt="">'


def write_page(body):
    page = f"""<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="theme-color" content="#16131d">
  <title>BetterSpawners · Kare’s Plugin Guides</title>
  <link rel="stylesheet" href="./assets/guide.css">
  <link rel="icon" href="./assets/spawner.png" type="image/png">
  <script defer src="./assets/spawner.js"></script>
</head>
<body>
  <a class="skip" href="#main">Skip to content</a>
  <header class="site-header"><div class="shell header-inner">
    <a class="brand" href="#main">BetterSpawners Guide</a>
  </div></header>
  <main class="shell" id="main">
    {body}  </main>
  <footer class="shell">Unofficial Minecraft plugin guides. No affiliation with Mojang or Microsoft.
    Textures from <a href="https://mcasset.cloud/26.3/assets/minecraft">Minecraft 26.3 via MC Assets</a>.</footer>
</body>
</html>
"""
    (DOCS / "index.html").write_text(page, encoding="utf-8")


def heading(title, description, icon, command=None, links=""):
    command_markup = f'<code class="command">{command}</code>' if command else ""
    return f"""<section class="hero">
      <div>{command_markup}<h1>{title}</h1><p>{description}</p>{links}</div>
      <div class="hero-art">{sprite(icon)}</div>
    </section>"""


def section_links(*sections):
    return '<nav class="section-links" aria-label="On this page">' + "".join(
        f'<a href="#{anchor}">{label}</a>' for anchor, label in sections
    ) + "</nav>"


def tile(material, animated=False):
    if not material:
        return '<span class="slot empty" aria-label="Empty slot" role="img"></span>'
    name = name_for(material)
    slot_data = f' data-shard data-kind="{"real" if material == "SPAWNER_SHARD" else "replica"}"' if animated else ""
    marker = '<span class="slot-marker" aria-hidden="true">' + (
        "S" if material == "SPAWNER_SHARD" else "R"
    ) + "</span>" if animated else ""
    return f'<span class="slot" role="img" aria-label="{name}" title="{name}"{slot_data}>{sprite(icon_for(material))}{marker}</span>'


def crafting_panel(recipe, animated=False):
    shape = "".join(recipe["shape"])
    if len(shape) != 9:
        raise ValueError(f'Expected a 3×3 recipe for {recipe["id"]}')
    ingredients = recipe["ingredients"]
    if animated:
        count = sum(symbol != " " for symbol in shape)
        minimum = recipe["minimumRealShards"]
        materials = iter(["SPAWNER_SHARD"] * minimum + ["REPLICA_SHARD"] * (count - minimum))
        grid = "".join(tile(next(materials), True) if ch != " " else tile(None) for ch in shape)
        label = f'<span data-level>Level {minimum} spawner</span>'
    else:
        grid = "".join(tile(ingredients[ch]) if ch != " " else tile(None) for ch in shape)
        label = f'<span>{escape(recipe["name"])}</span>'
    return f"""<div class="craft">
      <div class="grid" role="group" aria-label="3 by 3 crafting grid">{grid}</div>
      <span class="craft-arrow" aria-hidden="true">→</span>
      <div class="result"><div class="slot output">{sprite(recipe["icon"])}</div>{label}</div>
    </div>"""


def recipe_card(recipe, notes):
    shape = "".join(recipe["shape"])
    items = "".join(
        f'<li>{sprite(icon_for(material))}{shape.count(ch)} × {name_for(material)}</li>'
        for ch, material in recipe["ingredients"].items()
    )
    return f"""<article class="recipe" id="{recipe["id"]}">
      <h3>{escape(recipe["name"])}</h3>
      {crafting_panel(recipe)}
      <ul class="ingredients" aria-label="Ingredients">{items}</ul><p>{notes}</p>
    </article>"""


def shard_count(real, replica):
    real_name = "Spawner Shard" if real == 1 else "Spawner Shards"
    replica_name = "Replica Shard" if replica == 1 else "Replica Shards"
    return f"{real} {real_name} + {replica} {replica_name}"


def betterspawners(recipes):
    by_id = {recipe["id"]: recipe for recipe in recipes}
    spawner = by_id["spawner"]
    minimum = spawner["minimumRealShards"]
    maximum = sum(symbol != " " for symbol in "".join(spawner["shape"]))
    levels = "".join(f"<option>{level}</option>" for level in range(minimum, maximum + 1))
    links = section_links(("spawner", "Craft a spawner"), ("levels", "Compare levels"), ("recipes", "Recipe library"),
                          ("spawn-eggs", "Make spawn eggs"))
    intro = heading("BetterSpawners", "Build and upgrade your own spawners. Make spawn eggs at an altar to choose which mobs they spawn.", "spawner",
                    "/betterspawners", links)
    cards = "".join(recipe_card(by_id[key], DESCRIPTIONS[key]) for key in
                    ("fakeShard", "locator", "altar", "fakeEgg", "basicMatrix", "advancedMatrix", "masterMatrix"))
    body = f"""{intro}
    <section class="feature" id="spawner" aria-labelledby="spawner-title">
      <div class="feature-copy">
        <h2 id="spawner-title">Craft an empty spawner</h2>
        <p>Break a naturally generated spawner to get a <strong>Spawner Shard</strong>. Craft <a href="#fakeShard">Replica Shards</a> to fill any gaps in the recipe.</p>
        <p>Use at least one Spawner Shard and fill all {maximum} outer slots, leaving the center empty. The number of Spawner Shards determines the level. Replica Shards fill slots without raising the level.</p>
        <p>Higher levels spawn more mobs at a time, shorten spawn delays, and increase the activation range. Players activate level 1 spawners within 8 blocks and level {maximum} spawners within 32 blocks.</p>
        <ul class="legend">
          <li><b class="real">S</b> Spawner Shard</li>
          <li><b class="replica">R</b> Replica Shard</li>
        </ul>
        <p class="note">Both shards look like iron bars in Minecraft. Hover over the item in your inventory to read its name.</p>
      </div>
      <div class="recipe animated" data-cycle data-minimum="{minimum}">
        <div class="example-header">
          <h3>Empty Spawner</h3>
          <div class="timer" data-timer aria-hidden="true" hidden><span data-seconds></span></div>
        </div>
        {crafting_panel(spawner, animated=True)}
        <p class="recipe-count" data-count>{shard_count(minimum, maximum - minimum)}</p>
        <div class="controls" data-controls hidden>
          <label>Spawner level <select data-select>{levels}</select></label>
          <button type="button" data-toggle>Pause</button>
        </div>
        <span class="screen-reader-only" data-status role="status"></span>
      </div>
    </section>
    <section id="levels">
      <h2>Compare spawner levels</h2>
      <p class="section-intro">The delay columns show the minimum and maximum settings in server ticks. At 20 ticks per second, 100 ticks is about 5 seconds. The spawner needs a player within its activation range and stops spawning while too many matching mobs are nearby.</p>
      <table class="comparison">
        <thead><tr><th scope="col">Level</th><th scope="col">Range</th><th scope="col">Delay <span class="unit">(ticks)</span></th><th scope="col">Attempts per cycle</th><th scope="col">Nearby mob limit</th></tr></thead>
        <tbody>
          <tr><th scope="row">1</th><td>8 blocks</td><td>400–1,600</td><td>1</td><td>1</td></tr>
          <tr><th scope="row">2</th><td>14 blocks</td><td>325–1,300</td><td>2</td><td>2</td></tr>
          <tr><th scope="row">3</th><td>17 blocks</td><td>287–1,150</td><td>3</td><td>4</td></tr>
          <tr><th scope="row">4</th><td>20 blocks</td><td>250–1,000</td><td>4</td><td>6</td></tr>
          <tr><th scope="row">5</th><td>23 blocks</td><td>212–850</td><td>5</td><td>8</td></tr>
          <tr><th scope="row">6</th><td>26 blocks</td><td>175–700</td><td>6</td><td>10</td></tr>
          <tr><th scope="row">7</th><td>29 blocks</td><td>137–550</td><td>7</td><td>13</td></tr>
          <tr><th scope="row">8</th><td>32 blocks</td><td>100–400</td><td>8</td><td>16</td></tr>
        </tbody>
      </table>
      <details><summary>Can I upgrade a spawner I already placed?</summary>
        <p>Breaking a crafted spawner returns one Spawner Shard per level. A level 4 spawner returns four shards. Craft it again with more Spawner Shards and fewer Replica Shards to raise its level. The new spawner is empty, so bring a spawn egg to set its mob again.</p>
      </details>
      <details><summary>Why is my spawner idle?</summary>
        <p>Set its mob with a spawn egg, get within range, and give it room to spawn. If matching mobs are collecting beside the spawner, move or clear them so it can start spawning again. A spawn attempt can still fail if the mob’s normal spawn conditions are unmet.</p>
      </details>
    </section>
    <section id="recipes"><h2>Recipe library</h2><div class="recipe-library">{cards}</div></section>
    <section id="spawn-eggs"><h2>Make a spawn egg</h2>
      <div class="walkthrough">
        <article><h3>Set up the altar</h3><p>Place a Dragon Egg or Replica Egg on top of an Egg Creation Altar. Either egg takes 100 kills by default. To lower that number, hold a Mob Matrix and right-click the altar. Each altar accepts one matrix.</p></article>
        <article><h3>Mark mobs and track your kills</h3><p>With an empty hand, right-click the altar to mark eligible mobs within 15 blocks. The first marked mob you kill sets the type the altar tracks. Keep the altar and egg in place and mark another batch whenever more mobs arrive. Every marked kill of the tracked type adds to the same total. Sneak and right-click the altar to check your progress.</p></article>
        <article><h3>Use the spawn egg</h3><p>The last mob drops the spawn egg when you reach the kill target. Right-click the empty spawner with that egg to set its mob. A Blaze Spawn Egg only works on spawners in the Nether.</p></article>
      </div>
      <p class="section-intro">For example, with a Basic Mob Matrix and a Replica Egg, you can mark and kill four batches of 10 zombies. The same altar counts all 40 kills, and the 40th marked zombie drops the Zombie Spawn Egg.</p>
      <h3 class="subheading">Kills needed for one spawn egg</h3>
      <table class="comparison">
        <thead><tr><th scope="col">Installed matrix</th><th scope="col">Replica Egg</th><th scope="col">Dragon Egg</th></tr></thead>
        <tbody>
          <tr><th scope="row">None</th><td>100</td><td>100</td></tr>
          <tr><th scope="row"><a href="#basicMatrix">Basic</a></th><td>40</td><td>20</td></tr>
          <tr><th scope="row"><a href="#advancedMatrix">Advanced</a></th><td>15</td><td>5</td></tr>
          <tr><th scope="row"><a href="#masterMatrix">Master</a></th><td>5</td><td>1</td></tr>
        </tbody>
      </table>
      <details><summary>How do I switch which mob I’m collecting?</summary>
        <p>When the final kill drops the spawn egg, the altar resets its counter and can track a new mob for the next egg. Break the altar only if you want to abandon your current progress and start over early. Breaking it clears the counter and returns any installed matrix.</p>
      </details>
      <details><summary>Which mobs can the altar mark?</summary>
        <ul class="mob-list">
          <li>Blaze</li>
          <li>Cave Spider</li>
          <li>Chicken</li>
          <li>Cow</li>
          <li>Creeper</li>
          <li>Drowned</li>
          <li>Ghast</li>
          <li>Glow Squid</li>
          <li>Husk</li>
          <li>Magma Cube</li>
          <li>Pig</li>
          <li>Rabbit</li>
          <li>Sheep</li>
          <li>Skeleton</li>
          <li>Snow Golem</li>
          <li>Spider</li>
          <li>Squid</li>
          <li>Stray</li>
          <li>Warden</li>
          <li>Zombie</li>
        </ul>
      </details>
    </section>"""
    write_page(body + "\n")



if __name__ == "__main__":
    betterspawners(json.loads(RECIPES.read_text(encoding="utf-8")))
