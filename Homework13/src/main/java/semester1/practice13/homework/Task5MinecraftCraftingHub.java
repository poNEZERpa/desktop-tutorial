package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

abstract class GameItem {
    private String id;
    private String name;
    private double unitWeight;

    public GameItem(String id, String name, double unitWeight) {
        this.id = id;
        this.name = name;
        this.unitWeight = unitWeight;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getUnitWeight() {
        return unitWeight;
    }

    public abstract String getCategory();
}

class ResourceItem extends GameItem {
    public ResourceItem(String id, String name, double unitWeight) {
        super(id, name, unitWeight);
    }

    @Override
    public String getCategory() {
        return "Ресурс";
    }
}

class CraftedItem extends GameItem {
    private int power;

    public CraftedItem(String id, String name, double unitWeight, int power) {
        super(id, name, unitWeight);
        this.power = power;
    }

    public int getPower() {
        return power;
    }

    @Override
    public String getCategory() {
        return "Спорядження";
    }
}

class Recipe {
    private String recipeId;
    private CraftedItem result;
    private HashMap<String, Integer> ingredients = new HashMap<>();

    public Recipe(String recipeId, CraftedItem result) {
        this.recipeId = recipeId;
        this.result = result;
    }

    public String getRecipeId() {
        return recipeId;
    }

    public CraftedItem getResult() {
        return result;
    }

    public void addIngredient(String itemId, int qty) {
        if (itemId != null && qty > 0) {
            ingredients.put(itemId, qty);
        }
    }

    public HashMap<String, Integer> getIngredientsCopy() {
        return new HashMap<>(ingredients);
    }
}

class PlayerInventory {
    private HashMap<String, GameItem> catalog = new HashMap<>();
    private HashMap<String, Integer> quantities = new HashMap<>();
    private HashMap<String, Recipe> recipes = new HashMap<>();

    public void addItem(GameItem item, int count) {
        if (item == null || count <= 0) {
            return;
        }
        catalog.put(item.getId(), item);
        quantities.put(item.getId(), quantities.getOrDefault(item.getId(), 0) + count);
    }

    public void registerRecipe(Recipe recipe) {
        if (recipe != null) {
            recipes.put(recipe.getRecipeId(), recipe);
        }
    }

    public boolean canCraft(String recipeId) {
        Recipe recipe = recipes.get(recipeId);
        if (recipe == null) {
            return false;
        }
        for (Map.Entry<String, Integer> entry : recipe.getIngredientsCopy().entrySet()) {
            int have = quantities.getOrDefault(entry.getKey(), 0);
            if (have < entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    public boolean craft(String recipeId) {
        if (!canCraft(recipeId)) {
            return false;
        }
        Recipe recipe = recipes.get(recipeId);
        for (Map.Entry<String, Integer> entry : recipe.getIngredientsCopy().entrySet()) {
            int left = quantities.getOrDefault(entry.getKey(), 0) - entry.getValue();
            quantities.put(entry.getKey(), left);
        }
        addItem(recipe.getResult(), 1);
        return true;
    }

    public int cleanEmptySlots() {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> iterator = quantities.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> entry = iterator.next();
            if (entry.getValue() <= 0) {
                catalog.remove(entry.getKey());
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    public int getQuantity(String itemId) {
        return quantities.getOrDefault(itemId, 0);
    }

    public HashMap<String, GameItem> getCatalogCopy() {
        return new HashMap<>(catalog);
    }

    public HashMap<String, Integer> getQuantitiesCopy() {
        return new HashMap<>(quantities);
    }

    public HashMap<String, Double> getWeightByCategory() {
        HashMap<String, Double> weightByCategory = new HashMap<>();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            GameItem item = catalog.get(entry.getKey());
            if (item != null) {
                double itemWeight = item.getUnitWeight() * entry.getValue();
                String category = item.getCategory();
                weightByCategory.put(category, weightByCategory.getOrDefault(category, 0.0) + itemWeight);
            }
        }
        return weightByCategory;
    }
}

public class Task5MinecraftCraftingHub {
    public static void main(String[] args) {
        PlayerInventory inventory = new PlayerInventory();
        inventory.addItem(new ResourceItem("WOOD", "Деревина", 0.5), 4);
        inventory.addItem(new ResourceItem("IRON", "Залізний злиток", 1.2), 3);
        inventory.addItem(new ResourceItem("COAL", "Вугілля", 0.3), 2);

        Recipe swordRecipe = new Recipe("R-SWORD", new CraftedItem("SWORD", "Залізний меч", 2.0, 45));
        swordRecipe.addIngredient("IRON", 2);
        swordRecipe.addIngredient("WOOD", 1);
        inventory.registerRecipe(swordRecipe);

        Recipe torchRecipe = new Recipe("R-TORCH", new CraftedItem("TORCH", "Смолоскип", 0.4, 10));
        torchRecipe.addIngredient("COAL", 2);
        torchRecipe.addIngredient("WOOD", 1);
        inventory.registerRecipe(torchRecipe);

        System.out.println("================ ⛏️ MINECRAFT: ІНВЕНТАР ТА КРАФТ-СТІЛ ⛏️ ================");
        System.out.println("--- 1. Крафт предметів ---");
        if (inventory.craft("R-SWORD")) {
            System.out.println("  ✅ Скрафчено: Залізний меч [Сила: 45] (витрачено IRON x2, WOOD x1)");
        }
        if (!inventory.craft("R-SWORD")) {
            System.out.println("  ❌ Неможливо скрафтити R-SWORD: не вистачає ресурсів (IRON залишилось "
                    + inventory.getQuantity("IRON") + ", потрібно 2)");
        }
        if (inventory.craft("R-TORCH")) {
            System.out.println("  ✅ Скрафчено: Смолоскип [Сила: 10] (витрачено COAL x2, WOOD x1)");
        }

        System.out.println();
        System.out.println("--- 2. Очищення порожніх слотів через Iterator ---");
        int removed = inventory.cleanEmptySlots();
        System.out.println("  🗑️ Очищено порожніх слотів: " + removed + " (COAL -> 0)");

        System.out.println();
        System.out.println("--- 3. Стан інвентаря ---");
        HashMap<String, GameItem> catalog = inventory.getCatalogCopy();
        HashMap<String, Integer> quantities = inventory.getQuantitiesCopy();
        String[] itemIds = {"WOOD", "IRON", "SWORD", "TORCH"};
        for (String itemId : itemIds) {
            GameItem item = catalog.get(itemId);
            if (item != null) {
                int count = quantities.getOrDefault(itemId, 0);
                double weight = item.getUnitWeight() * count;
                System.out.printf(Locale.US, "  • [%-11s] %-20s: %2d шт. (%.2f кг)%n",
                        item.getCategory(), item.getName(), count, weight);
            }
        }

        System.out.println();
        System.out.println("--- 4. Вага за категоріями (HashMap) ---");
        HashMap<String, Double> weights = inventory.getWeightByCategory();
        double resourceWeight = weights.getOrDefault("Ресурс", 0.0);
        double equipmentWeight = weights.getOrDefault("Спорядження", 0.0);
        System.out.printf(Locale.US, "  • Ресурс:      %.2f кг%n", resourceWeight);
        System.out.printf(Locale.US, "  • Спорядження: %.2f кг%n", equipmentWeight);
        System.out.printf(Locale.US, "  🎒 Загальна вага рюкзака: %.2f кг%n", resourceWeight + equipmentWeight);
        System.out.println("========================================================================");
    }
}
