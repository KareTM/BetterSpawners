package kare.betterspawners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class ItemHelper {
    public static final int NO_MATRIX_KILLS = 100;
    public static final int BASIC_MATRIX_KILLS = 40;
    public static final int ADVANCED_MATRIX_KILLS = 15;
    public static final int MASTER_MATRIX_KILLS = 5;
    public static final int NO_MATRIX_MULT = 1;
    public static final int BASIC_MATRIX_MULT = 2;
    public static final int ADVANCED_MATRIX_MULT = 3;
    public static final int MASTER_MATRIX_MULT = 5;

    public static ItemStack generateSpawnerShard() {
        var res = new ItemStack(Material.IRON_BARS);

        var name = Component.text("Spawner Shard")
                .decorate(TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.DARK_PURPLE);

        var meta = res.getItemMeta();
        meta.displayName(name);

        var dc = meta.getPersistentDataContainer();
        dc.set(BetterSpawners.instance.trueShard, PersistentDataType.BOOLEAN, true);

        res.setItemMeta(meta);
        res.addUnsafeEnchantment(Enchantment.BINDING_CURSE, 0);
        res.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        return res;
    }

    public static ItemStack generateFakeShard() {
        var res = new ItemStack(Material.IRON_BARS);

        var name = Component.text("Replica Shard")
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.LIGHT_PURPLE);

        var meta = res.getItemMeta();
        meta.displayName(name);

        var dc = meta.getPersistentDataContainer();
        dc.set(BetterSpawners.instance.fakeShard, PersistentDataType.BOOLEAN, true);

        res.setItemMeta(meta);
        return res;
    }

    public static boolean isTrueShard(ItemStack i) {
        var meta = i.getItemMeta();
        if (meta == null)
            return false;
        var dc = meta.getPersistentDataContainer();

        return dc.getOrDefault(BetterSpawners.instance.trueShard, PersistentDataType.BOOLEAN, false);
    }

    public static boolean isShard(ItemStack i) {
        var meta = i.getItemMeta();
        if (meta == null)
            return false;
        var dc = meta.getPersistentDataContainer();

        return dc.getOrDefault(BetterSpawners.instance.trueShard, PersistentDataType.BOOLEAN, false) ||
                dc.getOrDefault(BetterSpawners.instance.fakeShard, PersistentDataType.BOOLEAN, false);
    }

    public static boolean isSpawner(ItemStack i) {
        var meta = i.getItemMeta();
        if (meta == null)
            return false;
        var dc = meta.getPersistentDataContainer();

        var power = dc.getOrDefault(BetterSpawners.instance.spawnerPower, PersistentDataType.INTEGER, -1);

        return power != -1;
    }

    public static ItemStack generateSpawner(int power) {
        var res = new ItemStack(Material.SPAWNER);

        var name = Component.text("Empty Spawner")
                .decorate(TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.DARK_PURPLE);

        var meta = res.getItemMeta();
        meta.displayName(name);

        var clist = new ArrayList<Component>();

        var loreText = Component.text("Spawner Level " + MathHelper.romanize(power))
                .decoration(TextDecoration.ITALIC, false)
                .color(TextColor.lerp((power - 1) / 7f, NamedTextColor.DARK_GRAY, NamedTextColor.AQUA));
        if (power == 8) {
            loreText = loreText.decorate(TextDecoration.BOLD);
        }

        clist.add(Component.text(""));
        clist.add(loreText);
        if (power != 0)
            meta.lore(clist);

        var dc = meta.getPersistentDataContainer();
        dc.set(BetterSpawners.instance.spawnerPower, PersistentDataType.INTEGER, power);

        res.setItemMeta(meta);

        return res;
    }

    public static ItemStack generateFakeEgg() {
        var res = new ItemStack(Material.DRAGON_EGG);

        var name = Component.text("Replica Egg")
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.YELLOW);

        var meta = res.getItemMeta();
        meta.displayName(name);

        var dc = meta.getPersistentDataContainer();
        dc.set(BetterSpawners.instance.fakeEgg, PersistentDataType.BOOLEAN, true);

        res.setItemMeta(meta);
        return res;
    }

    public static boolean isFakeEgg(ItemStack i) {
        var meta = i.getItemMeta();
        var dc = meta.getPersistentDataContainer();

        return dc.getOrDefault(BetterSpawners.instance.fakeEgg, PersistentDataType.BOOLEAN, false);
    }

    public static ItemStack generateAltar() {
        var res = new ItemStack(Material.RESPAWN_ANCHOR);

        var name = Component.text("Egg Creation Altar")
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.YELLOW);

        var meta = res.getItemMeta();
        meta.displayName(name);

        var dc = meta.getPersistentDataContainer();
        dc.set(BetterSpawners.instance.altar, PersistentDataType.BOOLEAN, true);

        res.setItemMeta(meta);
        return res;
    }

    public static boolean isAltar(ItemStack i) {
        var meta = i.getItemMeta();
        var dc = meta.getPersistentDataContainer();

        return dc.getOrDefault(BetterSpawners.instance.altar, PersistentDataType.BOOLEAN, false);
    }

    public static ItemStack generateBasicMatrix() {
        var res = new ItemStack(Material.END_CRYSTAL);

        var name = Component.text("Basic Mob Matrix")
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.WHITE);

        ItemMeta meta = matrixMeta(res, name, BASIC_MATRIX_KILLS, BASIC_MATRIX_MULT);

        var dc = meta.getPersistentDataContainer();
        dc.set(BetterSpawners.instance.basicMatrix, PersistentDataType.BOOLEAN, true);

        res.setItemMeta(meta);
        return res;
    }

    public static ItemStack generateAdvancedMatrix() {
        var res = new ItemStack(Material.END_CRYSTAL);

        var name = Component.text("Advanced Mob Matrix")
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.AQUA);

        ItemMeta meta = matrixMeta(res, name, ADVANCED_MATRIX_KILLS, ADVANCED_MATRIX_MULT);

        var dc = meta.getPersistentDataContainer();
        dc.set(BetterSpawners.instance.advancedMatrix, PersistentDataType.BOOLEAN, true);

        res.setItemMeta(meta);
        return res;
    }

    public static ItemStack generateMasterMatrix() {
        var res = new ItemStack(Material.END_CRYSTAL);

        var name = Component.text("Master Mob Matrix")
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.LIGHT_PURPLE);

        ItemMeta meta = matrixMeta(res, name, MASTER_MATRIX_KILLS, MASTER_MATRIX_MULT);

        var dc = meta.getPersistentDataContainer();
        dc.set(BetterSpawners.instance.masterMatrix, PersistentDataType.BOOLEAN, true);

        res.setItemMeta(meta);
        return res;
    }

    @NotNull
    private static ItemMeta matrixMeta(ItemStack res, TextComponent name, int kills, int mult) {
        var meta = res.getItemMeta();
        meta.displayName(name);

        var clist = new ArrayList<Component>();

        var loreText1 = Component.text("Kill Requirements: " + kills / mult)
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.GRAY);
        var loreText2 = Component.text("Replica Egg Penalty: " + mult + "x")
                .decoration(TextDecoration.ITALIC, false)
                .color(NamedTextColor.GRAY);

        clist.add(loreText1);
        clist.add(loreText2);

        meta.lore(clist);
        return meta;
    }

    public static boolean isMatrix(ItemStack i) {
        var meta = i.getItemMeta();
        var dc = meta.getPersistentDataContainer();

        return dc.getOrDefault(BetterSpawners.instance.basicMatrix, PersistentDataType.BOOLEAN, false)
                || dc.getOrDefault(BetterSpawners.instance.advancedMatrix, PersistentDataType.BOOLEAN, false)
                || dc.getOrDefault(BetterSpawners.instance.masterMatrix, PersistentDataType.BOOLEAN, false);
    }

    public static ItemStack generateSpawnerCompass() {
        ItemStack compass = new ItemStack(Material.COMPASS);
        ItemMeta meta = compass.getItemMeta();

        meta.itemName(Component.text("Spawner Locator"));
        meta.displayName(Component.text("Spawner Locator").decoration(TextDecoration.ITALIC, false));
        meta.setRarity(ItemRarity.EPIC);
        meta.lore(List.of(Component.text("Range - 200").color(NamedTextColor.GRAY)));

        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);

        var cmeta = (CompassMeta) meta;
        cmeta.setLodestoneTracked(true);
        compass.setItemMeta(meta);

        return compass;
    }

}
