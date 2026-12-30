package com.parth.firstmod;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class WeaponUltimateNetworking {

    private WeaponUltimateNetworking() {}

    public static void initialize() {
        PayloadTypeRegistry.serverboundPlay().register(
                ActivateUltimatePayload.TYPE,
                ActivateUltimatePayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                SpearDashAttackPayload.TYPE,
                SpearDashAttackPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                MaceDoubleJumpPayload.TYPE,
                MaceDoubleJumpPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.clientboundPlay().register(
                SyncMythicsStatePayload.TYPE,
                SyncMythicsStatePayload.STREAM_CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                ActivateUltimatePayload.TYPE,
                (payload, context) -> context.server().execute(() -> {
                        FirstMod.LOGGER.debug("Received ActivateUltimatePayload from {}", context.player().getName().getString());
                        WeaponAbilitiesManager.handleUltimateActivation(context.player());
                })
        );
        ServerPlayNetworking.registerGlobalReceiver(
                SpearDashAttackPayload.TYPE,
                (payload, context) -> context.server().execute(() -> {
                        FirstMod.LOGGER.debug("Received SpearDashAttackPayload from {}", context.player().getName().getString());
                        WeaponAbilitiesManager.handleSpearDashAttack(context.player());
                })
        );
        ServerPlayNetworking.registerGlobalReceiver(
                MaceDoubleJumpPayload.TYPE,
                (payload, context) -> context.server().execute(() -> {
                        FirstMod.LOGGER.debug("Received MaceDoubleJumpPayload from {}", context.player().getName().getString());
                        WeaponAbilitiesManager.handleMaceDoubleJump(context.player());
                })
        );
    }

    public static void syncPlayerState(ServerPlayer player) {
        if (player == null || !ServerPlayNetworking.canSend(player, SyncMythicsStatePayload.TYPE)) {
            return;
        }
        MinecraftServer server = player.level().getServer();
        LegendaryRegistry registry = LegendaryRegistry.get(server);
        long now = server.getTickCount();
        ServerPlayNetworking.send(
                player,
                new SyncMythicsStatePayload(
                        registry.areWeaponsEnabled(),
                        WeaponAbilitiesManager.isSpearArmed(player),
                        WeaponAbilitiesManager.getCooldownEndTick(player.getUUID(), "sword"),
                        WeaponAbilitiesManager.getCooldownEndTick(player.getUUID(), "axe"),
                        WeaponAbilitiesManager.getCooldownEndTick(player.getUUID(), "mace"),
                        WeaponAbilitiesManager.getCooldownEndTick(player.getUUID(), "spear"),
                        now
                )
        );
    }

    public static void syncAllPlayers(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            syncPlayerState(player);
        }
    }

    public record ActivateUltimatePayload() implements CustomPacketPayload {
        public static final Type<ActivateUltimatePayload> TYPE =
                new Type<>(FirstMod.id("activate_ultimate"));

        public static final StreamCodec<RegistryFriendlyByteBuf, ActivateUltimatePayload> STREAM_CODEC =
                StreamCodec.unit(new ActivateUltimatePayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SpearDashAttackPayload() implements CustomPacketPayload {
        public static final Type<SpearDashAttackPayload> TYPE =
                new Type<>(FirstMod.id("spear_dash_attack"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SpearDashAttackPayload> STREAM_CODEC =
                StreamCodec.unit(new SpearDashAttackPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record MaceDoubleJumpPayload() implements CustomPacketPayload {
        public static final Type<MaceDoubleJumpPayload> TYPE =
                new Type<>(FirstMod.id("mace_double_jump"));

        public static final StreamCodec<RegistryFriendlyByteBuf, MaceDoubleJumpPayload> STREAM_CODEC =
                StreamCodec.unit(new MaceDoubleJumpPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SyncMythicsStatePayload(
            boolean weaponsEnabled,
            boolean spearArmed,
            long swordCooldownEnd,
            long axeCooldownEnd,
            long maceCooldownEnd,
            long spearCooldownEnd,
            long serverTick
    ) implements CustomPacketPayload {
        public static final Type<SyncMythicsStatePayload> TYPE =
                new Type<>(FirstMod.id("sync_state"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncMythicsStatePayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.BOOL, SyncMythicsStatePayload::weaponsEnabled,
                        ByteBufCodecs.BOOL, SyncMythicsStatePayload::spearArmed,
                        ByteBufCodecs.VAR_LONG, SyncMythicsStatePayload::swordCooldownEnd,
                        ByteBufCodecs.VAR_LONG, SyncMythicsStatePayload::axeCooldownEnd,
                        ByteBufCodecs.VAR_LONG, SyncMythicsStatePayload::maceCooldownEnd,
                        ByteBufCodecs.VAR_LONG, SyncMythicsStatePayload::spearCooldownEnd,
                        ByteBufCodecs.VAR_LONG, SyncMythicsStatePayload::serverTick,
                        SyncMythicsStatePayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
