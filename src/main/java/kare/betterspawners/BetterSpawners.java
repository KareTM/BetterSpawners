package kare.betterspawners;

import com.jeff_media.customblockdata.CustomBlockData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.data.type.RespawnAnchor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import java.net.URI;

public final class BetterSpawners extends JavaPlugin implements Listener {
    private String guideUrl;
    static BetterSpawners instance;
    public final NamespacedKey trueShard = new NamespacedKey(this, "TrueShard");
    public final NamespacedKey fakeShard = new NamespacedKey(this, "FakeShard");
    public final NamespacedKey fakeEgg = new NamespacedKey(this, "FakeEgg");
    public final NamespacedKey altar = new NamespacedKey(this, "Altar");
    public final NamespacedKey spawner = new NamespacedKey(this, "Spawner");
    public final NamespacedKey locator = new NamespacedKey(this, "Locator");
    public final NamespacedKey basicMatrix = new NamespacedKey(this, "BasicMatrix");
    public final NamespacedKey advancedMatrix = new NamespacedKey(this, "AdvancedMatrix");
    public final NamespacedKey masterMatrix = new NamespacedKey(this, "MasterMatrix");
    public final NamespacedKey spawnerPower = new NamespacedKey(this, "SpawnerPower");
    public final NamespacedKey altarLocation = new NamespacedKey(this, "AltarLocation");
    public final NamespacedKey installedMatrix = new NamespacedKey(this, "InstalledMatrix");
    // TODO: Store the tracked mob and kill count on the installed Mob Matrix ItemStack.
    // Preserve progress when the matrix is recovered and reinstalled after moving the altar.
    public final NamespacedKey trackedMob = new NamespacedKey(this, "TrackedMob");
    public final NamespacedKey trackedKills = new NamespacedKey(this, "TrackedKills");

    public static BetterSpawners getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        guideUrl = readGuideUrl();
        instance = this;
        CraftingHelper.registerAll();
        MobHelper.setAllowed();
        MobHelper.setEggs();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(new SpawnerLocator(), this);
        getCommand("betterspawners").setExecutor(this);
    }

    private String readGuideUrl() {
        String value = getConfig().getString("guide-url", "").trim();
        if (value.isEmpty()) {
            return null;
        }
        try {
            URI uri = URI.create(value);
            if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null) {
                return uri.toASCIIString();
            }
        } catch (IllegalArgumentException ignored) {
            // Report the invalid configuration below.
        }
        getLogger().warning("guide-url must be a valid HTTPS URL. Using the in-game book.");
        return null;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command."));
            return true;
        }

        if (guideUrl != null && args.length == 0) {
            Component bookLink = Component.text("[Open the in-game book]", NamedTextColor.AQUA)
                    .decorate(TextDecoration.UNDERLINED)
                    .clickEvent(ClickEvent.runCommand("/betterspawners book"));
            Component webLink = Component.text("[Open the illustrated guide]", NamedTextColor.GREEN)
                    .decorate(TextDecoration.UNDERLINED)
                    .clickEvent(ClickEvent.openUrl(guideUrl));
            player.sendMessage(Component.empty().append(bookLink, Component.text("  ·  ", NamedTextColor.GRAY), webLink));
            return true;
        }
        player.openBook(HelpBookGenerator.genHelpBook());
        return true;
    }

    @Override
    public void onDisable() {

    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        var player = e.getPlayer();
        player.discoverRecipe(fakeShard);
        //player.discoverRecipe(spawner);
        player.discoverRecipe(fakeEgg);
        player.discoverRecipe(altar);
        player.discoverRecipe(basicMatrix);
        player.discoverRecipe(advancedMatrix);
        player.discoverRecipe(masterMatrix);
        player.discoverRecipe(locator);
    }


    int defMinSpawn = 400;
    int defMaxSpawn = 1600;
    int defCount = 1;
    int defRange = 8;
    int fullMinSpawn = 100;
    int fullMaxSpawn = 400;
    int fullCount = 8;
    int fullRange = 32;

    @EventHandler
    public void onPlaceBlock(BlockPlaceEvent e) {
        var item = e.getItemInHand();

        if (ItemHelper.isShard(item)) {
            e.setCancelled(true);
        }

        if (item.getType() == Material.SPAWNER) {
            placeSpawner(e, item);
        } else if (item.getType() == Material.RESPAWN_ANCHOR && ItemHelper.isAltar(item)) {
            var bd = new CustomBlockData(e.getBlockPlaced(), this);
            bd.set(altar, PersistentDataType.BOOLEAN, true);
        } else if (ItemHelper.isFakeEgg(item)) {
            var under = e.getBlockPlaced().getWorld().getBlockAt(e.getBlockPlaced().getLocation().add(0, -1, 0));
            var bd = new CustomBlockData(under, this);
            boolean isAltar = bd.getOrDefault(altar, PersistentDataType.BOOLEAN, false);

            if (!isAltar) {
                e.setCancelled(true);
            } else {
                var nbd = new CustomBlockData(e.getBlockPlaced(), this);
                nbd.set(fakeEgg, PersistentDataType.BOOLEAN, true);
            }
        }
    }

    private void placeSpawner(BlockPlaceEvent e, ItemStack item) {
        var dc = item.getItemMeta().getPersistentDataContainer();
        int power = dc.getOrDefault(spawnerPower, PersistentDataType.INTEGER, -1);

        if (power != -1) {
            var spawnBlock = (CreatureSpawner) e.getBlockPlaced().getState();

            spawnBlock.getPersistentDataContainer().set(spawnerPower, PersistentDataType.INTEGER, power);

            var interpVal = power / 8f;
            if (power == 1)
                interpVal = 0f;

            spawnBlock.setDelay(-1);
            spawnBlock.setMinSpawnDelay(MathHelper.lerp(interpVal, defMinSpawn, fullMinSpawn));
            spawnBlock.setMaxSpawnDelay(MathHelper.lerp(interpVal, defMaxSpawn, fullMaxSpawn));
            spawnBlock.setSpawnCount(MathHelper.lerp(interpVal, defCount, fullCount));
            spawnBlock.setRequiredPlayerRange(MathHelper.lerp(interpVal, defRange, fullRange));
            spawnBlock.setMaxNearbyEntities((int)Math.floor(Math.pow(power, 4f/3)));
            spawnBlock.update();
        }
    }

    @EventHandler
    public void onRemoveBlock(BlockBreakEvent e) {
        var block = e.getBlock();
        if (block.getType() == Material.SPAWNER) {
            removeSpawner(e, block);
        }
        if (block.getType() == Material.RESPAWN_ANCHOR) {
            removeAltar(e, block);
        }
    }

    private void removeAltar(BlockBreakEvent e, org.bukkit.block.Block block) {
        var bd = new CustomBlockData(block, this);
        boolean isAltar = bd.getOrDefault(altar, PersistentDataType.BOOLEAN, false);

        if (isAltar) {
            e.setDropItems(false);
            block.getWorld().dropItemNaturally(block.getLocation(), ItemHelper.generateAltar());

            var above = block.getWorld().getBlockAt(block.getLocation().add(0, 1, 0));
            var nbd = new CustomBlockData(above, this);
            boolean isFakeEgg = nbd.getOrDefault(fakeEgg, PersistentDataType.BOOLEAN, false);

            if (isFakeEgg) {
                above.setType(Material.AIR);
                above.getWorld().dropItemNaturally(above.getLocation(), ItemHelper.generateFakeEgg());
            }

            bd.remove(altar);
            bd.remove(trackedKills);
            bd.remove(trackedMob);

            if (bd.has(installedMatrix)) {
                var matrix = bd.get(installedMatrix, PersistentDataType.INTEGER);
                assert matrix != null;
                switch (matrix) {
                    case 1:
                        block.getWorld().dropItemNaturally(block.getLocation(), ItemHelper.generateBasicMatrix());
                        break;
                    case 2:
                        block.getWorld().dropItemNaturally(block.getLocation(), ItemHelper.generateAdvancedMatrix());
                        break;
                    case 3:
                        block.getWorld().dropItemNaturally(block.getLocation(), ItemHelper.generateMasterMatrix());
                        break;
                    default:
                        break;
                }
                bd.remove(installedMatrix);
            }
        }
    }

    private void removeSpawner(BlockBreakEvent e, org.bukkit.block.Block block) {
        var spawnBlock = (CreatureSpawner) e.getBlock().getState();
        int power = spawnBlock.getPersistentDataContainer().getOrDefault(spawnerPower, PersistentDataType.INTEGER, -1);
        var drop = ItemHelper.generateSpawnerShard();
        if (power != -1) {
            drop.setAmount(power);
        }
        block.getWorld().dropItemNaturally(block.getLocation(), drop);
    }

    @EventHandler
    public void onCraftItem(PrepareItemCraftEvent e) {
        var recipe = e.getRecipe();
        if (recipe != null && ItemHelper.isSpawner(recipe.getResult())) {
            var inv = e.getInventory();
            var trueShards = CraftingHelper.countTrueShards(inv.getMatrix());

            if (!CraftingHelper.isValidSpawner(inv.getMatrix()) || trueShards < CraftingHelper.minimumRealShards()) {
                inv.setResult(new ItemStack(Material.AIR));
                return;
            }
            inv.setResult(ItemHelper.generateSpawner(trueShards));
        }
    }

    @EventHandler
    public void onMoveItem(InventoryMoveItemEvent e) {
        if (e.getItem().getType() == Material.DRAGON_EGG && e.getDestination().getType() == InventoryType.SHULKER_BOX)
            e.setCancelled(true);
    }

    @EventHandler
    public void onInventoryEvent(InventoryClickEvent e) {
        if (e.getInventory().getType() == InventoryType.ENDER_CHEST || e.getInventory().getType() == InventoryType.SHULKER_BOX) {
            if (e.getCursor() != null && e.getCursor().getType() == Material.DRAGON_EGG)
                e.setCancelled(true);
            if (e.getCurrentItem() != null && e.getCurrentItem().getType() == Material.DRAGON_EGG)
                e.setCancelled(true);
            if (e.getHotbarButton() != -1) {
                var item = e.getWhoClicked().getInventory().getItem(e.getHotbarButton());
                if (item != null && item.getType() == Material.DRAGON_EGG)
                    e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockInteract(PlayerInteractEvent e) {
        var block = e.getClickedBlock();
        if (block != null && block.getType() == Material.DRAGON_EGG) {
            var bd = new CustomBlockData(block, this);
            boolean isFakeEgg = bd.getOrDefault(fakeEgg, PersistentDataType.BOOLEAN, false);

            if (checkSneakDestroy(e, block, bd, isFakeEgg)) return;

            if (isFakeEgg) {
                e.setCancelled(true);
                return;
            }

            var under = block.getWorld().getBlockAt(block.getLocation().add(0, -1, 0));
            var nbd = new CustomBlockData(under, this);
            boolean isAltar = nbd.getOrDefault(altar, PersistentDataType.BOOLEAN, false);

            if (isAltar) {
                e.setCancelled(true);
            }
        } else if (block != null && block.getType() == Material.RESPAWN_ANCHOR) {
            interactAltar(e, block);
        } else if (block != null && block.getType() == Material.SPAWNER) {
            var item = e.getItem();
            if (item != null && item.getType() == Material.BLAZE_SPAWN_EGG) {
                if (block.getWorld().getEnvironment() != World.Environment.NETHER) {
                    e.setCancelled(true);
                }
            }
        } else {
            var item = e.getItem();
            if (item != null && ItemHelper.isMatrix(item))
                e.setCancelled(true);
        }
    }

    private void interactAltar(PlayerInteractEvent e, Block block) {
        var nbd = new CustomBlockData(block, this);
        boolean isAltar = nbd.getOrDefault(altar, PersistentDataType.BOOLEAN, false);

        if (isAltar && e.getAction().isRightClick()) {
            var above = block.getWorld().getBlockAt(block.getLocation().add(0, 1, 0));
            var shift = e.getPlayer().isSneaking();
            if (shift && e.getHand() == EquipmentSlot.HAND) {
                var mob = nbd.getOrDefault(trackedMob, PersistentDataType.STRING, "None");
                var kills = nbd.getOrDefault(trackedKills, PersistentDataType.INTEGER, 0);

                Pair<Integer, Integer> targetPair = calculateTargetKillsPair(nbd, above);

                e.getPlayer().sendMessage(Component.text("Tracked Mob: " + mob).color(NamedTextColor.AQUA));
                e.getPlayer().sendMessage(Component.text("Kills: " + kills + "/" + targetPair.getLeft()).color(NamedTextColor.AQUA));

                return;
            }

            var item = e.getItem();
            if (item != null) {
                if (item.getType() != Material.DRAGON_EGG) {
                    e.setCancelled(true);
                }
                if (ItemHelper.isMatrix(item) && !nbd.has(installedMatrix))
                    installMatrix(e, nbd, item);
                else {
                    if (above.getType() != Material.DRAGON_EGG)
                        return;

                    tagMobsNearAltar(block);
                }
            } else {
                e.setCancelled(true);

                if (above.getType() != Material.DRAGON_EGG)
                    return;

                tagMobsNearAltar(block);
            }
        }
    }

    @NotNull
    private Pair<Integer, Integer> calculateTargetKillsPair(CustomBlockData nbd, Block above) {
        var targetPair = Pair.of(100, 1);

        var matrixType = nbd.getOrDefault(installedMatrix, PersistentDataType.INTEGER, 0);
        switch (matrixType) {
            case 1:
                targetPair = Pair.of(ItemHelper.BASIC_MATRIX_KILLS, ItemHelper.BASIC_MATRIX_MULT);
                break;
            case 2:
                targetPair = Pair.of(ItemHelper.ADVANCED_MATRIX_KILLS, ItemHelper.ADVANCED_MATRIX_MULT);
                break;
            case 3:
                targetPair = Pair.of(ItemHelper.MASTER_MATRIX_KILLS, ItemHelper.MASTER_MATRIX_MULT);
                break;
            default:
                break;
        }

        var ed = new CustomBlockData(above, this);
        var useMult = !ed.getOrDefault(fakeEgg, PersistentDataType.BOOLEAN, false);

        if (useMult) {
            targetPair = Pair.of(targetPair.getLeft() / targetPair.getRight(), targetPair.getRight());
        }
        return targetPair;
    }

    private void installMatrix(PlayerInteractEvent e, CustomBlockData nbd, ItemStack item) {
        var pdc = item.getItemMeta().getPersistentDataContainer();
        if (pdc.has(basicMatrix))
            nbd.set(installedMatrix, PersistentDataType.INTEGER, 1);
        else if (pdc.has(advancedMatrix))
            nbd.set(installedMatrix, PersistentDataType.INTEGER, 2);
        else if (pdc.has(masterMatrix))
            nbd.set(installedMatrix, PersistentDataType.INTEGER, 3);

        var inv = e.getPlayer().getInventory();
        if (ItemHelper.isMatrix(inv.getItemInMainHand()))
            inv.setItemInMainHand(null);
        else if (ItemHelper.isMatrix(inv.getItemInOffHand()))
            inv.setItemInOffHand(null);
    }

    private void tagMobsNearAltar(Block block) {
        var entities = block.getWorld().getNearbyLivingEntities(block.getLocation(), 15);
        for (var mob : entities) {
            if (!MobHelper.isAllowedEntity(mob))
                continue;

            mob.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 0));
            mob.setAI(false);
            var pdc = mob.getPersistentDataContainer();
            pdc.set(altarLocation, PersistentDataType.INTEGER_ARRAY, new int[]{block.getX(), block.getY(), block.getZ()});
        }
    }

    // TODO: Add an easier way to pick up either a Replica Egg or a real Dragon Egg from the altar.
    private boolean checkSneakDestroy(PlayerInteractEvent e, Block block, CustomBlockData bd, boolean isFakeEgg) {
        var shift = e.getPlayer().isSneaking();
        if (shift && e.getAction().isRightClick()) {
            if (isFakeEgg) {
                bd.remove(fakeEgg);
                block.getWorld().dropItemNaturally(block.getLocation(), ItemHelper.generateFakeEgg());
            } else {
                block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(Material.DRAGON_EGG));
            }
            block.setType(Material.AIR);
            e.setCancelled(true);
            return true;
        }
        return false;
    }

    @EventHandler
    public void onMobKill(EntityDeathEvent e) {
        var entity = e.getEntity();
        if (entity.getKiller() != null) {
            var pdc = entity.getPersistentDataContainer();

            if (pdc.has(altarLocation)) {
                int[] loc = pdc.get(altarLocation, PersistentDataType.INTEGER_ARRAY);

                assert loc != null;
                var block = new Location(entity.getWorld(), loc[0], loc[1], loc[2]).getBlock();
                var anchor = (RespawnAnchor) block.getBlockData();

                var bd = new CustomBlockData(block, this);
                if (bd.has(altar)) {
                    var above = block.getWorld().getBlockAt(block.getLocation().add(0, 1, 0));
                    if (above.getType() != Material.DRAGON_EGG)
                        return;

                    Pair<Integer, Integer> targetPair = calculateTargetKillsPair(bd, above);

                    if (bd.has(trackedMob)) {
                        var mob = bd.get(trackedMob, PersistentDataType.STRING);
                        if (entity.getType().toString().equals(mob)) {
                            var kills = bd.get(trackedKills, PersistentDataType.INTEGER);
                            assert kills != null;

                            if (kills + 1 >= targetPair.getLeft()) {
                                dropMobEgg(e, entity, block, anchor, bd);
                                return;
                            }

                            bd.set(trackedKills, PersistentDataType.INTEGER, kills+1);
                            var percent = 1f * (kills + 1) / (targetPair.getLeft() - 1);
                            anchor.setCharges((int)(percent * 4));
                            block.setBlockData(anchor);
                        }
                    } else {
                        bd.set(trackedMob, PersistentDataType.STRING, entity.getType().toString());
                        bd.set(trackedKills, PersistentDataType.INTEGER, 1);

                        if (targetPair.getLeft() == 1) {
                            dropMobEgg(e, entity, block, anchor, bd);
                            return;
                        }

                        var percent = 1f / (targetPair.getLeft() - 1);
                        anchor.setCharges((int)(percent * 4));
                        block.setBlockData(anchor);
                    }
                }
            }
        }
    }

    private void dropMobEgg(EntityDeathEvent e, LivingEntity entity, Block block, RespawnAnchor anchor, CustomBlockData bd) {
        bd.remove(trackedMob);
        bd.remove(trackedKills);
        anchor.setCharges(0);
        block.setBlockData(anchor);

        e.getDrops().add(MobHelper.getEggFromEntity(entity));
    }
}
