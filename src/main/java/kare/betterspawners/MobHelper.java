package kare.betterspawners;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class MobHelper {
    
    protected static final List<EntityType> allowed = new ArrayList<>();
    protected static final List<ItemStack> eggs = new ArrayList<>();
    
    public static void setAllowed() {
        if (!allowed.isEmpty())
            return;
        allowed.add(EntityType.BLAZE);
        allowed.add(EntityType.CAVE_SPIDER);
        allowed.add(EntityType.CHICKEN);
        allowed.add(EntityType.COW);
        allowed.add(EntityType.CREEPER);
        allowed.add(EntityType.DROWNED);
        allowed.add(EntityType.GHAST);
        allowed.add(EntityType.GLOW_SQUID);
        allowed.add(EntityType.HUSK);
        allowed.add(EntityType.MAGMA_CUBE);
        allowed.add(EntityType.PIG);
        allowed.add(EntityType.RABBIT);
        allowed.add(EntityType.SHEEP);
        allowed.add(EntityType.SKELETON);
        allowed.add(EntityType.SNOW_GOLEM);
        allowed.add(EntityType.SPIDER);
        allowed.add(EntityType.SQUID);
        allowed.add(EntityType.STRAY);
        allowed.add(EntityType.WARDEN);
        allowed.add(EntityType.ZOMBIE);
    }
    
    public static void setEggs() {
        if (!eggs.isEmpty())
            return;
        eggs.add(new ItemStack(Material.BLAZE_SPAWN_EGG));
        eggs.add(new ItemStack(Material.CAVE_SPIDER_SPAWN_EGG));
        eggs.add(new ItemStack(Material.CHICKEN_SPAWN_EGG));
        eggs.add(new ItemStack(Material.COW_SPAWN_EGG));
        eggs.add(new ItemStack(Material.CREEPER_SPAWN_EGG));
        eggs.add(new ItemStack(Material.DROWNED_SPAWN_EGG));
        eggs.add(new ItemStack(Material.GHAST_SPAWN_EGG));
        eggs.add(new ItemStack(Material.GLOW_SQUID_SPAWN_EGG));
        eggs.add(new ItemStack(Material.HUSK_SPAWN_EGG));
        eggs.add(new ItemStack(Material.MAGMA_CUBE_SPAWN_EGG));
        eggs.add(new ItemStack(Material.PIG_SPAWN_EGG));
        eggs.add(new ItemStack(Material.RABBIT_SPAWN_EGG));
        eggs.add(new ItemStack(Material.SHEEP_SPAWN_EGG));
        eggs.add(new ItemStack(Material.SKELETON_SPAWN_EGG));
        eggs.add(new ItemStack(Material.SNOW_GOLEM_SPAWN_EGG));
        eggs.add(new ItemStack(Material.SPIDER_SPAWN_EGG));
        eggs.add(new ItemStack(Material.SQUID_SPAWN_EGG));
        eggs.add(new ItemStack(Material.STRAY_SPAWN_EGG));
        eggs.add(new ItemStack(Material.WARDEN_SPAWN_EGG));
        eggs.add(new ItemStack(Material.ZOMBIE_SPAWN_EGG));
    }

    public static ItemStack getEggFromEntity(LivingEntity e) {
        for (var i = 0; i < allowed.size(); i++) {
            if (e.getType() == allowed.get(i))
                return eggs.get(i);
        }

        return null;
    }

    public static boolean isAllowedEntity(LivingEntity e) {
        for (EntityType entityType : allowed) {
            if (e.getType() == entityType)
                return true;
        }

        return false;
    }
}
