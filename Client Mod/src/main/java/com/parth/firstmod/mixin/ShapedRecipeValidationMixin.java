package com.parth.firstmod.mixin;

import com.mojang.authlib.GameProfile;
import com.parth.firstmod.ModItems;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShapedRecipe.class)
public abstract class ShapedRecipeValidationMixin {

    @Shadow
    @Final
    private ItemStackTemplate result;

    @Inject(
            method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z",
            at = @At("RETURN"),
            cancellable = true
    )
    private void firstmod$validateSpecialIngredients(
            CraftingInput input,
            Level level,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValue()) {
            return;
        }

        CustomData resultData = result.get(DataComponents.CUSTOM_DATA);
        if (resultData == null) {
            if (firstmod$hasAnySpecialItem(input)) {
                cir.setReturnValue(false);
            }
            return;
        }

        var tag = resultData.copyTag();
        String legendaryId = tag.getStringOr(ModItems.LEGENDARY_ID_TAG, "");
        String customItemId = tag.getStringOr(ModItems.CUSTOM_ITEM_TAG, "");
        boolean isLegendaryTrident = tag.getInt("firstmod_legendary_trident").orElse(0) == 1;

        if (legendaryId.isEmpty() && customItemId.isEmpty() && !isLegendaryTrident) {
            if (firstmod$hasAnySpecialItem(input)) {
                cir.setReturnValue(false);
            }
            return;
        }

        if (!firstmod$validateFirstModRecipe(legendaryId, customItemId, isLegendaryTrident, result.count(), input)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void firstmod$preserveInputEquipmentEnchantments(
            CraftingInput input,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        ItemStack resultStack = cir.getReturnValue();
        if (resultStack == null || resultStack.isEmpty()) {
            return;
        }

        CustomData resultData = resultStack.get(DataComponents.CUSTOM_DATA);
        if (resultData == null) {
            return;
        }

        var tag = resultData.copyTag();
        String legendaryId = tag.getStringOr(ModItems.LEGENDARY_ID_TAG, "");
        boolean isLegendaryTrident = tag.getInt("firstmod_legendary_trident").orElse(0) == 1;
        if (legendaryId.isEmpty() && !isLegendaryTrident) {
            return;
        }

        ItemEnchantments baseEnchants = resultStack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable merged = new ItemEnchantments.Mutable(baseEnchants);
        boolean changed = false;

        for (ItemStack ingredient : input.items()) {
            if (ingredient.isEmpty()) {
                continue;
            }
            if (ingredient.is(Items.DIAMOND_HELMET)
                    || ingredient.is(Items.DIAMOND_CHESTPLATE)
                    || ingredient.is(Items.DIAMOND_LEGGINGS)
                    || ingredient.is(Items.DIAMOND_BOOTS)
                    || ingredient.is(Items.DIAMOND_SWORD)
                    || ingredient.is(Items.DIAMOND_AXE)
                    || ingredient.is(Items.DIAMOND_SPEAR)
                    || ingredient.is(Items.TRIDENT)) {
                ItemEnchantments inputEnchants = ingredient.get(DataComponents.ENCHANTMENTS);
                if (inputEnchants != null && !inputEnchants.isEmpty()) {
                    for (var entry : inputEnchants.entrySet()) {
                        merged.upgrade(entry.getKey(), entry.getIntValue());
                        changed = true;
                    }
                }
            }
        }

        if (changed) {
            resultStack.set(DataComponents.ENCHANTMENTS, merged.toImmutable());
        }
    }

    @Unique
    private static boolean firstmod$hasAnySpecialItem(CraftingInput input) {
        for (ItemStack stack : input.items()) {
            if (ModItems.isSpecialItem(stack)) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private static boolean firstmod$hasOnlyOrdinaryItemsExcept(
            CraftingInput input,
            int... allowedSpecialSlots
    ) {
        for (int row = 0; row < input.height(); row++) {
            for (int col = 0; col < input.width(); col++) {
                int idx = row * input.width() + col;
                boolean allowed = false;
                for (int slot : allowedSpecialSlots) {
                    if (slot == idx) {
                        allowed = true;
                        break;
                    }
                }
                if (!allowed && ModItems.isSpecialItem(input.getItem(col, row))) {
                    return false;
                }
            }
        }
        return true;
    }

    @Unique
    private static boolean firstmod$validateFirstModRecipe(
            String legendaryId,
            String customItemId,
            boolean isLegendaryTrident,
            int resultCount,
            CraftingInput input
    ) {
        if (input.width() < 3 || input.height() < 3) {
            return !firstmod$hasAnySpecialItem(input);
        }

        return switch (legendaryId) {
            case "legendary_sword" ->
                    ModItems.isWeaponCore(input.getItem(1, 0))
                            && firstmod$hasOnlyOrdinaryItemsExcept(input, 1);

            case "legendary_axe" ->
                    ModItems.isWeaponCore(input.getItem(1, 0))
                            && ModItems.isRavagerHeart(input.getItem(1, 2))
                            && firstmod$hasOnlyOrdinaryItemsExcept(input, 1, 7);

            case "legendary_spear" ->
                    ModItems.isWeaponCore(input.getItem(1, 0))
                            && ModItems.isGaleHeart(input.getItem(1, 2))
                            && firstmod$hasOnlyOrdinaryItemsExcept(input, 1, 7);

            case "legendary_helmet", "legendary_chestplate", "legendary_leggings", "legendary_boots" ->
                    ModItems.isArmorCore(input.getItem(1, 0))
                            && firstmod$hasOnlyOrdinaryItemsExcept(input, 1);

            case "density_mace" ->
                    ModItems.isDensityCore(input.getItem(1, 1))
                            && firstmod$hasOnlyOrdinaryItemsExcept(input, 4);

            case "breach_mace" ->
                    ModItems.isBreachCore(input.getItem(1, 1))
                            && firstmod$hasOnlyOrdinaryItemsExcept(input, 4);

            case "god_mace" ->
                    ModItems.isGodCore(input.getItem(1, 0))
                            && ModItems.isDensityCore(input.getItem(0, 1))
                            && ModItems.isBreachCore(input.getItem(2, 1))
                            && firstmod$hasOnlyOrdinaryItemsExcept(input, 1, 3, 5);

            default -> {
                if (ModItems.WEAPON_CORE_ID.equals(customItemId)) {
                    yield !firstmod$hasAnySpecialItem(input)
                            && firstmod$hasDistinctPlayerHeads(input, 0, 2, 6, 8);
                }
                if (ModItems.ARMOR_CORE_ID.equals(customItemId)) {
                    yield ModItems.isWardenHeart(input.getItem(1, 1))
                            && firstmod$hasOnlyOrdinaryItemsExcept(input, 4)
                            && firstmod$hasDistinctPlayerHeads(input, 1, 3, 5, 7);
                }
                if (ModItems.DENSITY_CORE_ID.equals(customItemId)) {
                    yield !firstmod$hasAnySpecialItem(input)
                            && firstmod$isEnchantedBookWithExactLevel(input.getItem(0, 0), Enchantments.DENSITY, 5)
                            && firstmod$isEnchantedBookWithExactLevel(input.getItem(2, 0), Enchantments.DENSITY, 5)
                            && firstmod$hasDistinctPlayerHeads(input, 1, 6, 8);
                }
                if (ModItems.BREACH_CORE_ID.equals(customItemId)) {
                    yield !firstmod$hasAnySpecialItem(input)
                            && firstmod$isEnchantedBookWithExactLevel(input.getItem(0, 0), Enchantments.BREACH, 4)
                            && firstmod$isEnchantedBookWithExactLevel(input.getItem(2, 0), Enchantments.BREACH, 4)
                            && firstmod$hasDistinctPlayerHeads(input, 1, 6, 8);
                }
                if (ModItems.GOD_CORE_ID.equals(customItemId)) {
                    yield !firstmod$hasAnySpecialItem(input)
                            && firstmod$hasDistinctPlayerHeads(input, 1, 6, 8);
                }
                if (ModItems.GOLDEN_HEAD_ID.equals(customItemId)) {
                    if (resultCount == 3) {
                        yield ModItems.isSupportedGoldenHeadCore(input.getItem(1, 1))
                                && firstmod$hasOnlyOrdinaryItemsExcept(input, 4);
                    }
                    yield !firstmod$hasAnySpecialItem(input);
                }
                if (isLegendaryTrident || !customItemId.isEmpty()) {
                    yield !firstmod$hasAnySpecialItem(input);
                }
                yield !firstmod$hasAnySpecialItem(input);
            }
        };
    }

    @Unique
    private static UUID firstmod$getValidPlayerHeadUuid(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.PLAYER_HEAD)) {
            return null;
        }
        if (ModItems.isSpecialItem(stack)) {
            return null;
        }
        ResolvableProfile profile = stack.get(DataComponents.PROFILE);
        if (profile == null) {
            return null;
        }
        GameProfile gameProfile = profile.partialProfile();
        if (gameProfile == null) {
            return null;
        }
        UUID id = gameProfile.id();
        if (id == null || (id.getMostSignificantBits() == 0L && id.getLeastSignificantBits() == 0L)) {
            return null;
        }
        return id;
    }

    @Unique
    private static boolean firstmod$hasDistinctPlayerHeads(CraftingInput input, int... headSlots) {
        Set<UUID> seen = new HashSet<>();
        for (int slot : headSlots) {
            int col = slot % input.width();
            int row = slot / input.width();
            UUID uuid = firstmod$getValidPlayerHeadUuid(input.getItem(col, row));
            if (uuid == null || !seen.add(uuid)) {
                return false;
            }
        }
        return true;
    }

    @Unique
    private static boolean firstmod$isEnchantedBookWithExactLevel(
            ItemStack stack,
            ResourceKey<Enchantment> expectedEnchantment,
            int expectedLevel
    ) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.ENCHANTED_BOOK)) {
            return false;
        }
        ItemEnchantments stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored == null || stored.isEmpty()) {
            return false;
        }
        for (Holder<Enchantment> holder : stored.keySet()) {
            if (holder.is(expectedEnchantment)) {
                return stored.getLevel(holder) == expectedLevel;
            }
        }
        return false;
    }
}
