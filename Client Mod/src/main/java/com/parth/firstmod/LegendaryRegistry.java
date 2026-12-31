
package com.parth.firstmod;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class LegendaryRegistry extends SavedData {

    // New save format.
    private static final Codec<LegendaryRegistry> NEW_CODEC =
            RecordCodecBuilder.create(instance -> instance.group(

                    Codec.STRING.listOf()
                            .fieldOf("claimed_ids")
                            .forGetter(registry ->
                                    List.copyOf(registry.claimedIds)),

                    Codec.unboundedMap(Codec.STRING, Codec.STRING)
                            .fieldOf("owners")
                            .forGetter(registry ->
                                    Map.copyOf(registry.owners)),

                    Codec.unboundedMap(
                                    Codec.STRING,
                                    ItemStack.CODEC.listOf()
                            )
                            .fieldOf("pending_recovery")
                            .forGetter(LegendaryRegistry::copyPending),

                    Codec.BOOL.optionalFieldOf("recovery_spawn_set", false)
                            .forGetter(registry -> registry.recoverySpawnSet),

                    Codec.STRING.optionalFieldOf(
                                    "recovery_dimension", "minecraft:overworld")
                            .forGetter(registry -> registry.recoveryDimension),

                    Codec.DOUBLE.optionalFieldOf("recovery_x", 0.5)
                            .forGetter(registry -> registry.recoveryX),

                    Codec.DOUBLE.optionalFieldOf("recovery_y", 64.0)
                            .forGetter(registry -> registry.recoveryY),

                    Codec.DOUBLE.optionalFieldOf("recovery_z", 0.5)
                            .forGetter(registry -> registry.recoveryZ),

                    Codec.BOOL.optionalFieldOf("weapons_enabled", false)
                            .forGetter(registry -> registry.weaponsEnabled),

                    Codec.BOOL.optionalFieldOf("vanilla_upgrade_enabled", false)
                            .forGetter(registry -> registry.vanillaUpgradeEnabled),

                    Codec.BOOL.optionalFieldOf("vanilla_mace_enabled", false)
                            .forGetter(registry -> registry.vanillaMaceEnabled)

            ).apply(instance, LegendaryRegistry::new));

    // Supports worlds saved using the old claimed-ID-only format.
    private static final Codec<LegendaryRegistry> CODEC =
            Codec.either(
                    Codec.STRING.listOf(),
                    NEW_CODEC
            ).xmap(
                    either -> either.map(
                            LegendaryRegistry::fromLegacy,
                            registry -> registry
                    ),
                    registry -> Either.right(registry)
            );

    private static final SavedDataType<LegendaryRegistry> TYPE =
            new SavedDataType<>(
                    FirstMod.id("legendary_registry"),
                    LegendaryRegistry::new,
                    CODEC,
                    null
            );

    // Permanent claims.
    private final Set<String> claimedIds = new HashSet<>();

    // Legendary ID -> owner UUID.
    private final Map<String, String> owners = new HashMap<>();

    // Player UUID -> items waiting to be returned.
    private final Map<String, List<ItemStack>> pendingRecovery =
            new HashMap<>();

    // Admin-configured recovery location.
    private boolean recoverySpawnSet = false;
    private String recoveryDimension = "minecraft:overworld";

    private double recoveryX = 0.5;
    private double recoveryY = 64.0;
    private double recoveryZ = 0.5;

    // Admin feature toggles (default false to preserve existing behavior until enabled).
    private boolean weaponsEnabled = false;
    private boolean vanillaUpgradeEnabled = false;
    private boolean vanillaMaceEnabled = false;

    public LegendaryRegistry() {
    }

    private static LegendaryRegistry fromLegacy(List<String> ids) {
        LegendaryRegistry registry = new LegendaryRegistry();
        registry.claimedIds.addAll(ids);
        return registry;
    }

    private LegendaryRegistry(
            List<String> claimedIds,
            Map<String, String> owners,
            Map<String, List<ItemStack>> pendingRecovery,
            boolean recoverySpawnSet,
            String recoveryDimension,
            double recoveryX,
            double recoveryY,
            double recoveryZ,
            boolean weaponsEnabled,
            boolean vanillaUpgradeEnabled,
            boolean vanillaMaceEnabled
    ) {
        this.claimedIds.addAll(claimedIds);
        this.owners.putAll(owners);

        pendingRecovery.forEach((uuid, stacks) -> {
            List<ItemStack> copies = new ArrayList<>();

            for (ItemStack stack : stacks) {
                if (!stack.isEmpty()) {
                    copies.add(stack.copy());
                }
            }

            this.pendingRecovery.put(uuid, copies);
        });

        this.recoverySpawnSet = recoverySpawnSet;
        this.recoveryDimension = recoveryDimension;
        this.recoveryX = recoveryX;
        this.recoveryY = recoveryY;
        this.recoveryZ = recoveryZ;
        this.weaponsEnabled = weaponsEnabled;
        this.vanillaUpgradeEnabled = vanillaUpgradeEnabled;
        this.vanillaMaceEnabled = vanillaMaceEnabled;
    }

    private static Map<String, List<ItemStack>> copyPending(
            LegendaryRegistry registry
    ) {
        Map<String, List<ItemStack>> result = new HashMap<>();

        registry.pendingRecovery.forEach((uuid, stacks) -> {
            List<ItemStack> copies = new ArrayList<>();

            for (ItemStack stack : stacks) {
                if (!stack.isEmpty()) {
                    copies.add(stack.copy());
                }
            }

            result.put(uuid, copies);
        });

        return result;
    }

    // Get the world's persistent registry.
    public static LegendaryRegistry get(MinecraftServer server) {
        return server.overworld()
                .getDataStorage()
                .computeIfAbsent(TYPE);
    }

    // Check whether an item has already been claimed.
    public boolean isClaimed(String legendaryId) {
        return claimedIds.contains(legendaryId);
    }

    // Reset every legendary claim and its owner.
    public void resetAllClaims() {
        claimedIds.clear();
        owners.clear();
        setDirty();
    }

    // Reset only one legendary claim and its owner.
    public boolean resetClaim(String legendaryId) {
        boolean removed = claimedIds.remove(legendaryId);
        owners.remove(legendaryId);

        if (removed) {
            setDirty();
        }

        return removed;
    }

    // Claim an item and assign its original owner.
    public boolean claim(String legendaryId, UUID owner) {
        if (claimedIds.contains(legendaryId)) {
            return false;
        }

        claimedIds.add(legendaryId);

        if (owner != null) {
            owners.put(legendaryId, owner.toString());
        }

        setDirty();
        return true;
    }

    // Keep compatibility with the existing crafting mixin.
    public boolean claim(String legendaryId) {
        return claim(legendaryId, null);
    }

    // Change ownership after a PvP kill.
    public void setOwner(String legendaryId, UUID owner) {
        if (legendaryId == null || legendaryId.isBlank() || owner == null) {
            return;
        }

        String uuid = owner.toString();

        if (!uuid.equals(owners.get(legendaryId))) {
            owners.put(legendaryId, uuid);
            setDirty();
        }
    }

    // Get the current owner.
    public UUID getOwner(String legendaryId) {
        String uuid = owners.get(legendaryId);

        if (uuid == null) {
            return null;
        }

        try {
            return UUID.fromString(uuid);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    // Queue an item for its owner's next respawn.
    public void addPendingRecovery(UUID owner, ItemStack stack) {
        if (owner == null || stack == null || stack.isEmpty()) {
            return;
        }

        pendingRecovery
                .computeIfAbsent(owner.toString(), ignored -> new ArrayList<>())
                .add(stack.copy());

        setDirty();
    }

    // Retrieve and remove queued recovery items.
    public List<ItemStack> takePendingRecovery(UUID owner) {
        List<ItemStack> stacks =
                pendingRecovery.remove(owner.toString());

        if (stacks == null || stacks.isEmpty()) {
            return List.of();
        }

        setDirty();

        List<ItemStack> copies = new ArrayList<>();

        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                copies.add(stack.copy());
            }
        }

        return copies;
    }

    // Configure the admin recovery location.
    public void setRecoverySpawn(
            String dimension,
            double x,
            double y,
            double z
    ) {
        recoveryDimension = dimension;
        recoveryX = x;
        recoveryY = y;
        recoveryZ = z;
        recoverySpawnSet = true;

        setDirty();
    }

    public void clearRecoverySpawn() {
        recoverySpawnSet = false;
        setDirty();
    }

    public boolean hasRecoverySpawn() {
        return recoverySpawnSet;
    }

    public String getRecoveryDimension() {
        return recoveryDimension;
    }

    public double getRecoveryX() {
        return recoveryX;
    }

    public double getRecoveryY() {
        return recoveryY;
    }

    public double getRecoveryZ() {
        return recoveryZ;
    }

    public boolean areWeaponsEnabled() {
        return weaponsEnabled;
    }

    public void setWeaponsEnabled(boolean enabled) {
        if (this.weaponsEnabled != enabled) {
            this.weaponsEnabled = enabled;
            setDirty();
        }
    }

    public boolean isVanillaUpgradeEnabled() {
        return vanillaUpgradeEnabled;
    }

    public void setVanillaUpgradeEnabled(boolean enabled) {
        if (this.vanillaUpgradeEnabled != enabled) {
            this.vanillaUpgradeEnabled = enabled;
            setDirty();
        }
    }

    public boolean isVanillaMaceEnabled() {
        return vanillaMaceEnabled;
    }

    public void setVanillaMaceEnabled(boolean enabled) {
        if (this.vanillaMaceEnabled != enabled) {
            this.vanillaMaceEnabled = enabled;
            setDirty();
        }
    }

    // Read the unique legendary ID from an item.

    public static String getLegendaryId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }

        // Recognize the Legendary Trident.
        if (LegendaryTrident.isLegendary(stack)) {
            return "legendary_trident";
        }

        var customData = stack.get(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA
        );

        if (customData == null) {
            return "";
        }

        return customData.copyTag()
                .getStringOr("firstmod_legendary_id", "");
    }

}
