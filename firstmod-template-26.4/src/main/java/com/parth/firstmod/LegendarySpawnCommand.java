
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
import net.minecraft.world.item.ItemStack;

public final class LegendarySpawnCommand {

    private LegendarySpawnCommand() {}

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {

                    dispatcher.register(
                            Commands.literal("legendaryspawn")
                                    .requires(Commands.hasPermission(
                                            new PermissionCheck.Require(
                                                    new Permission.HasCommandLevel(
                                                            PermissionLevel.byId(2)
                                                    )
                                            )
                                    ))

                                    // SET RECOVERY SPAWN
                                    .then(Commands.literal("set")
                                            .executes(context -> {
                                                ServerPlayer player =
                                                        context.getSource().getPlayerOrException();

                                                LegendaryRegistry registry =
                                                        LegendaryRegistry.get(
                                                                context.getSource().getServer()
                                                        );

                                                registry.setRecoverySpawn(
                                                        player.level().dimension().identifier().toString(),
                                                        player.getX(),
                                                        player.getY(),
                                                        player.getZ()
                                                );

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal(
                                                                "Legendary recovery location saved!"
                                                        ),
                                                        true
                                                );

                                                return Command.SINGLE_SUCCESS;
                                            }))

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
                                                                    "No legendary recovery location is configured."
                                                            )
                                                    );
                                                    return 0;
                                                }

                                                context.getSource().sendSuccess(
                                                        () -> Component.literal(
                                                                "Recovery location: "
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
                                                                "Legendary recovery location cleared."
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
                                                                "All legendary claims have been reset!"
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
                    );
                }
        );
    }

    private static int give(
            CommandContext<CommandSourceStack> context,
            String id
    ) throws com.mojang.brigadier.exceptions.CommandSyntaxException {

        ServerPlayer player =
                context.getSource().getPlayerOrException();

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
                      "id": "firstmod:dragon_crown",
                      "count": 1,
                      "components": {
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "dragon_crown"
                        }
                      }
                    }
                    """;

            case "golden_head" -> """
                    {
                      "id": "firstmod:golden_head",
                      "count": 1
                    }
                    """;

            case "legendary_core" -> """
                    {"id":"firstmod:legendary_core","count":1}
                    """;

            case "weapon_core" -> """
                    {"id":"firstmod:weapon_core","count":1}
                    """;

            case "armor_core" -> """
                    {"id":"firstmod:armor_core","count":1}
                    """;

            case "density_core" -> """
                    {"id":"firstmod:density_core","count":1}
                    """;

            case "breach_core" -> """
                    {"id":"firstmod:breach_core","count":1}
                    """;

            case "god_core" -> """
                    {"id":"firstmod:god_core","count":1}
                    """;

            case "legendary_trident" -> """
                    {
                      "id": "firstmod:legendary_trident",
                      "count": 1,
                      "components": {
                        "minecraft:enchantments": {
                          "minecraft:impaling": 5,
                          "minecraft:unbreaking": 3
                        },
                        "minecraft:unbreakable": {},
                        "minecraft:damage_resistant": {
                          "types": "#minecraft:is_explosion"
                        },
                        "minecraft:custom_data": {
                          "firstmod_legendary_id": "legendary_trident"
                        }
                      }
                    }
                    """;

            case "legendary_helmet" -> """
                    {
                      "id": "minecraft:netherite_helmet",
                      "count": 1,
                      "components": {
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
