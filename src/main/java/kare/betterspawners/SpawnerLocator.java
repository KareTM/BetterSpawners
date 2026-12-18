package kare.betterspawners;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.UseCooldownComponent;

public class SpawnerLocator implements Listener {
    private static final int RADIUS = 200;
    private static final int MAX_Y_SCAN = 64; // limits vertical scanning


    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (!event.getAction().isRightClick()) return;

        ItemStack item = event.getItem();
        if (!isSpawnerCompass(item)) return;

        Player player = event.getPlayer();
        Location origin = player.getLocation();
        World world = player.getWorld();

        Block nearest = findNearestSpawner(world, origin);
        CompassMeta meta = (CompassMeta) item.getItemMeta();
        player.setCooldown(item, 30 * 20);

        if (nearest == null) {
            meta.setLodestone(world.getSpawnLocation());
            meta.setLodestoneTracked(true);
            item.setItemMeta(meta);
            player.playSound(player, Sound.ENTITY_SPLASH_POTION_BREAK, 1.0f, 1.0f);
            return;
        }

        meta.setLodestone(nearest.getLocation());
        meta.setLodestoneTracked(false);
        item.setItemMeta(meta);
        player.playSound(player, Sound.ITEM_LODESTONE_COMPASS_LOCK, 1.0f, 1.0f);
    }

    private boolean isSpawnerCompass(ItemStack item) {
        if (item == null || item.getType() != Material.COMPASS) return false;

        ItemMeta meta = item.getItemMeta();

        return meta != null
                && meta.hasItemName() && meta.itemName().equals(Component.text("Spawner Locator"));
    }

    /**
     * Optimized search:
     * - Only loaded chunks
     * - Limited Y-range
     * - Chunk-based scan
     */
    private Block findNearestSpawner(World world, Location origin) {
        int radiusSquared = RADIUS * RADIUS;
        Block nearest = null;
        double nearestDist = Double.MAX_VALUE;

        int chunkRadius = (RADIUS >> 4) + 1;
        int originChunkX = origin.getChunk().getX();
        int originChunkZ = origin.getChunk().getZ();

        for (int cx = -chunkRadius; cx <= chunkRadius; cx++) {
            for (int cz = -chunkRadius; cz <= chunkRadius; cz++) {

                Chunk chunk = world.getChunkAt(originChunkX + cx, originChunkZ + cz);
                if (!chunk.isLoaded()) continue;

                int baseX = chunk.getX() << 4;
                int baseZ = chunk.getZ() << 4;

                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        for (int y = world.getMinHeight(); y <= MAX_Y_SCAN; y++) {

                            Block block = world.getBlockAt(baseX + x, y, baseZ + z);
                            if (block.getType() != Material.SPAWNER) continue;

                            double dist = block.getLocation().distanceSquared(origin);
                            if (dist > radiusSquared) continue;

                            if (dist < nearestDist) {
                                nearestDist = dist;
                                nearest = block;
                            }
                        }
                    }
                }
            }
        }
        return nearest;
    }
}
