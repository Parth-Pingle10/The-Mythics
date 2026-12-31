package com.parth.firstmod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class WeaponAbilitiesManager {

    private WeaponAbilitiesManager() {
    }

    public static final long COOLDOWN_TICKS = 60L * 20L; // 60 seconds
    public static final int REQUIRED_HITS = 15;
    public static final int SWORD_REQUIRED_HITS = 20;
    public static final long INACTIVITY_RESET_TICKS = 30L * 20L; // 30 seconds

    private static final int SWORD_STEAL_DURATION_TICKS = 30 * 20; // 30 seconds
    private static final float SWORD_STEAL_AMOUNT = 4.0F; // 2 hearts
    private static final Identifier HEART_STEAL_HEALTH_ID = FirstMod.id("heart_steal_health");

    private static final int AXE_STUN_TICKS = 200; // 10 seconds

    private static final double MACE_LAUNCH_Y_VELOCITY = 1.25; // ~10 blocks upward
    private static final double SPEAR_DASH_MAX_DISTANCE = 15.0;
    private static final double SPEAR_DASH_SPEED_PER_TICK = 2.5; // 6 ticks = 15.0 blocks
    private static final double SPEAR_DASH_STEP = 0.25;
    private static final int SPEAR_DASH_MAX_TICKS = 7;
    private static final float SPEAR_DASH_RAW_DAMAGE = 17.5F; // ~6 HP vs full unenchanted Netherite

    private static final Map<UUID, Map<String, Long>> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Set<String>> COOLDOWN_READY_PENDING = new HashMap<>();
    private static final Map<UUID, ChargeState> CHARGE_STATES = new HashMap<>();
    private static final Map<UUID, DrainEffect> ACTIVE_DRAINS = new HashMap<>();
    private static final Map<UUID, Long> STUNNED_ENTITIES = new HashMap<>();
    private static final Map<UUID, Long> ACTIVE_MACE_JUMPS = new HashMap<>();
    private static final Map<UUID, SpearDashState> ACTIVE_SPEAR_DASHES = new HashMap<>();
    private static final Map<UUID, Long> LAST_LIGHTNING_TICK = new HashMap<>();
    private static final Map<UUID, Long> LAST_MELEE_HIT_TICK = new HashMap<>();
    private static final Map<UUID, Integer> PENDING_JOIN_SYNC = new HashMap<>();

    private static final class SpearDashState {
        final Vec3 direction;
        double distanceTravelled = 0.0;
        int ticksElapsed = 0;
        boolean hitDealt = false;

        SpearDashState(Vec3 direction) {
            this.direction = direction;
        }
    }

    private static final class ChargeState {
        int swordHits = 0;
        long swordInactivityDeadline = 0L;
        boolean swordReady = false;
        boolean swordArmed = false;

        int axeHits = 0;
        long axeInactivityDeadline = 0L;
        boolean axeReady = false;
        boolean axeArmed = false;

        boolean spearArmed = false;
    }

    private record DrainEffect(
            UUID casterId,
            long endTick,
            float targetRemoved,
            float casterGained) {
    }

    public static void initialize() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer joined = handler.getPlayer();
            WeaponUltimateNetworking.syncPlayerState(joined);
            // Retry state sync a few ticks later on dedicated servers in case channel
            // registration completes after JOIN
            PENDING_JOIN_SYNC.put(joined.getUUID(), 5);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer disconnected = handler.getPlayer();
            UUID id = disconnected.getUUID();
            ACTIVE_MACE_JUMPS.remove(id);
            ACTIVE_SPEAR_DASHES.remove(id);
            PENDING_JOIN_SYNC.remove(id);
            AttributeInstance maxHealth = disconnected.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null && maxHealth.removeModifier(HEART_STEAL_HEALTH_ID)) {
                if (disconnected.getHealth() > disconnected.getMaxHealth()) {
                    disconnected.setHealth(disconnected.getMaxHealth());
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            COOLDOWNS.clear();
            COOLDOWN_READY_PENDING.clear();
            CHARGE_STATES.clear();
            ACTIVE_DRAINS.clear();
            STUNNED_ENTITIES.clear();
            ACTIVE_MACE_JUMPS.clear();
            ACTIVE_SPEAR_DASHES.clear();
            LAST_LIGHTNING_TICK.clear();
            LAST_MELEE_HIT_TICK.clear();
            PENDING_JOIN_SYNC.clear();
        });

        ServerTickEvents.END_SERVER_TICK.register(WeaponAbilitiesManager::tick);
    }

    private static ChargeState getCharge(UUID playerId) {
        return CHARGE_STATES.computeIfAbsent(playerId, ignored -> new ChargeState());
    }

    public static boolean isSpearArmed(ServerPlayer player) {
        if (player == null)
            return false;
        ChargeState state = CHARGE_STATES.get(player.getUUID());
        return state != null && state.spearArmed;
    }

    public static boolean isDashingWithSpear(ServerPlayer player) {
        return player != null && ACTIVE_SPEAR_DASHES.containsKey(player.getUUID());
    }

    public static long getCooldownEndTick(UUID playerId, String weaponKey) {
        Map<String, Long> map = COOLDOWNS.get(playerId);
        if (map == null) {
            return 0L;
        }
        return map.getOrDefault(weaponKey, 0L);
    }

    public static boolean isStunned(LivingEntity entity, long currentTick) {
        Long until = STUNNED_ENTITIES.get(entity.getUUID());
        if (until == null) {
            return false;
        }
        if (currentTick >= until) {
            STUNNED_ENTITIES.remove(entity.getUUID());
            return false;
        }
        return true;
    }

    private static void sendPrivate(ServerPlayer player, String message) {
        if (player != null) {
            player.sendSystemMessage(Component.literal(message));
        }
    }

    private static boolean isOnCooldown(ServerPlayer player, String weaponKey, String label) {
        long now = player.level().getServer().getTickCount();
        long end = getCooldownEndTick(player.getUUID(), weaponKey);
        if (now < end) {
            long remainingSeconds = (end - now + 19L) / 20L;
            sendPrivate(player, "§6[Mythics] §e" + label + ": " + remainingSeconds + "s");
            return true;
        }
        return false;
    }

    private static void startCooldown(ServerPlayer player, String weaponKey) {
        long end = player.level().getServer().getTickCount() + COOLDOWN_TICKS;
        COOLDOWNS.computeIfAbsent(player.getUUID(), ignored -> new HashMap<>())
                .put(weaponKey, end);
        COOLDOWN_READY_PENDING.computeIfAbsent(player.getUUID(), ignored -> new HashSet<>())
                .add(weaponKey);
        WeaponUltimateNetworking.syncPlayerState(player);
    }

    // Keybind (R) handler: Sword, Axe, and Spear arming only. Mace uses double-tap
    // SPACE.
    public static void handleUltimateActivation(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        MinecraftServer server = player.level().getServer();
        if (!LegendaryRegistry.get(server).areWeaponsEnabled()) {
            FirstMod.LOGGER.info("Ultimate activation rejected for {}: weapons admin toggle is OFF.",
                    player.getName().getString());
            sendPrivate(player, "§6[Mythics] §7Weapons disabled.");
            return;
        }

        if (isStunned(player, server.getTickCount())) {
            sendPrivate(player, "§6[Mythics] §cStunned!");
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (ModItems.isLegendarySword(held)) {
            armSwordUltimate(player);
        } else if (ModItems.isLegendaryAxe(held)) {
            armAxeUltimate(player);
        } else if (ModItems.isLegendarySpear(held)) {
            armSpearUltimate(player);
        }
    }

    // Universal server-side /mythics ult command handler (works for vanilla
    // clients)
    public static void handleCommandUltimate(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        MinecraftServer server = player.level().getServer();
        if (!LegendaryRegistry.get(server).areWeaponsEnabled()) {
            sendPrivate(player, "§6[Mythics] §7Weapons disabled.");
            return;
        }
        if (isStunned(player, server.getTickCount())) {
            sendPrivate(player, "§6[Mythics] §cStunned!");
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (ModItems.isLegendarySword(held)) {
            armSwordUltimate(player);
        } else if (ModItems.isLegendaryAxe(held)) {
            armAxeUltimate(player);
        } else if (ModItems.isLegendaryMace(held)) {
            handleMaceDoubleJump(player);
        } else if (ModItems.isLegendarySpear(held)) {
            executeSpearDash(player);
        } else {
            sendPrivate(player, "§6[Mythics] §cHold a Mythics Sword, Axe, Mace, or Spear in your main hand.");
        }
    }

    private static void armSwordUltimate(ServerPlayer player) {
        ChargeState state = getCharge(player.getUUID());
        if (state.swordArmed) {
            sendPrivate(player, "§6[Mythics] §eAlready armed!");
            return;
        }
        if (!state.swordReady) {
            sendPrivate(player, "§6[Mythics] §cSword: " + state.swordHits + "/" + SWORD_REQUIRED_HITS);
            return;
        }
        state.swordArmed = true;
        sendPrivate(player, "§6[Mythics] §aUltimate armed!");
    }

    private static void armAxeUltimate(ServerPlayer player) {
        ChargeState state = getCharge(player.getUUID());
        if (state.axeArmed) {
            sendPrivate(player, "§6[Mythics] §eAlready armed!");
            return;
        }
        if (!state.axeReady) {
            sendPrivate(player, "§6[Mythics] §cAxe: " + state.axeHits + "/" + REQUIRED_HITS);
            return;
        }
        state.axeArmed = true;
        sendPrivate(player, "§6[Mythics] §aUltimate armed!");
    }

    private static void armSpearUltimate(ServerPlayer player) {
        ChargeState state = getCharge(player.getUUID());
        if (state.spearArmed) {
            sendPrivate(player, "§6[Mythics] §eSpear armed!");
            return;
        }
        if (isOnCooldown(player, "spear", "Spear")) {
            return;
        }
        state.spearArmed = true;
        WeaponUltimateNetworking.syncPlayerState(player);
        sendPrivate(player, "§6[Mythics] §aUltimate Armed");
    }

    public static void onMeleeHit(ServerPlayer attacker, LivingEntity target, ServerLevel level) {
        if (attacker == null || target == null || target.isRemoved() || attacker == target) {
            return;
        }
        MinecraftServer server = level.getServer();
        if (!LegendaryRegistry.get(server).areWeaponsEnabled()) {
            return;
        }

        long now = server.getTickCount();
        Long lastHitTick = LAST_MELEE_HIT_TICK.get(attacker.getUUID());
        if (lastHitTick != null && lastHitTick == now) {
            return;
        }
        LAST_MELEE_HIT_TICK.put(attacker.getUUID(), now);

        ItemStack weapon = attacker.getMainHandItem();

        if (ModItems.isLegendarySword(weapon)) {
            handleSwordHit(attacker, target, level, now);
        } else if (ModItems.isLegendaryAxe(weapon)) {
            handleAxeHit(attacker, target, level, now);
        } else if (LegendaryTrident.isLegendary(weapon)) {
            handleTridentHit(attacker, target, level, now);
        }
    }

    private static void handleSwordHit(ServerPlayer attacker, LivingEntity target, ServerLevel level, long now) {
        ChargeState state = getCharge(attacker.getUUID());

        if (state.swordArmed) {
            if (ACTIVE_DRAINS.containsKey(target.getUUID())) {
                sendPrivate(attacker, "§6[Mythics] §cAlready active!");
            } else {
                state.swordArmed = false;
                state.swordReady = false;
                state.swordHits = 0;
                state.swordInactivityDeadline = 0L;

                float targetBefore = target.getHealth();
                if (targetBefore > SWORD_STEAL_AMOUNT) {
                    target.setHealth(targetBefore - SWORD_STEAL_AMOUNT);
                } else if (targetBefore > 0.0F) {
                    int prevInvuln = target.getInvulnerableTime();
                    target.setInvulnerableTime(0);
                    target.hurtServer(
                            level,
                            level.damageSources().wither(),
                            targetBefore + target.getAbsorptionAmount() + 10.0F
                    );
                    target.setInvulnerableTime(prevInvuln);
                }
                float actualTargetRemoved = Math.max(0.0F, targetBefore - target.getHealth());

                float actualCasterGained = 0.0F;
                if (actualTargetRemoved > 0.0F) {
                    DrainEffect pending = new DrainEffect(
                            attacker.getUUID(),
                            now + SWORD_STEAL_DURATION_TICKS,
                            actualTargetRemoved,
                            0.0F
                    );
                    ACTIVE_DRAINS.put(target.getUUID(), pending);
                    syncCasterHeartStealModifier(attacker);

                    float casterBefore = attacker.getHealth();
                    float casterNewMax = attacker.getMaxHealth();
                    float healAmount = Math.min(actualTargetRemoved, Math.max(0.0F, casterNewMax - casterBefore));
                    if (healAmount > 0.0F) {
                        attacker.setHealth(casterBefore + healAmount);
                    }
                    actualCasterGained = Math.max(0.0F, attacker.getHealth() - casterBefore);

                    ACTIVE_DRAINS.put(
                            target.getUUID(),
                            new DrainEffect(
                                    attacker.getUUID(),
                                    now + SWORD_STEAL_DURATION_TICKS,
                                    actualTargetRemoved,
                                    actualCasterGained
                            )
                    );
                }

                level.sendParticles(
                        ParticleTypes.CRIMSON_SPORE,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                        12, 0.3, 0.4, 0.3, 0.03
                );
                level.playSound(
                        null,
                        attacker.getX(), attacker.getY(), attacker.getZ(),
                        SoundEvents.WITHER_SHOOT,
                        SoundSource.PLAYERS,
                        0.8F,
                        1.2F);
                sendPrivate(attacker, "§6[Mythics] §cSword Ultimate!");
                if (target instanceof ServerPlayer targetPlayer) {
                    sendPrivate(targetPlayer, "§6[Mythics] §cHit by Sword Ultimate!");
                }
            }
        } else if (!state.swordReady) {
            state.swordHits = Math.min(SWORD_REQUIRED_HITS, state.swordHits + 1);
            if (state.swordHits >= SWORD_REQUIRED_HITS) {
                state.swordReady = true;
                state.swordInactivityDeadline = 0L;
                sendPrivate(attacker, "§6[Mythics] §aSword READY!");
            } else {
                state.swordInactivityDeadline = now + INACTIVITY_RESET_TICKS;
                attacker.sendOverlayMessage(Component.literal(
                        "§6[Mythics] §eSword: " + state.swordHits + "/" + SWORD_REQUIRED_HITS
                ));
            }
        }

        if (level.getRandom().nextFloat() < 0.10F) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            sendPrivate(attacker, "§6[Mythics] §5Wither II!");
        }
    }

    private static void handleAxeHit(ServerPlayer attacker, LivingEntity target, ServerLevel level, long now) {
        ChargeState state = getCharge(attacker.getUUID());

        if (state.axeArmed) {
            if (isStunned(target, now)) {
                sendPrivate(attacker, "§6[Mythics] §cAlready active!");
            } else {
                state.axeArmed = false;
                state.axeReady = false;
                state.axeHits = 0;
                state.axeInactivityDeadline = 0L;

                STUNNED_ENTITIES.put(target.getUUID(), now + AXE_STUN_TICKS);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, AXE_STUN_TICKS, 6, false, true));
                target.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, AXE_STUN_TICKS, 4, false, true));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, AXE_STUN_TICKS, 10, false, true));
                if (target instanceof Mob mob) {
                    mob.setTarget(null);
                }

                level.playSound(
                        null,
                        target.getX(), target.getY(), target.getZ(),
                        SoundEvents.ANVIL_LAND,
                        SoundSource.PLAYERS,
                        0.7F,
                        0.7F);
                level.sendParticles(
                        ParticleTypes.ELECTRIC_SPARK,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                        25, 0.4, 0.5, 0.4, 0.1);

                sendPrivate(attacker, "§6[Mythics] §cAxe Ultimate!");
                if (target instanceof ServerPlayer targetPlayer) {
                    sendPrivate(targetPlayer, "§6[Mythics] §cStunned for 10s!");
                }
            }
        } else if (!state.axeReady) {
            state.axeHits = Math.min(REQUIRED_HITS, state.axeHits + 1);
            if (state.axeHits >= REQUIRED_HITS) {
                state.axeReady = true;
                state.axeInactivityDeadline = 0L;
                sendPrivate(attacker, "§6[Mythics] §aAxe READY!");
            } else {
                state.axeInactivityDeadline = now + INACTIVITY_RESET_TICKS;
                attacker.sendOverlayMessage(Component.literal(
                        "§6[Mythics] §eAxe: " + state.axeHits + "/" + REQUIRED_HITS
                ));
            }
        }
    }

    public static void notifyAxeArmorPierce(ServerPlayer attacker) {
        sendPrivate(attacker, "§6[Mythics] §cArmor pierced!");
    }

    public static void onTridentProjectileHit(ServerPlayer attacker, LivingEntity target, ServerLevel level) {
        if (attacker == null || target == null || target.isRemoved() || attacker == target) {
            return;
        }
        MinecraftServer server = level.getServer();
        if (!LegendaryRegistry.get(server).areWeaponsEnabled()) {
            return;
        }
        handleTridentHit(attacker, target, level, server.getTickCount());
    }

    private static void handleTridentHit(ServerPlayer attacker, LivingEntity target, ServerLevel level, long now) {
        Long lastStrike = LAST_LIGHTNING_TICK.get(target.getUUID());
        if (lastStrike != null && lastStrike == now) {
            return;
        }
        if (level.getRandom().nextFloat() < 0.10F) {
            EntityType<?> boltType = BuiltInRegistries.ENTITY_TYPE.getValue(
                    Identifier.withDefaultNamespace("lightning_bolt"));
            Entity created = boltType.create(level, EntitySpawnReason.TRIGGERED);
            if (created instanceof LightningBolt lightning) {
                LAST_LIGHTNING_TICK.put(target.getUUID(), now);
                lightning.addTag("firstmod_trident_lightning");
                lightning.snapTo(target.getX(), target.getY(), target.getZ());
                lightning.setCause(attacker);
                level.addFreshEntity(lightning);

                sendPrivate(attacker, "§6[Mythics] §bLightning!");
                if (target instanceof ServerPlayer targetPlayer) {
                    sendPrivate(targetPlayer, "§6[Mythics] §bStruck by lightning!");
                }
            }
        }
    }

    public static void handleMaceDoubleJump(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        MinecraftServer server = player.level().getServer();
        if (!LegendaryRegistry.get(server).areWeaponsEnabled()) {
            return;
        }
        if (!ModItems.isLegendaryMace(player.getMainHandItem())) {
            return;
        }
        if (isStunned(player, server.getTickCount())) {
            sendPrivate(player, "§6[Mythics] §cStunned!");
            return;
        }
        if (isOnCooldown(player, "mace", "Mace")) {
            return;
        }
        if (player.isInWater() || player.isFallFlying()) {
            return;
        }
        if (ACTIVE_MACE_JUMPS.containsKey(player.getUUID())) {
            return;
        }

        long now = server.getTickCount();
        ACTIVE_MACE_JUMPS.put(player.getUUID(), now + 100L);

        Vec3 vel = player.getDeltaMovement();
        player.setDeltaMovement(vel.x, MACE_LAUNCH_Y_VELOCITY, vel.z);
        player.needsSync = true;
        player.resetFallDistance();
        player.connection.send(new ClientboundSetEntityMotionPacket(player));

        startCooldown(player, "mace");

        ServerLevel level = (ServerLevel) player.level();
        level.playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.WIND_CHARGE_BURST.value(),
                SoundSource.PLAYERS,
                1.0F,
                1.0F);
        level.sendParticles(
                ParticleTypes.GUST,
                player.getX(), player.getY(), player.getZ(),
                3, 0.3, 0.1, 0.3, 0.05);
        sendPrivate(player, "§6[Mythics] §cMace Ultimate!");
    }

    public static void handleSpearDashAttack(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        MinecraftServer server = player.level().getServer();
        if (!LegendaryRegistry.get(server).areWeaponsEnabled()) {
            return;
        }
        if (!ModItems.isLegendarySpear(player.getMainHandItem())) {
            return;
        }
        if (isStunned(player, server.getTickCount())) {
            sendPrivate(player, "§6[Mythics] §cStunned!");
            return;
        }
        ChargeState state = getCharge(player.getUUID());
        if (!state.spearArmed) {
            return;
        }
        state.spearArmed = false;
        executeSpearDash(player);
    }

    public static void executeSpearDash(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        MinecraftServer server = player.level().getServer();
        if (!LegendaryRegistry.get(server).areWeaponsEnabled()) {
            sendPrivate(player, "§6[Mythics] §7Weapons disabled.");
            return;
        }
        if (!ModItems.isLegendarySpear(player.getMainHandItem())) {
            return;
        }
        if (isStunned(player, server.getTickCount())) {
            sendPrivate(player, "§6[Mythics] §cStunned!");
            return;
        }
        if (isOnCooldown(player, "spear", "Spear")) {
            WeaponUltimateNetworking.syncPlayerState(player);
            return;
        }

        UUID playerId = player.getUUID();
        if (ACTIVE_SPEAR_DASHES.containsKey(playerId)) {
            return;
        }

        ChargeState state = getCharge(playerId);
        state.spearArmed = false;
        startCooldown(player, "spear");

        // Trigger native Minecraft 26.4 Spear STAB/thrust animation for self and
        // tracking players
        player.swing(
                InteractionHand.MAIN_HAND,
                new SwingAnimation(SwingAnimationType.STAB, 10),
                true);

        Vec3 rawDir = player.getLookAngle().normalize();
        Vec3 dashDir;
        if (player.onGround() && rawDir.y < 0.05) {
            Vec3 horiz = new Vec3(rawDir.x, 0.0, rawDir.z);
            dashDir = horiz.lengthSqr() > 1.0E-4
                    ? horiz.normalize()
                    : Vec3.directionFromRotation(0.0F, player.getYRot()).normalize();
        } else {
            dashDir = rawDir;
        }

        SpearDashState dashState = new SpearDashState(dashDir);
        ACTIVE_SPEAR_DASHES.put(playerId, dashState);

        ServerLevel level = (ServerLevel) player.level();
        level.playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_RIPTIDE_3.value(),
                SoundSource.PLAYERS,
                1.0F,
                1.35F);
        sendPrivate(player, "§6[Mythics] §aUltimate Armed");

        // Execute the first tick immediately for instant responsiveness
        if (!stepSpearDash(player, dashState)) {
            ACTIVE_SPEAR_DASHES.remove(playerId);
        }
    }

    private static boolean stepSpearDash(ServerPlayer player, SpearDashState dash) {
        if (!player.isAlive() || player.isSpectator() || dash.ticksElapsed >= SPEAR_DASH_MAX_TICKS) {
            return false;
        }

        ServerLevel level = (ServerLevel) player.level();
        Vec3 startPos = player.position();
        Vec3 dir = dash.direction;
        double remaining = SPEAR_DASH_MAX_DISTANCE - dash.distanceTravelled;
        if (remaining <= 0.01) {
            return false;
        }

        double tickBudget = Math.min(SPEAR_DASH_SPEED_PER_TICK, remaining);
        int steps = Math.max(1, (int) Math.floor(tickBudget / SPEAR_DASH_STEP));
        Vec3 lastSafePos = startPos;
        double movedThisTick = 0.0;
        boolean stoppedByObstacle = false;
        LivingEntity hitTarget = null;

        for (int step = 1; step <= steps; step++) {
            double dist = step * SPEAR_DASH_STEP;
            Vec3 candidateOffset = dir.scale(dist);
            Vec3 candidatePos = startPos.add(candidateOffset);

            Vec3 eyeStart = startPos.add(0, player.getEyeHeight(), 0);
            Vec3 eyeEnd = candidatePos.add(0, player.getEyeHeight(), 0);
            HitResult blockHit = level.clip(new ClipContext(
                    eyeStart,
                    eyeEnd,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    player));
            if (blockHit.getType() != HitResult.Type.MISS) {
                stoppedByObstacle = true;
                break;
            }

            // Slight +0.05 Y clearance avoids false floor collisions when dashing
            // horizontally on ground
            AABB movedBox = player.getBoundingBox().move(candidateOffset).inflate(-0.02, -0.02, -0.02).move(0.0, 0.05,
                    0.0);
            if (!level.noCollision(player, movedBox)) {
                stoppedByObstacle = true;
                break;
            }

            if (!dash.hitDealt) {
                List<LivingEntity> candidates = level.getEntitiesOfClass(
                        LivingEntity.class,
                        movedBox.inflate(0.45),
                        entity -> entity != player && entity.isAlive() && !entity.isSpectator());
                if (!candidates.isEmpty()) {
                    hitTarget = candidates.getFirst();
                    lastSafePos = candidatePos;
                    movedThisTick = dist;
                    break;
                }
            }

            lastSafePos = candidatePos;
            movedThisTick = dist;
        }

        if (movedThisTick > 0.0) {
            player.connection.teleport(
                    lastSafePos.x,
                    lastSafePos.y,
                    lastSafePos.z,
                    player.getYRot(),
                    player.getXRot());
            player.setDeltaMovement(dir.scale(0.6));
            player.needsSync = true;
            player.resetFallDistance();
            player.connection.send(new ClientboundSetEntityMotionPacket(player));

            int trailPoints = Math.max(2, (int) (movedThisTick * 3));
            for (int i = 0; i <= trailPoints; i++) {
                double t = (double) i / trailPoints;
                Vec3 p = startPos.lerp(lastSafePos, t);
                level.sendParticles(
                        ParticleTypes.CLOUD,
                        p.x, p.y + 0.9, p.z,
                        2, 0.1, 0.1, 0.1, 0.01);
            }
            dash.distanceTravelled += movedThisTick;
        }

        if (hitTarget != null && !dash.hitDealt) {
            dash.hitDealt = true;
            hitTarget.hurtServer(
                    level,
                    level.damageSources().playerAttack(player),
                    SPEAR_DASH_RAW_DAMAGE);
            Vec3 knock = dir.multiply(0.6, 0.0, 0.6);
            hitTarget.push(knock.x, 0.25, knock.z);
            level.sendParticles(
                    ParticleTypes.CRIT,
                    hitTarget.getX(), hitTarget.getY() + hitTarget.getBbHeight() * 0.5, hitTarget.getZ(),
                    20, 0.35, 0.4, 0.35, 0.15);
            if (hitTarget instanceof ServerPlayer targetPlayer) {
                sendPrivate(targetPlayer, "§6[Mythics] §cHit by Spear Ultimate!");
            }
            return false;
        }

        dash.ticksElapsed++;
        return !stoppedByObstacle && dash.distanceTravelled < SPEAR_DASH_MAX_DISTANCE - 0.05;
    }

    private static void tick(MinecraftServer server) {
        long now = server.getTickCount();

        if (!PENDING_JOIN_SYNC.isEmpty()) {
            Iterator<Map.Entry<UUID, Integer>> syncIter = PENDING_JOIN_SYNC.entrySet().iterator();
            while (syncIter.hasNext()) {
                Map.Entry<UUID, Integer> entry = syncIter.next();
                int ticksLeft = entry.getValue() - 1;
                if (ticksLeft <= 0) {
                    ServerPlayer joined = server.getPlayerList().getPlayer(entry.getKey());
                    if (joined != null) {
                        WeaponUltimateNetworking.syncPlayerState(joined);
                    }
                    syncIter.remove();
                } else {
                    entry.setValue(ticksLeft);
                }
            }
        }

        for (ChargeState state : CHARGE_STATES.values()) {
            if (!state.swordReady && !state.swordArmed && state.swordHits > 0
                    && state.swordInactivityDeadline > 0L && now >= state.swordInactivityDeadline) {
                state.swordHits = 0;
                state.swordInactivityDeadline = 0L;
            }
            if (!state.axeReady && !state.axeArmed && state.axeHits > 0
                    && state.axeInactivityDeadline > 0L && now >= state.axeInactivityDeadline) {
                state.axeHits = 0;
                state.axeInactivityDeadline = 0L;
            }
        }

        Iterator<Map.Entry<UUID, Set<String>>> readyIter = COOLDOWN_READY_PENDING.entrySet().iterator();
        while (readyIter.hasNext()) {
            Map.Entry<UUID, Set<String>> entry = readyIter.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                continue;
            }
            Iterator<String> keyIter = entry.getValue().iterator();
            while (keyIter.hasNext()) {
                String weaponKey = keyIter.next();
                long end = getCooldownEndTick(entry.getKey(), weaponKey);
                if (now >= end) {
                    keyIter.remove();
                    if ("spear".equals(weaponKey)) {
                        sendPrivate(player, "§6[Mythics] §aSpear READY!");
                    } else if ("mace".equals(weaponKey)) {
                        sendPrivate(player, "§6[Mythics] §aMace READY!");
                    }
                }
            }
            if (entry.getValue().isEmpty()) {
                readyIter.remove();
            }
        }

        Iterator<Map.Entry<UUID, DrainEffect>> drainIter = ACTIVE_DRAINS.entrySet().iterator();
        while (drainIter.hasNext()) {
            Map.Entry<UUID, DrainEffect> entry = drainIter.next();
            UUID targetId = entry.getKey();
            DrainEffect drain = entry.getValue();

            if (now < drain.endTick()) {
                continue;
            }
            drainIter.remove();

            Entity targetEntity = null;
            for (ServerLevel lvl : server.getAllLevels()) {
                targetEntity = lvl.getEntity(targetId);
                if (targetEntity != null) {
                    break;
                }
            }
            if (targetEntity instanceof LivingEntity target && target.isAlive() && !target.isRemoved()) {
                if (drain.targetRemoved() > 0.0F) {
                    target.setHealth(Math.min(target.getMaxHealth(), target.getHealth() + drain.targetRemoved()));
                }
            }

            ServerPlayer caster = server.getPlayerList().getPlayer(drain.casterId());
            if (caster != null) {
                syncCasterHeartStealModifier(caster);
                if (caster.isAlive() && !caster.isRemoved()) {
                    if (drain.casterGained() > 0.0F) {
                        float minHealth = Math.min(caster.getHealth(), 1.0F);
                        float restored = Math.max(minHealth, caster.getHealth() - drain.casterGained());
                        caster.setHealth(Math.min(caster.getMaxHealth(), restored));
                    } else if (caster.getHealth() > caster.getMaxHealth()) {
                        caster.setHealth(caster.getMaxHealth());
                    }
                }
            }
        }

        Iterator<Map.Entry<UUID, Long>> stunIter = STUNNED_ENTITIES.entrySet().iterator();
        while (stunIter.hasNext()) {
            Map.Entry<UUID, Long> entry = stunIter.next();
            if (now >= entry.getValue()) {
                stunIter.remove();
                continue;
            }
            Entity found = null;
            for (ServerLevel level : server.getAllLevels()) {
                found = level.getEntity(entry.getKey());
                if (found != null)
                    break;
            }
            if (!(found instanceof LivingEntity living) || !living.isAlive()) {
                stunIter.remove();
                continue;
            }
            Vec3 vel = living.getDeltaMovement();
            living.setDeltaMovement(0.0, Math.min(0.0, vel.y), 0.0);
            if (living instanceof ServerPlayer stunnedPlayer) {
                stunnedPlayer.needsSync = true;
                stunnedPlayer.connection.send(new ClientboundSetEntityMotionPacket(stunnedPlayer));
            } else if (living instanceof Mob mob) {
                mob.getNavigation().stop();
                mob.setTarget(null);
            }
        }

        Iterator<Map.Entry<UUID, SpearDashState>> dashIter = ACTIVE_SPEAR_DASHES.entrySet().iterator();
        while (dashIter.hasNext()) {
            Map.Entry<UUID, SpearDashState> entry = dashIter.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || !stepSpearDash(player, entry.getValue())) {
                if (player != null && player.isAlive()) {
                    player.setDeltaMovement(entry.getValue().direction.scale(0.25));
                    player.needsSync = true;
                    player.connection.send(new ClientboundSetEntityMotionPacket(player));
                }
                dashIter.remove();
            }
        }

        Iterator<Map.Entry<UUID, Long>> maceIter = ACTIVE_MACE_JUMPS.entrySet().iterator();
        while (maceIter.hasNext()) {
            Map.Entry<UUID, Long> entry = maceIter.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || now >= entry.getValue()
                    || (player.onGround() && now > entry.getValue() - 95L)) {
                maceIter.remove();
            }
        }
    }

    private static void syncCasterHeartStealModifier(ServerPlayer caster) {
        AttributeInstance maxHealth = caster.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        double totalBonus = 0.0;
        UUID casterId = caster.getUUID();
        for (DrainEffect drain : ACTIVE_DRAINS.values()) {
            if (casterId.equals(drain.casterId())) {
                totalBonus += drain.targetRemoved();
            }
        }
        if (totalBonus > 0.0 && caster.isAlive() && !caster.isRemoved()) {
            maxHealth.addOrUpdateTransientModifier(
                    new AttributeModifier(
                            HEART_STEAL_HEALTH_ID,
                            totalBonus,
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
        } else {
            maxHealth.removeModifier(HEART_STEAL_HEALTH_ID);
        }
    }
}
