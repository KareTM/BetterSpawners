"use strict";

const recipe = document.querySelector("[data-cycle]");
const shards = [...recipe.querySelectorAll("[data-shard]")];
const levelText = recipe.querySelector("[data-level]");
const count = recipe.querySelector("[data-count]");
const controls = recipe.querySelector("[data-controls]");
const select = recipe.querySelector("[data-select]");
const toggle = recipe.querySelector("[data-toggle]");
const timer = recipe.querySelector("[data-timer]");
const seconds = recipe.querySelector("[data-seconds]");
const status = recipe.querySelector("[data-status]");
const reducedMotion = matchMedia("(prefers-reduced-motion: reduce)");
const minimum = Number(recipe.dataset.minimum);
const duration = 8000;
let level = minimum;
let remaining = duration;
let running = !reducedMotion.matches;
let frame = 0;
let previousTime = null;

function renderLevel(announce = false) {
  shards.forEach((slot, index) => {
    const real = index < level;
    const name = real ? "Spawner Shard" : "Replica Shard";
    slot.dataset.kind = real ? "real" : "replica";
    slot.setAttribute("aria-label", name);
    slot.title = name;
    slot.querySelector(".slot-marker").textContent = real ? "S" : "R";
  });
  const replica = shards.length - level;
  const realName = level === 1 ? "Spawner Shard" : "Spawner Shards";
  const replicaName = replica === 1 ? "Replica Shard" : "Replica Shards";
  const result = `Level ${level} spawner`;
  const totals = `${level} ${realName} + ${replica} ${replicaName}`;
  levelText.textContent = result;
  count.textContent = totals;
  select.value = String(level);
  if (announce) {
    status.textContent = `${result}. ${totals}.`;
  }
}

function renderTimer() {
  timer.style.setProperty("--progress", `${remaining / duration * 100}%`);
  seconds.textContent = String(Math.ceil(remaining / 1000));
}

function tick(timestamp) {
  if (previousTime !== null) {
    remaining -= timestamp - previousTime;
  }
  previousTime = timestamp;
  if (remaining <= 0) {
    remaining = duration;
    level = level < shards.length ? level + 1 : minimum;
    renderLevel();
  }
  renderTimer();
  frame = requestAnimationFrame(tick);
}

function syncPlayback() {
  cancelAnimationFrame(frame);
  previousTime = null;
  toggle.textContent = running ? "Pause" : "Play";
  if (running && !document.hidden) {
    frame = requestAnimationFrame(tick);
  }
  renderTimer();
}

toggle.addEventListener("click", () => {
  running = !running;
  syncPlayback();
});

select.addEventListener("change", () => {
  level = Number(select.value);
  remaining = duration;
  renderLevel(true);
  syncPlayback();
});

document.addEventListener("visibilitychange", syncPlayback);
reducedMotion.addEventListener("change", (event) => {
  if (event.matches) {
    running = false;
    syncPlayback();
  }
});

timer.hidden = false;
controls.hidden = false;
renderLevel();
syncPlayback();
