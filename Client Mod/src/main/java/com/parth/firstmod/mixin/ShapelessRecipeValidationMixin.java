package com.parth.firstmod.mixin;

import com.parth.firstmod.ModItems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShapelessRecipe.class)
public abstract class ShapelessRecipeValidationMixin {

    @Shadow
    @Final
    private ItemStackTemplate result;

    @Inject(
            method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z",
            at = @At("RETURN"),
            cancellable = true
    )
    private void firstmod$blockSpecialItemsInShapeless(
            CraftingInput input,
            Level level,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValue()) {
            return;
        }

        if (result.get(DataComponents.CUSTOM_DATA) != null) {
            var tag = result.get(DataComponents.CUSTOM_DATA).copyTag();
            if (!tag.getStringOr(ModItems.CUSTOM_ITEM_TAG, "").isEmpty()
                    || !tag.getStringOr(ModItems.LEGENDARY_ID_TAG, "").isEmpty()) {
                return;
            }
        }

        for (ItemStack stack : input.items()) {
            if (ModItems.isSpecialItem(stack)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }

    @Inject(
            method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void firstmod$copyDragonCrownEnchantments(
            CraftingInput input,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        ItemStack resultStack = cir.getReturnValue();
        if (!ModItems.isDragonCrown(resultStack)) {
            return;
        }

        resultStack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        resultStack.remove(DataComponents.DAMAGE);

        for (ItemStack stack : input.items()) {
            if (stack.is(Items.NETHERITE_HELMET)) {
                ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
                if (enchantments != null && !enchantments.isEmpty()) {
                    ItemEnchantments baseEnchants = resultStack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                    ItemEnchantments.Mutable merged = new ItemEnchantments.Mutable(baseEnchants);
                    for (var entry : enchantments.entrySet()) {
                        merged.upgrade(entry.getKey(), entry.getIntValue());
                    }
                    resultStack.set(DataComponents.ENCHANTMENTS, merged.toImmutable());
                }
                break;
            }
        }
    }
}
