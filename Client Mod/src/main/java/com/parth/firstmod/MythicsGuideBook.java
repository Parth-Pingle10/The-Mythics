package com.parth.firstmod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.List;

public final class MythicsGuideBook {

    private MythicsGuideBook() {}

    public static ItemStack create() {
        List<Filterable<Component>> pages = List.of(
                Filterable.passThrough(buildTocPage()),
                Filterable.passThrough(buildGettingStartedPage()),
                Filterable.passThrough(buildWeaponCorePage()),
                Filterable.passThrough(buildArmorCorePage()),
                Filterable.passThrough(buildDensityCorePage()),
                Filterable.passThrough(buildBreachCorePage()),
                Filterable.passThrough(buildGodCorePage()),
                Filterable.passThrough(buildArmorPage1()),
                Filterable.passThrough(buildArmorPage2()),
                Filterable.passThrough(buildWeaponsPage()),
                Filterable.passThrough(buildSpecialItemsPage1()),
                Filterable.passThrough(buildSpecialItemsPage2()),
                Filterable.passThrough(buildCommandsPage())
        );

        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(
                DataComponents.WRITTEN_BOOK_CONTENT,
                new WrittenBookContent(
                        Filterable.passThrough("Mythics Guide"),
                        "The Mythics",
                        0,
                        pages,
                        true
                )
        );
        book.set(
                DataComponents.CUSTOM_NAME,
                Component.literal("Mythics Guide")
                        .withStyle(s -> s.withColor(ChatFormatting.GOLD).withItalic(false))
        );
        book.set(
                DataComponents.LORE,
                new ItemLore(List.of(
                        Component.literal("Right-click to read The Mythics guide.")
                                .withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))
                ))
        );
        book.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);

        CompoundTag tag = new CompoundTag();
        tag.putString(ModItems.CUSTOM_ITEM_TAG, "mythics_guide");
        book.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

        return book;
    }

    private static Component buildTocPage() {
        return Component.empty()
                .append(heading("The Mythics Guide\n\n"))
                .append(text("Click a section:\n\n", ChatFormatting.DARK_GRAY))
                .append(tocLink("1. Getting Started", 2, "Overview & progression"))
                .append(tocLink("2. Cores & Crafting", 3, "All 5 Core recipes"))
                .append(tocLink("3. Legendary Armor", 8, "Armor & Dragon Crown"))
                .append(tocLink("4. Legendary Weapons", 10, "Trident & weapons"))
                .append(tocLink("5. Special Items", 11, "Warden's Heart & Heads"))
                .append(tocLink("6. Admin Commands", 13, "Operator /Mythics commands"));
    }

    private static Component buildGettingStartedPage() {
        return Component.empty()
                .append(heading("A. Getting Started\n\n"))
                .append(body("The Mythics adds unique legendary gear forged from rare Cores.\n\n"))
                .append(body("Each legendary item can only be crafted once per world.\n\n"))
                .append(body("1. Hunt players for unique Player Heads.\n"))
                .append(body("2. Slay Wardens for Warden's Heart.\n"))
                .append(body("3. Craft Cores to forge legendary gear."));
    }

    private static Component buildWeaponCorePage() {
        return Component.empty()
                .append(colored("B. Weapon Core\n", ChatFormatting.RED, true))
                .append(body("Crafts Legendary Sword, Axe, and Spear.\n\n"))
                .append(gridRow("P", "S", "P"))
                .append(gridRow("D", "N", "D"))
                .append(gridRow("P", "S", "P"))
                .append(body("\nP: 4 Unique Player Heads\nS: Wither Skeleton Skull\nD: Diamond Block\nN: Netherite Ingot"));
    }

    private static Component buildArmorCorePage() {
        return Component.empty()
                .append(colored("B. Armor Core\n", ChatFormatting.DARK_AQUA, true))
                .append(body("Crafts Legendary Helmet, Chest, Legs, and Boots.\n\n"))
                .append(gridRow("E", "P", "E"))
                .append(gridRow("P", "W", "P"))
                .append(gridRow("E", "P", "E"))
                .append(body("\nE: Echo Shard\nP: 4 Unique Player Heads\nW: Warden's Heart"));
    }

    private static Component buildDensityCorePage() {
        return Component.empty()
                .append(colored("B. Density Core\n", ChatFormatting.DARK_PURPLE, true))
                .append(body("Crafts Density Mace & God Mace.\n\n"))
                .append(gridRow("D", "P", "D"))
                .append(gridRow("O", "H", "O"))
                .append(gridRow("P", "N", "P"))
                .append(body("\nD: Density V Book\nP: 3 Unique Player Heads\nO: Ominous Trial Key\nH: Heavy Core\nN: Netherite Ingot"));
    }

    private static Component buildBreachCorePage() {
        return Component.empty()
                .append(colored("B. Breach Core\n", ChatFormatting.DARK_AQUA, true))
                .append(body("Crafts Breach Mace & God Mace.\n\n"))
                .append(gridRow("D", "P", "D"))
                .append(gridRow("O", "H", "O"))
                .append(gridRow("P", "N", "P"))
                .append(body("\nD: Breach IV Book\nP: 3 Unique Player Heads\nO: Ominous Trial Key\nH: Heavy Core\nN: Netherite Ingot"));
    }

    private static Component buildGodCorePage() {
        return Component.empty()
                .append(colored("B. God Core\n", ChatFormatting.LIGHT_PURPLE, true))
                .append(body("Crafts the God Mace (Density V + Breach IV).\n\n"))
                .append(gridRow("N", "P", "N"))
                .append(gridRow("A", "E", "A"))
                .append(gridRow("P", "D", "P"))
                .append(body("\nN: Nether Star\nP: 3 Unique Heads\nA: Enchanted Gapples\nE: Netherite Block\nD: Dragon's Breath"));
    }

    private static Component buildArmorPage1() {
        return Component.empty()
                .append(heading("C. Legendary Armor\n\n"))
                .append(body("Helmet: No solo power. Combine with Dragon Egg for Dragon Crown.\n\n"))
                .append(body("Chestplate: Strength I (Strength II with Crown).\n\n"))
                .append(body("Leggings: Speed I (Speed II with Crown).\n\n"))
                .append(body("Boots: 50% less fall damage (75% with Crown)."));
    }

    private static Component buildArmorPage2() {
        return Component.empty()
                .append(colored("C. Dragon Crown\n\n", ChatFormatting.GOLD, true))
                .append(body("Craft: Netherite Helmet + Dragon Egg (keeps enchantments).\n\n"))
                .append(body("- Grants +10 bonus hearts independently.\n"))
                .append(body("- Upgrades Chest, Legs, and Boots.\n"))
                .append(body("- Does not grant Strength, Speed, or fall reduction alone."));
    }

    private static Component buildWeaponsPage() {
        return Component.empty()
                .append(colored("D. Legendary Weapons\n\n", ChatFormatting.DARK_AQUA, true))
                .append(body("Legendary Trident:\n"))
                .append(body("- Riptide works without water or rain.\n"))
                .append(body("- Impaling V adds melee damage.\n"))
                .append(body("- Critical hits on wet targets.\n\n"))
                .append(body("Plus: Sharpness VI Sword/Axe/Spear & Maces."));
    }

    private static Component buildSpecialItemsPage1() {
        return Component.empty()
                .append(heading("E. Special Items\n\n"))
                .append(colored("Warden's Heart\n", ChatFormatting.DARK_PURPLE, true))
                .append(body("75% Warden drop. Crafts Armor Core.\n\n"))
                .append(colored("Ravager's Heart\n", ChatFormatting.DARK_RED, true))
                .append(body("15% Ravager drop (Saddle). Crafts Axe.\n\n"))
                .append(colored("Gale's Heart\n", ChatFormatting.AQUA, true))
                .append(body("20% Breeze drop (Wind Charge). Crafts Spear."));
    }

    private static Component buildSpecialItemsPage2() {
        return Component.empty()
                .append(colored("E. Golden Head\n\n", ChatFormatting.GOLD, true))
                .append(body("Effects: Regen II (10s), Absorption II (2m), Speed II (5s).\n\n"))
                .append(body("Craft 1: 8 Gold Ingots around 1 Player Head.\n\n"))
                .append(body("Craft 3 (3x3 only): 8 Gold Ingots around any 1 Core."));
    }

    private static Component buildCommandsPage() {
        return Component.empty()
                .append(heading("F. Admin Commands\n\n"))
                .append(body("Requires Operator (Lv 2):\n\n"))
                .append(body("/Mythics give <item>\n"))
                .append(body("/Mythics setspawn | set\n"))
                .append(body("/Mythics show | clear\n"))
                .append(body("/Mythics recover\n"))
                .append(body("/Mythics resetclaims\n"))
                .append(body("/Mythics resetclaim <id>"));
    }

    private static MutableComponent heading(String s) {
        return Component.literal(s).withStyle(ChatFormatting.DARK_BLUE, ChatFormatting.BOLD);
    }

    private static MutableComponent colored(String s, ChatFormatting color, boolean bold) {
        MutableComponent comp = Component.literal(s).withStyle(color);
        return bold ? comp.withStyle(ChatFormatting.BOLD) : comp;
    }

    private static MutableComponent text(String s, ChatFormatting color) {
        return Component.literal(s).withStyle(color);
    }

    private static MutableComponent body(String s) {
        return Component.literal(s).withStyle(ChatFormatting.BLACK);
    }

    private static MutableComponent gridRow(String a, String b, String c) {
        return Component.literal("   [ " + a + " | " + b + " | " + c + " ]\n")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD);
    }

    private static MutableComponent tocLink(String label, int page, String tooltip) {
        return Component.literal(label + "\n").withStyle(style -> style
                .withColor(ChatFormatting.DARK_BLUE)
                .withUnderlined(true)
                .withClickEvent(new ClickEvent.ChangePage(page))
                .withHoverEvent(new HoverEvent.ShowText(Component.literal(tooltip))));
    }
}
