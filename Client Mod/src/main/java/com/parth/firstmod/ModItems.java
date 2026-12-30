package com.parth.firstmod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class ModItems {

    public static final String CUSTOM_ITEM_TAG = "firstmod_item";
    public static final String LEGENDARY_ID_TAG = "firstmod_legendary_id";

    public static final String LEGENDARY_CORE_ID = "legendary_core";
    public static final String WEAPON_CORE_ID = "weapon_core";
    public static final String ARMOR_CORE_ID = "armor_core";
    public static final String DENSITY_CORE_ID = "density_core";
    public static final String BREACH_CORE_ID = "breach_core";
    public static final String BREEZE_CORE_ID = "breeze_core";
    public static final String GOD_CORE_ID = "god_core";
    public static final String GOLDEN_HEAD_ID = "golden_head";
    public static final String DRAGON_CROWN_ID = "dragon_crown";
    public static final String WARDEN_HEART_ID = "warden_heart";
    public static final String RAVAGER_HEART_ID = "ravager_heart";
    public static final String GALE_HEART_ID = "gale_heart";
    public static final String PLAYER_TRACKER_ID = "player_tracker";

    private ModItems() {}

    public static void initialize() {
        FirstMod.LOGGER.info("Initialized server-side vanilla-marked item definitions.");
    }

    public static String getCustomItemId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return "";
        }
        return data.copyTag().getStringOr(CUSTOM_ITEM_TAG, "");
    }

    private static boolean isMarkedItem(ItemStack stack, Item expectedBase, String expectedId) {
        return stack != null
                && !stack.isEmpty()
                && stack.is(expectedBase)
                && expectedId.equals(getCustomItemId(stack));
    }

    public static boolean isLegendaryCore(ItemStack stack) {
        return isMarkedItem(stack, Items.NETHERITE_INGOT, LEGENDARY_CORE_ID);
    }

    public static boolean isWeaponCore(ItemStack stack) {
        return isMarkedItem(stack, Items.BLAZE_ROD, WEAPON_CORE_ID);
    }

    public static boolean isArmorCore(ItemStack stack) {
        return isMarkedItem(stack, Items.DIAMOND, ARMOR_CORE_ID);
    }

    public static boolean isDensityCore(ItemStack stack) {
        return isMarkedItem(stack, Items.HEAVY_CORE, DENSITY_CORE_ID);
    }

    public static boolean isBreachCore(ItemStack stack) {
        return isMarkedItem(stack, Items.ECHO_SHARD, BREACH_CORE_ID);
    }

    public static boolean isBreezeCore(ItemStack stack) {
        return isMarkedItem(stack, Items.BREEZE_ROD, BREEZE_CORE_ID);
    }

    public static boolean isGodCore(ItemStack stack) {
        return isMarkedItem(stack, Items.NETHER_STAR, GOD_CORE_ID);
    }

    public static boolean isSupportedGoldenHeadCore(ItemStack stack) {
        return isWeaponCore(stack)
                || isArmorCore(stack)
                || isDensityCore(stack)
                || isBreachCore(stack)
                || isGodCore(stack);
    }

    public static boolean isGoldenHead(ItemStack stack) {
        return isMarkedItem(stack, Items.PLAYER_HEAD, GOLDEN_HEAD_ID);
    }

    public static boolean isWardenHeart(ItemStack stack) {
        return isMarkedItem(stack, Items.DISC_FRAGMENT_5, WARDEN_HEART_ID);
    }

    public static ItemStack createWardenHeart() {
        ItemStack stack = new ItemStack(Items.DISC_FRAGMENT_5);
        Component name = Component.literal("Warden's Heart")
                .withStyle(style -> style.withColor(ChatFormatting.DARK_PURPLE).withItalic(false));
        stack.set(DataComponents.ITEM_NAME, name);
        stack.set(DataComponents.CUSTOM_NAME, name);
        stack.set(
                DataComponents.LORE,
                new ItemLore(List.of(
                        Component.literal("Rare drop from the Warden. Used to craft Armor Core.")
                                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false))
                ))
        );
        stack.set(
                DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(WARDEN_HEART_ID), List.of())
        );
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        stack.set(DataComponents.MAX_STACK_SIZE, 1);
        CompoundTag tag = new CompoundTag();
        tag.putString(CUSTOM_ITEM_TAG, WARDEN_HEART_ID);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static boolean isRavagerHeart(ItemStack stack) {
        return isMarkedItem(stack, Items.SADDLE, RAVAGER_HEART_ID);
    }

    public static ItemStack createRavagerHeart() {
        ItemStack stack = new ItemStack(Items.SADDLE);
        Component name = Component.literal("Ravager's Heart")
                .withStyle(style -> style.withColor(ChatFormatting.DARK_RED).withItalic(false));
        stack.set(DataComponents.ITEM_NAME, name);
        stack.set(DataComponents.CUSTOM_NAME, name);
        stack.set(
                DataComponents.LORE,
                new ItemLore(List.of(
                        Component.literal("The beating heart of a beast that knows no fear.")
                                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false))
                ))
        );
        stack.set(
                DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(RAVAGER_HEART_ID), List.of())
        );
        stack.set(DataComponents.MAX_STACK_SIZE, 16);
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        stack.set(DataComponents.MAX_STACK_SIZE, 1);
        CompoundTag tag = new CompoundTag();
        tag.putString(CUSTOM_ITEM_TAG, RAVAGER_HEART_ID);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static boolean isGaleHeart(ItemStack stack) {
        return isMarkedItem(stack, Items.WIND_CHARGE, GALE_HEART_ID);
    }

    public static ItemStack createGaleHeart() {
        ItemStack stack = new ItemStack(Items.WIND_CHARGE);
        Component name = Component.literal("Gale's Heart")
                .withStyle(style -> style.withColor(ChatFormatting.AQUA).withItalic(false));
        stack.set(DataComponents.ITEM_NAME, name);
        stack.set(DataComponents.CUSTOM_NAME, name);
        stack.set(
                DataComponents.LORE,
                new ItemLore(List.of(
                        Component.literal("The essence of an untamed wind, faster than the eye can follow.")
                                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false))
                ))
        );
        stack.set(
                DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(GALE_HEART_ID), List.of())
        );
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        stack.set(DataComponents.MAX_STACK_SIZE, 1);
        CompoundTag tag = new CompoundTag();
        tag.putString(CUSTOM_ITEM_TAG, GALE_HEART_ID);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static boolean isPlayerTracker(ItemStack stack) {
        return isMarkedItem(stack, Items.COMPASS, PLAYER_TRACKER_ID);
    }

    public static ItemStack createPlayerTracker() {
        ItemStack stack = new ItemStack(Items.COMPASS);
        Component name = Component.literal("Player Tracker")
                .withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false));
        stack.set(DataComponents.ITEM_NAME, name);
        stack.set(DataComponents.CUSTOM_NAME, name);
        stack.set(
                DataComponents.LORE,
                new ItemLore(List.of(
                        Component.literal("Right-click to track an online player for 5 minutes.")
                                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false))
                ))
        );
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        stack.set(DataComponents.MAX_STACK_SIZE, 1);
        CompoundTag tag = new CompoundTag();
        tag.putString(CUSTOM_ITEM_TAG, PLAYER_TRACKER_ID);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static boolean isDragonCrown(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.NETHERITE_HELMET)) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return false;
        }
        var tag = data.copyTag();
        return DRAGON_CROWN_ID.equals(tag.getStringOr(LEGENDARY_ID_TAG, ""))
                || DRAGON_CROWN_ID.equals(tag.getStringOr(CUSTOM_ITEM_TAG, ""));
    }

    public static boolean isLegendaryChestplate(ItemStack stack) {
        return stack != null
                && !stack.isEmpty()
                && stack.is(Items.NETHERITE_CHESTPLATE)
                && "legendary_chestplate".equals(LegendaryRegistry.getLegendaryId(stack));
    }

    public static boolean isLegendaryLeggings(ItemStack stack) {
        return stack != null
                && !stack.isEmpty()
                && stack.is(Items.NETHERITE_LEGGINGS)
                && "legendary_leggings".equals(LegendaryRegistry.getLegendaryId(stack));
    }

    public static boolean isLegendaryBoots(ItemStack stack) {
        return stack != null
                && !stack.isEmpty()
                && stack.is(Items.NETHERITE_BOOTS)
                && "legendary_boots".equals(LegendaryRegistry.getLegendaryId(stack));
    }

    public static boolean isLegendarySword(ItemStack stack) {
        return stack != null
                && !stack.isEmpty()
                && stack.is(Items.NETHERITE_SWORD)
                && "legendary_sword".equals(LegendaryRegistry.getLegendaryId(stack));
    }

    public static boolean isLegendaryAxe(ItemStack stack) {
        return stack != null
                && !stack.isEmpty()
                && stack.is(Items.NETHERITE_AXE)
                && "legendary_axe".equals(LegendaryRegistry.getLegendaryId(stack));
    }

    public static boolean isLegendarySpear(ItemStack stack) {
        return stack != null
                && !stack.isEmpty()
                && stack.is(Items.NETHERITE_SPEAR)
                && "legendary_spear".equals(LegendaryRegistry.getLegendaryId(stack));
    }

    public static boolean isLegendaryMace(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.MACE)) {
            return false;
        }
        String id = LegendaryRegistry.getLegendaryId(stack);
        return "density_mace".equals(id)
                || "breach_mace".equals(id)
                || "god_mace".equals(id);
    }

    public static String getUltimateWeaponKey(ItemStack stack) {
        if (isLegendarySword(stack)) return "sword";
        if (isLegendaryAxe(stack)) return "axe";
        if (isLegendaryMace(stack)) return "mace";
        if (isLegendarySpear(stack)) return "spear";
        return "";
    }

    public static boolean isSpecialItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return !getCustomItemId(stack).isEmpty()
                || !LegendaryRegistry.getLegendaryId(stack).isEmpty()
                || LegendaryTrident.isLegendary(stack);
    }
}
