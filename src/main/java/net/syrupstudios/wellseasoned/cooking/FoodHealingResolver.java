package net.syrupstudios.wellseasoned.cooking;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.syrupstudios.wellseasoned.WellSeasoned;

/**
 * Single source of truth for how much health Well Seasoned restores from food.
 * Used by food consumption, tooltips, and the client-side HUD preview.
 */
public final class FoodHealingResolver {
    private FoodHealingResolver() {
    }

    /**
     * Resolves the healing of a stack. Items without a FOOD component (such as
     * the cake block item) still honor a configured profile, otherwise zero.
     */
    public static float resolve(ItemStack stack) {
        return resolve(stack, (LivingEntity) null);
    }

    /** Resolves a stack using the food properties visible to the supplied entity. */
    public static float resolve(ItemStack stack, LivingEntity entity) {
        FoodProperties food = FoodCompat.food(stack, entity);
        if (food == null) {
            return Math.max(0.0F, resolveConfigured(stack));
        }
        return resolve(stack, food);
    }

    /** Resolves the healing for an edible stack using its already-known FOOD component. */
    public static float resolve(ItemStack stack, FoodProperties foodProperties) {
        float configured = resolveConfigured(stack);
        /*? if >=1.20.5 {*/
        FoodProperties original = ((FoodCompat.OriginalFood) stack.getItem()).wellSeasoned$originalFood();
        return resolveComponent(configured, original, foodProperties);
        /*?} else {*/
        /*return configured >= 0.0F ? configured : resolveNutrition(FoodCompat.nutrition(foodProperties));*/
        /*?}*/
    }

    /*? if >=1.20.5 {*/
    static float resolveComponent(float configured, FoodProperties original, FoodProperties actual) {
        // Saturation on the component is already in points, not a saturation modifier.
        double points = foodPoints(actual);
        double baseline = original == null ? 0 : foodPoints(original);
        if (configured == 0.0F) {
            return 0.0F;
        }
        if (baseline == 0 || (configured < 0 && original.nutrition() == 0)) {
            // No positive base to scale. Count changes directly, including newly edible items.
            return (float) (Math.max(0.0F, configured) + Math.max(0, points - baseline) / 2);
        }

        float baseHealing = configured >= 0.0F ? configured : resolveNutrition(original.nutrition());
        return (float) Math.min(Float.MAX_VALUE, baseHealing * (points / baseline));
    }

    private static double foodPoints(FoodProperties food) {
        float saturation = Float.isFinite(food.saturation()) ? Math.max(0.0F, food.saturation()) : 0.0F;
        return Math.max(0, food.nutrition()) + (double) saturation;
    }
    /*?}*/

    /** Resolves fallback healing when no item or configured profile is known. */
    public static float resolveNutrition(int nutrition) {
        return nutrition > 0 ? Math.max(1.0F, nutrition * 0.5F) : 0.0F;
    }

    /**
     * Returns the profile healing for a stack, or -1 when no profile applies.
     * The -1 sentinel distinguishes "no profile" from a legitimate zero-healing
     * configured food.
     */
    private static float resolveConfigured(ItemStack stack) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        FoodProfile profile = WellSeasoned.COOKING_DATA.food(itemId).orElse(null);
        if (profile != null) {
            return profile.effectiveHealing();
        }
        return -1.0F;
    }
}
