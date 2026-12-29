package net.syrupstudios.wellseasoned.mixin;

import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

/*? if >=1.20.5 {*/
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.syrupstudios.wellseasoned.cooking.FoodCompat;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/*?}*/

@Mixin(Item.class)
public abstract class ItemMixin
        /*? if >=1.20.5 {*/
        implements FoodCompat.OriginalFood
        /*?}*/ {
    /*? if >=1.20.5 {*/
    @Shadow
    private DataComponentMap components;
    @Unique
    private FoodProperties wellSeasoned$originalFood;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void wellSeasoned$captureFood(CallbackInfo ci) {
        wellSeasoned$originalFood = components.get(DataComponents.FOOD);
    }

    @Override
    public FoodProperties wellSeasoned$originalFood() {
        return wellSeasoned$originalFood;
    }
    /*?}*/
}
