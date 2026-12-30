
package com.parth.firstmod;

import com.google.gson.JsonParser;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.JsonOps;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class LegendarySpawnCommand {

    private LegendarySpawnCommand() {}

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {

                    dispatcher.register(
                            Commands.literal("mythics")
                                    .then(Commands.literal("ult")
                                            .executes(context -> {
                                                ServerPlayer player = context.getSource().getPlayerOrException();
                                                WeaponAbilitiesManager.handleCommandUltimate(player);
                                                return Command.SINGLE_SUCCESS;
                                            }))
                    );

                    dispatcher.register(
                            Commands.literal("Mythics")
                                    .then(Commands.literal("ult")
                                            .executes(context -> {
                                                ServerPlayer player = context.getSource().getPlayerOrException();
                                                WeaponAbilitiesManager.handleCommandUltimate(player);
                                                return Command.SINGLE_SUCCESS;
                                            }))
                                    .requires(Commands.hasPermission(
                                            new PermissionCheck.Require(
                                                    new Permission.HasCommandLevel(
                                                            PermissionLevel.byId(2)
                                                    )
                                            )
                                    ))

                                    // SET RECOVERY SPAWN
                                    .then(Commands.literal("set")
                                            .executes(LegendarySpawnCommand::setRecoverySpawn))

                                    .then(Commands.literal("setspawn")
                                            .executes(LegendarySpawnCommand::setRecoverySpawn))

                                    // RECOVER PENDING ITEMS
                                    .then(Commands.literal("recover")
                                            .executes(LegendarySpawnCommand::recoverPending))

                                    // SHOW RECOVERY SPAWN
                                    .then(Commands.literal("show")
                                            .executes(context -> {
                                                LegendaryRegistry registry =
                                                        LegendaryRegistry.get(
                                                                context.getSource().getServer()
                                                        );

                                                if (!registry.hasRecoverySpawn()) {
                                                    context.getSource().sendFailure(
                                                            Component.literal(
                                                                    "No The Mythics recovery location is configured."
                                                            )
                                                    );
                                                    return 0;
                                                }

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal(
                                                                "The Mythics recovery location: "
                                                                        + registry.getRecoveryDimension()
                                                                        + " | "
                                                                        + Math.round(registry.getRecoveryX())
                                                                        + ", "
                                                                        + Math.round(registry.getRecoveryY())
                                                                        + ", "
                                                                        + Math.round(registry.getRecoveryZ())
                                                        ),
                                                        false
                                                );

                                                return Command.SINGLE_SUCCESS;
                                            }))

                                    // CLEAR RECOVERY SPAWN
                                    .then(Commands.literal("clear")
                                            .executes(context -> {
                                                LegendaryRegistry registry =
                                                        LegendaryRegistry.get(
                                                                context.getSource().getServer()
                                                        );

                                                registry.clearRecoverySpawn();

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal(
                                                                "The Mythics recovery location cleared."
                                                        ),
                                                        true
                                                );

                                                return Command.SINGLE_SUCCESS;
                                            }))

                                    // GIVE ALL MOD ITEMS
                                    .then(Commands.literal("give")

                                            .then(Commands.literal("dragon_crown")
                                                    .executes(context -> give(context, "dragon_crown")))

                                            .then(Commands.literal("golden_head")
                                                    .executes(context -> give(context, "golden_head")))

                                            .then(Commands.literal("warden_heart")
                                                    .executes(context -> give(context, "warden_heart")))

                                            .then(Commands.literal("ravager_heart")
                                                    .executes(context -> give(context, "ravager_heart")))

                                            .then(Commands.literal("gale_heart")
                                                    .executes(context -> give(context, "gale_heart")))

                                            .then(Commands.literal("player_tracker")
                                                    .executes(context -> give(context, "player_tracker")))

                                            .then(Commands.literal("mythics_guide")
                                                    .executes(context -> give(context, "mythics_guide")))

                                            .then(Commands.literal("legendary_core")
                                                    .executes(context -> give(context, "legendary_core")))

                                            .then(Commands.literal("weapon_core")
                                                    .executes(context -> give(context, "weapon_core")))

                                            .then(Commands.literal("armor_core")
                                                    .executes(context -> give(context, "armor_core")))

                                            .then(Commands.literal("density_core")
                                                    .executes(context -> give(context, "density_core")))

                                            .then(Commands.literal("breach_core")
                                                    .executes(context -> give(context, "breach_core")))

                                            .then(Commands.literal("breeze_core")
                                                    .executes(context -> give(context, "breeze_core")))

                                            .then(Commands.literal("god_core")
                                                    .executes(context -> give(context, "god_core")))

                                            .then(Commands.literal("legendary_trident")
                                                    .executes(context -> give(context, "legendary_trident")))

                                            .then(Commands.literal("legendary_helmet")
                                                    .executes(context -> give(context, "legendary_helmet")))

                                            .then(Commands.literal("legendary_chestplate")
                                                    .executes(context -> give(context, "legendary_chestplate")))

                                            .then(Commands.literal("legendary_leggings")
                                                    .executes(context -> give(context, "legendary_leggings")))

                                            .then(Commands.literal("legendary_boots")
                                                    .executes(context -> give(context, "legendary_boots")))

                                            .then(Commands.literal("legendary_sword")
                                                    .executes(context -> give(context, "legendary_sword")))

                                            .then(Commands.literal("legendary_axe")
                                                    .executes(context -> give(context, "legendary_axe")))

                                            .then(Commands.literal("legendary_spear")
                                                    .executes(context -> give(context, "legendary_spear")))

                                            .then(Commands.literal("density_mace")
                                                    .executes(context -> give(context, "density_mace")))

                                            .then(Commands.literal("breach_mace")
                                                    .executes(context -> give(context, "breach_mace")))

                                            .then(Commands.literal("god_mace")
                                                    .executes(context -> give(context, "god_mace")))
                                    )

                                    // RESET ALL CLAIMS
                                    .then(Commands.literal("resetclaims")
                                            .executes(context -> {
                                                LegendaryRegistry registry =
                                                        LegendaryRegistry.get(
                                                                context.getSource().getServer()
                                                        );

                                                registry.resetAllClaims();

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal(
                                                                "All The Mythics claims have been reset!"
                                                        ),
                                                        true
                                                );

                                                return Command.SINGLE_SUCCESS;
                                            }))

                                    // RESET SPECIFIC CLAIM
                                    .then(Commands.literal("resetclaim")

                                            .then(Commands.literal("dragon_crown")
                                                    .executes(context -> resetClaim(context, "dragon_crown")))

                                            .then(Commands.literal("legendary_trident")
                                                    .executes(context -> resetClaim(context, "legendary_trident")))

                                            .then(Commands.literal("legendary_helmet")
                                                    .executes(context -> resetClaim(context, "legendary_helmet")))

                                            .then(Commands.literal("legendary_chestplate")
                                                    .executes(context -> resetClaim(context, "legendary_chestplate")))

                                            .then(Commands.literal("legendary_leggings")
                                                    .executes(context -> resetClaim(context, "legendary_leggings")))

                                            .then(Commands.literal("legendary_boots")
                                                    .executes(context -> resetClaim(context, "legendary_boots")))

                                            .then(Commands.literal("legendary_sword")
                                                    .executes(context -> resetClaim(context, "legendary_sword")))

                                            .then(Commands.literal("legendary_axe")
                                                    .executes(context -> resetClaim(context, "legendary_axe")))

                                            .then(Commands.literal("legendary_spear")
                                                    .executes(context -> resetClaim(context, "legendary_spear")))

                                            .then(Commands.literal("density_mace")
                                                    .executes(context -> resetClaim(context, "density_mace")))

                                            .then(Commands.literal("breach_mace")
                                                    .executes(context -> resetClaim(context, "breach_mace")))

                                            .then(Commands.literal("god_mace")
                                                    .executes(context -> resetClaim(context, "god_mace")))
                                    )

                                    // ADMIN FEATURE TOGGLES
                                    .then(Commands.literal("admin")
                                            .executes(LegendarySpawnCommand::showAdminStatus)
                                            .then(Commands.literal("status")
                                                    .executes(LegendarySpawnCommand::showAdminStatus))
                                            .then(Commands.literal("weapons")
                                                    .executes(LegendarySpawnCommand::showWeaponsStatus)
                                                    .then(Commands.literal("status")
                                                            .executes(LegendarySpawnCommand::showWeaponsStatus))
                                                    .then(Commands.literal("on")
                                                            .executes(context -> setWeaponsEnabled(context, true)))
                                                    .then(Commands.literal("off")
                                                            .executes(context -> setWeaponsEnabled(context, false))))
                                            .then(Commands.literal("armor-upgrade")
                                                    .executes(LegendarySpawnCommand::showArmorUpgradeStatus)
                                                    .then(Commands.literal("status")
                                                            .executes(LegendarySpawnCommand::showArmorUpgradeStatus))
                                                    .then(Commands.literal("on")
                                                            .executes(context -> setArmorUpgradeEnabled(context, true)))
                                                    .then(Commands.literal("off")
                                                            .executes(context -> setArmorUpgradeEnabled(context, false))))
                                    )
                    );
                }
        );
    }

    private static int showAdminStatus(CommandContext<CommandSourceStack> context) {
        LegendaryRegistry registry = LegendaryRegistry.get(context.getSource().getServer());
        String weaponsState = registry.areWeaponsEnabled() ? "ON" : "OFF";
        String armorState = registry.isArmorUpgradeEnabled() ? "ON" : "OFF";
        context.getSource().sendSuccess(
                () -> Component.literal(
                        "The Mythics Admin Settings — Weapons: " + weaponsState
                                + " | Armor-Upgrade: " + armorState
                ),
                false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int showWeaponsStatus(CommandContext<CommandSourceStack> context) {
        LegendaryRegistry registry = LegendaryRegistry.get(context.getSource().getServer());
        String state = registry.areWeaponsEnabled() ? "ON" : "OFF";
        context.getSource().sendSuccess(
                () -> Component.literal("Mythics Weapon Passives & Ultimates are currently " + state + "."),
                false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int setWeaponsEnabled(CommandContext<CommandSourceStack> context, boolean enabled) {
        var server = context.getSource().getServer();
        LegendaryRegistry registry = LegendaryRegistry.get(server);
        registry.setWeaponsEnabled(enabled);
        WeaponUltimateNetworking.syncAllPlayers(server);
        String state = enabled ? "ON" : "OFF";
        context.getSource().sendSuccess(
                () -> Component.literal("Mythics Weapon Passives & Ultimates set to " + state + "."),
                true
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int showArmorUpgradeStatus(CommandContext<CommandSourceStack> context) {
        LegendaryRegistry registry = LegendaryRegistry.get(context.getSource().getServer());
        String state = registry.isArmorUpgradeEnabled() ? "ON" : "OFF";
        context.getSource().sendSuccess(
                () -> Component.literal("Vanilla Diamond-to-Netherite Armor-Upgrade is currently " + state + "."),
                false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int setArmorUpgradeEnabled(CommandContext<CommandSourceStack> context, boolean enabled) {
        LegendaryRegistry registry = LegendaryRegistry.get(context.getSource().getServer());
        registry.setArmorUpgradeEnabled(enabled);
        String state = enabled ? "ON (vanilla Diamond-to-Netherite smithing allowed)" : "OFF (vanilla Diamond-to-Netherite smithing blocked)";
        context.getSource().sendSuccess(
                () -> Component.literal("Vanilla Diamond-to-Netherite Armor-Upgrade set to " + state + "."),
                true
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int setRecoverySpawn(CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();

        LegendaryRegistry registry =
                LegendaryRegistry.get(context.getSource().getServer());

        registry.setRecoverySpawn(
                player.level().dimension().identifier().toString(),
                player.getX(),
                player.getY(),
                player.getZ()
        );

        context.getSource().sendSuccess(
                () -> Component.literal("The Mythics recovery location saved!"),
                true
        );

        return Command.SINGLE_SUCCESS;
    }

    private static int recoverPending(CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();

        LegendaryRegistry registry =
                LegendaryRegistry.get(context.getSource().getServer());

        List<ItemStack> pending = registry.takePendingRecovery(player.getUUID());
        if (pending.isEmpty()) {
            context.getSource().sendFailure(
                    Component.literal("You have no pending The Mythics items to recover.")
            );
            return 0;
        }

        for (ItemStack stack : pending) {
            ItemStack remaining = stack.copy();
            player.getInventory().add(remaining);
            if (!remaining.isEmpty()) {
                ItemEntity dropped = new ItemEntity(
                        player.level(),
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        remaining
                );
                dropped.setDefaultPickUpDelay();
                player.level().addFreshEntity(dropped);
            }
        }

        context.getSource().sendSuccess(
                () -> Component.literal("Recovered " + pending.size() + " The Mythics item(s)."),
                true
        );

        return Command.SINGLE_SUCCESS;
    }

    private static int give(
            CommandContext<CommandSourceStack> context,
            String id
    ) throws com.mojang.brigadier.exceptions.CommandSyntaxException {

        ServerPlayer player =
                context.getSource().getPlayerOrException();

        if ("mythics_guide".equals(id)) {
            ItemStack guide = MythicsGuideBook.create();
            if (!player.getInventory().add(guide)) {
                context.getSource().sendFailure(
                        Component.literal("Your inventory is full. Make space first.")
                );
                return 0;
            }
            context.getSource().sendSuccess(
                    () -> Component.literal(
                            "Gave Mythics Guide to " + player.getName().getString() + "."
                    ),
                    true
            );
            return Command.SINGLE_SUCCESS;
        }

        if ("ravager_heart".equals(id)) {
            ItemStack heart = ModItems.createRavagerHeart();
            if (!player.getInventory().add(heart)) {
                context.getSource().sendFailure(
                        Component.literal("Your inventory is full. Make space first.")
                );
                return 0;
            }
            context.getSource().sendSuccess(
                    () -> Component.literal(
                            "Gave Ravager's Heart to " + player.getName().getString() + "."
                    ),
                    true
            );
            return Command.SINGLE_SUCCESS;
        }

        if ("gale_heart".equals(id)) {
            ItemStack heart = ModItems.createGaleHeart();
            if (!player.getInventory().add(heart)) {
                context.getSource().sendFailure(
                        Component.literal("Your inventory is full. Make space first.")
                );
                return 0;
            }
            context.getSource().sendSuccess(
                    () -> Component.literal(
                            "Gave Gale's Heart to " + player.getName().getString() + "."
                    ),
                    true
            );
            return Command.SINGLE_SUCCESS;
        }

        if ("player_tracker".equals(id)) {
            ItemStack tracker = ModItems.createPlayerTracker();
            if (!player.getInventory().add(tracker)) {
                context.getSource().sendFailure(
                        Component.literal("Your inventory is full. Make space first.")
                );
                return 0;
            }
            context.getSource().sendSuccess(
                    () -> Component.literal(
                            "Gave Player Tracker to " + player.getName().getString() + "."
                    ),
                    true
            );
            return Command.SINGLE_SUCCESS;
        }

        String itemJson = getLegendaryItemJson(id);

        if (itemJson == null) {
            context.getSource().sendFailure(
                    Component.literal("Unknown Legendary item: " + id)
            );
            return 0;
        }

        ItemStack stack;

        try {
            stack = ItemStack.CODEC.parse(
                    context.getSource()
                            .getServer()
                            .registryAccess()
                            .createSerializationContext(JsonOps.INSTANCE),
                    JsonParser.parseString(itemJson)
            ).getOrThrow();

        } catch (Exception exception) {
            context.getSource().sendFailure(
                    Component.literal(
                            "Could not create Legendary item: " + id
                    )
            );

            exception.printStackTrace();
            return 0;
        }

        if (stack.isEmpty()) {
            context.getSource().sendFailure(
                    Component.literal("Could not create Legendary item: " + id)
            );
            return 0;
        }

        if (!player.getInventory().add(stack)) {
            context.getSource().sendFailure(
                    Component.literal("Your inventory is full. Make space first.")
            );
            return 0;
        }

        context.getSource().sendSuccess(
                () -> Component.literal(
                        "Gave Legendary " + id + " to "
                                + player.getName().getString() + "."
                ),
                true
        );

        return Command.SINGLE_SUCCESS;
    }

    private static String getLegendaryItemJson(String id) {

        return switch (id) {

            case "dragon_crown" -> """
                    {
                      "id": "minecraft:netherite_helmet",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Dragon Crown",
                          "color": "gold",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Grants +10 bonus hearts and enhances other legendary armor.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["dragon_crown"]
                        },
                        "minecraft:equippable": {
                          "slot": "head",
                          "equip_sound": "minecraft:item.armor.equip_netherite",
                          "asset_id": "firstmod:dragon_crown"
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:custom_data": {
                          "firstmod_item": "dragon_crown",
                          "firstmod_legendary_id": "dragon_crown"
                        }
                      }
                    }
                    """;

            case "golden_head" -> """
                    {
                      "id": "minecraft:player_head",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Golden Head",
                          "color": "gold",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Consume for Regeneration II, Absorption II, and Speed II.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["golden_head"]
                        },
                        "minecraft:food": {
                          "nutrition": 4,
                          "saturation": 9.6,
                          "can_always_eat": true
                        },
                        "minecraft:consumable": {
                          "consume_seconds": 1.6,
                          "animation": "eat",
                          "sound": "minecraft:entity.generic.eat",
                          "has_consume_particles": true,
                          "on_consume_effects": [
                            {
                              "type": "minecraft:apply_effects",
                              "effects": [
                                {"id": "minecraft:regeneration", "duration": 200, "amplifier": 1},
                                {"id": "minecraft:absorption", "duration": 2400, "amplifier": 1},
                                {"id": "minecraft:speed", "duration": 100, "amplifier": 1}
                              ]
                            }
                          ]
                        },
                        "minecraft:profile": {
                          "texture": "firstmod:entity/golden_head",
                          "model": "wide"
                        },
                        "minecraft:custom_data": {
                          "firstmod_item": "golden_head"
                        }
                      }
                    }
                    """;

            case "warden_heart" -> """
                    {
                      "id": "minecraft:disc_fragment_5",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Warden's Heart",
                          "color": "dark_purple",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Rare drop from the Warden. Used to craft Armor Core.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["warden_heart"]
                        },
                        "minecraft:enchantment_glint_override": true,
                        "minecraft:custom_data": {
                          "firstmod_item": "warden_heart"
                        }
                      }
                    }
                    """;

            case "legendary_core" -> """
                    {
                      "id": "minecraft:netherite_ingot",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Legendary Core",
                          "color": "#FFE066",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "A core infused with legendary power.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["legendary_core"]
                        },
                        "minecraft:enchantment_glint_override": true,
                        "minecraft:custom_data": {
                          "firstmod_item": "legendary_core"
                        }
                      }
                    }
                    """;

            case "weapon_core" -> """
                    {
                      "id": "minecraft:blaze_rod",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Weapon Core",
                          "color": "red",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Used to craft powerful legendary weapons.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["weapon_core"]
                        },
                        "minecraft:enchantment_glint_override": true,
                        "minecraft:custom_data": {
                          "firstmod_item": "weapon_core"
                        }
                      }
                    }
                    """;

            case "armor_core" -> """
                    {
                      "id": "minecraft:diamond",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Armor Core",
                          "color": "aqua",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Used to craft legendary armor.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["armor_core"]
                        },
                        "minecraft:enchantment_glint_override": true,
                        "minecraft:custom_data": {
                          "firstmod_item": "armor_core"
                        }
                      }
                    }
                    """;

            case "density_core" -> """
                    {
                      "id": "minecraft:heavy_core",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Density Core",
                          "color": "dark_purple",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Used to unlock the powerful Density enchantment upgrade.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["density_core"]
                        },
                        "minecraft:enchantment_glint_override": true,
                        "minecraft:custom_data": {
                          "firstmod_item": "density_core"
                        }
                      }
                    }
                    """;

            case "breach_core" -> """
                    {
                      "id": "minecraft:echo_shard",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Breach Core",
                          "color": "dark_aqua",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Used to unlock the powerful Breach enchantment upgrade.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["breach_core"]
                        },
                        "minecraft:enchantment_glint_override": true,
                        "minecraft:custom_data": {
                          "firstmod_item": "breach_core"
                        }
                      }
                    }
                    """;

            case "breeze_core" -> """
                    {
                      "id": "minecraft:breeze_rod",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Breeze Core",
                          "color": "#7FFFD4",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "A core charged with wind energy.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["breeze_core"]
                        },
                        "minecraft:enchantment_glint_override": true,
                        "minecraft:custom_data": {
                          "firstmod_item": "breeze_core"
                        }
                      }
                    }
                    """;

            case "god_core" -> """
                    {
                      "id": "minecraft:nether_star",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "God Core",
                          "color": "light_purple",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Used to craft the most powerful legendary equipment.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:custom_model_data": {
                          "strings": ["god_core"]
                        },
                        "minecraft:enchantment_glint_override": true,
                        "minecraft:custom_data": {
                          "firstmod_item": "god_core"
                        }
                      }
                    }
                    """;


            case "legendary_trident" -> """
        {
          "id": "minecraft:trident",
          "count": 1,
          "components": {
            "minecraft:custom_name": {
              "text": "Legendary Trident",
              "color": "#00E5FF",
              "italic": false
            },
            "minecraft:lore": [
              {
                "text": "Riptide works without water or rain.",
                "color": "gray",
                "italic": false
              },
              {
                "text": "Impaling V adds melee damage.",
                "color": "gray",
                "italic": false
              },
              {
                "text": "Attacking enemies in water deals critical hits.",
                "color": "gray",
                "italic": false
              }
            ],
            "minecraft:custom_data": {
              "firstmod_legendary_trident": 1,
              "firstmod_legendary_id": "legendary_trident"
            },
            "minecraft:enchantments": {
              "minecraft:impaling": 5,
              "minecraft:riptide": 3,
              "minecraft:unbreaking": 3
            },
            "minecraft:unbreakable": {},
            "minecraft:damage_resistant": {
              "types": "#firstmod:legendary_resistant"
            }
          }
        }
        """;


            case "legendary_helmet" -> """
                    {
                      "id": "minecraft:netherite_helmet",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Legendary Helmet",
                          "color": "#55AAFF",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "No individual ability. Combine with a Dragon Egg to craft Dragon Crown.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:protection": 5
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "legendary_helmet"
                        }
                      }
                    }
                    """;

            case "legendary_chestplate" -> """
                    {
                      "id": "minecraft:netherite_chestplate",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Legendary Chestplate",
                          "color": "#3B82F6",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Grants Strength I. Upgraded to Strength II with Dragon Crown.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:protection": 5
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "legendary_chestplate"
                        }
                      }
                    }
                    """;

            case "legendary_leggings" -> """
                    {
                      "id": "minecraft:netherite_leggings",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Legendary Leggings",
                          "color": "#6366F1",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Grants Speed I. Upgraded to Speed II with Dragon Crown.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:protection": 5
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "legendary_leggings"
                        }
                      }
                    }
                    """;

            case "legendary_boots" -> """
                    {
                      "id": "minecraft:netherite_boots",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Legendary Boots",
                          "color": "#38BDF8",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Reduces fall damage by 50%. Upgraded to 75% with Dragon Crown.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:protection": 5
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "legendary_boots"
                        }
                      }
                    }
                    """;

            case "legendary_sword" -> """
                    {
                      "id": "minecraft:netherite_sword",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Legendary Sword",
                          "color": "#FF4D4D",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Passive: 10% chance to apply Wither II.",
                            "color": "gray",
                            "italic": false
                          },
                          {
                            "text": "Ultimate: Heart Steal - drains 2 hearts over 10s and heals you.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:sharpness": 6
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "legendary_sword"
                        }
                      }
                    }
                    """;

            case "legendary_axe" -> """
                    {
                      "id": "minecraft:netherite_axe",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Legendary Axe",
                          "color": "#FF7A00",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Passive: 10% chance to ignore 50% of the target's armor.",
                            "color": "gray",
                            "italic": false
                          },
                          {
                            "text": "Ultimate: Stuns the target for 10 seconds.",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:sharpness": 6
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "legendary_axe"
                        }
                      }
                    }
                    """;

            case "legendary_spear" -> """
                    {
                      "id": "minecraft:netherite_spear",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Legendary Spear",
                          "color": "#10B981",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Passive: Reduces Lunge hunger cost from 3 bars to 1.5.",
                            "color": "gray",
                            "italic": false
                          },
                          {
                            "text": "Ultimate: Impaling Rush - forward dash with impact-based damage (60s cooldown).",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:sharpness": 6,
                          "minecraft:lunge": 3
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "legendary_spear"
                        }
                      }
                    }
                    """;

            case "density_mace" -> """
                    {
                      "id": "minecraft:mace",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Density Mace",
                          "color": "#A855F7",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Ultimate: Double-tap SPACE or /mythics ult to launch ~10 blocks upward (60s cooldown).",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:density": 6
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "density_mace"
                        }
                      }
                    }
                    """;

            case "breach_mace" -> """
                    {
                      "id": "minecraft:mace",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "Breach Mace",
                          "color": "#14B8A6",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Ultimate: Double-tap SPACE or /mythics ult to launch ~10 blocks upward (60s cooldown).",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:breach": 5
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "breach_mace"
                        }
                      }
                    }
                    """;

            case "god_mace" -> """
                    {
                      "id": "minecraft:mace",
                      "count": 1,
                      "components": {
                        "minecraft:custom_name": {
                          "text": "God Mace",
                          "color": "#F43F5E",
                          "italic": false
                        },
                        "minecraft:lore": [
                          {
                            "text": "Ultimate: Double-tap SPACE or /mythics ult to launch ~10 blocks upward (60s cooldown).",
                            "color": "gray",
                            "italic": false
                          }
                        ],
                        "minecraft:enchantments": {
                          "minecraft:density": 5,
                          "minecraft:breach": 4
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "god_mace"
                        }
                      }
                    }
                    """;

            default -> null;
        };
    }

    private static int resetClaim(
            CommandContext<CommandSourceStack> context,
            String item
    ) {
        LegendaryRegistry registry =
                LegendaryRegistry.get(context.getSource().getServer());

        if (!registry.resetClaim(item)) {
            context.getSource().sendFailure(
                    Component.literal("No existing claim found for " + item)
            );

            return 0;
        }

        context.getSource().sendSuccess(
                () -> Component.literal(
                        "Successfully reset claim: " + item
                ),
                true
        );

        return Command.SINGLE_SUCCESS;
    }
}
