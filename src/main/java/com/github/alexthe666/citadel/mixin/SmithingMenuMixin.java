package com.github.alexthe666.citadel.mixin;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.server.item.CitadelRecipes;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(SmithingMenu.class)
public class SmithingMenuMixin {
    @ModifyExpressionValue(
            method = "createResult",
            remap = CitadelConstants.REMAPREFS, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;")
    )
    private Optional<RecipeHolder<SmithingRecipe>> citadel_getRecipeFor(Optional<RecipeHolder<SmithingRecipe>> original, @Local SmithingRecipeInput input) {
        if (original.isEmpty() && input.size() >= 2 && !input.getItem(0).isEmpty() && !input.getItem(1).isEmpty()) {
            return CitadelRecipes.getSmithingRecipes().stream().findFirst();
        }
        return original;
    }
}