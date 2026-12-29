package net.syrupstudios.wellseasoned.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;

final class FoodHealingDisplay {
    private static final ResourceLocation HEALING_RECEIVED =
            ResourceLocation.tryParse("apothic_attributes:healing_received");
    /*? if forge {*/
    /*private static final ResourceLocation LEGACY_HEALING_RECEIVED =
            ResourceLocation.tryParse("attributeslib:healing_received");*/
    /*?}*/

    private FoodHealingDisplay() {
    }

    static float applyHealingReceived(float healing, Player player) {
        if (healing <= 0.0F || player == null) {
            return healing;
        }

        /*? if >=1.20.5 {*/
        AttributeInstance attribute = BuiltInRegistries.ATTRIBUTE.getHolder(HEALING_RECEIVED)
                .map(player::getAttribute)
                .orElse(null);
        /*?} elif forge {*/
        /*var registry = net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES;
        var type = registry.getValue(HEALING_RECEIVED);
        AttributeInstance attribute = type == null ? null : player.getAttribute(type);
        if (attribute == null) {
            type = registry.getValue(LEGACY_HEALING_RECEIVED);
            attribute = type == null ? null : player.getAttribute(type);
        }*/
        /*?} else {*/
        /*var type = BuiltInRegistries.ATTRIBUTE.get(HEALING_RECEIVED);
        AttributeInstance attribute = type == null ? null : player.getAttribute(type);*/
        /*?}*/

        return attribute == null ? healing : healing * (float) attribute.getValue();
    }
}
