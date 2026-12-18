package kare.betterspawners;

import com.google.gson.Gson;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

public class CraftingHelper {
    private record RecipeDefinition(String id, String[] shape, Map<String, Material> ingredients,
                                    int minimumRealShards) { }

    private static int minimumRealShards;

    public static void registerAll() {
        var plugin = BetterSpawners.instance;
        var resource = Objects.requireNonNull(plugin.getResource("recipes.json"), "Missing recipes.json");
        RecipeDefinition[] recipes;
        try (var reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {
            recipes = new Gson().fromJson(reader, RecipeDefinition[].class);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read BetterSpawners recipes", e);
        }

        for (var definition : recipes) {
            String id = definition.id();
            ItemStack result = switch (id) {
                case "basicMatrix" -> ItemHelper.generateBasicMatrix();
                case "advancedMatrix" -> ItemHelper.generateAdvancedMatrix();
                case "masterMatrix" -> ItemHelper.generateMasterMatrix();
                case "altar" -> ItemHelper.generateAltar();
                case "fakeEgg" -> ItemHelper.generateFakeEgg();
                case "fakeShard" -> ItemHelper.generateFakeShard();
                case "spawner" -> ItemHelper.generateSpawner(0);
                case "locator" -> ItemHelper.generateSpawnerCompass();
                default -> throw new IllegalArgumentException("Unknown BetterSpawners recipe: " + id);
            };

            var recipe = new ShapedRecipe(new NamespacedKey(plugin, id), result);
            recipe.shape(definition.shape());
            definition.ingredients().forEach((symbol, material) -> recipe.setIngredient(symbol.charAt(0), material));
            Bukkit.addRecipe(recipe);
            if (id.equals("spawner")) {
                minimumRealShards = definition.minimumRealShards();
            }
        }
    }

    public static int minimumRealShards() {
        return minimumRealShards;
    }

    public static int countTrueShards(ItemStack[] matrix) {
        var count = 0;
        for (var item : matrix) {
            if (item != null && ItemHelper.isTrueShard(item)) {
                count++;
            }
        }
        return count;
    }

    public static boolean isValidSpawner(ItemStack[] matrix) {
        for (var item : matrix) {
            if (item != null && !ItemHelper.isShard(item)) {
                return false;
            }
        }
        return true;
    }
}
