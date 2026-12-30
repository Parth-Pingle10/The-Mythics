package com.parth.firstmod;

import com.mojang.brigadier.Command;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PlayerTrackerManager {

    private PlayerTrackerManager() {}

    public static final long TRACK_DURATION_TICKS = 5L * 60L * 20L; // 5 minutes
    private static final long SELECTION_TIMEOUT_TICKS = 30L * 20L; // 30 seconds
    private static final long UPDATE_INTERVAL_TICKS = 10L;

    private static final Map<UUID, TrackingSession> ACTIVE_SESSIONS = new HashMap<>();
    private static final Map<UUID, Long> PENDING_SELECTIONS = new HashMap<>();
    private static long lastTickUpdate = -1L;

    private static final class TrackingSession {
        final UUID trackerId;
        final String trackerName;
        final UUID targetId;
        final String targetName;
        final long endTick;
        String lastDimension;
        double lastX;
        double lastY;
        double lastZ;
        boolean hasLastKnown;
        long lastTargetWarningTick = -100L;

        TrackingSession(
                UUID trackerId,
                String trackerName,
                UUID targetId,
                String targetName,
                long endTick,
                String lastDimension,
                double lastX,
                double lastY,
                double lastZ
        ) {
            this.trackerId = trackerId;
            this.trackerName = trackerName;
            this.targetId = targetId;
            this.targetName = targetName;
            this.endTick = endTick;
            this.lastDimension = lastDimension;
            this.lastX = lastX;
            this.lastY = lastY;
            this.lastZ = lastZ;
            this.hasLastKnown = true;
        }
    }

    public static void initialize() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!ModItems.isPlayerTracker(stack)) {
                return InteractionResult.PASS;
            }
            if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.SUCCESS;
            }
            openTargetSelection(serverPlayer);
            return InteractionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(
                        Commands.literal("mythicstrack")
                                .then(Commands.argument("targetUuid", UuidArgument.uuid())
                                        .executes(context -> {
                                            ServerPlayer tracker = context.getSource().getPlayerOrException();
                                            UUID targetUuid = UuidArgument.getUuid(context, "targetUuid");
                                            handleTargetSelection(tracker, targetUuid);
                                            return Command.SINGLE_SUCCESS;
                                        }))
                )
        );

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID disconnectedId = handler.getPlayer().getUUID();
            PENDING_SELECTIONS.remove(disconnectedId);

            // If the tracker user logs out, immediately terminate their active session and notify target
            TrackingSession session = ACTIVE_SESSIONS.remove(disconnectedId);
            if (session != null) {
                ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
                if (target != null) {
                    target.sendSystemMessage(Component.literal("§6[Mythics] §aYou are no longer being tracked."));
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ACTIVE_SESSIONS.clear();
            PENDING_SELECTIONS.clear();
            lastTickUpdate = -1L;
        });

        ServerTickEvents.END_SERVER_TICK.register(PlayerTrackerManager::tick);
    }

    private static void openTargetSelection(ServerPlayer tracker) {
        if (ACTIVE_SESSIONS.containsKey(tracker.getUUID())) {
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cYou already have an active tracking session!"));
            return;
        }

        MinecraftServer server = tracker.level().getServer();
        List<ServerPlayer> candidates = new ArrayList<>();
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (!other.getUUID().equals(tracker.getUUID())) {
                candidates.add(other);
            }
        }

        if (candidates.isEmpty()) {
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cNo valid online player available to track."));
            return;
        }

        long now = server.getTickCount();
        PENDING_SELECTIONS.put(tracker.getUUID(), now + SELECTION_TIMEOUT_TICKS);

        tracker.sendSystemMessage(Component.literal("§6[Mythics] §eClick a player to track (5 minutes):"));
        for (ServerPlayer candidate : candidates) {
            MutableComponent button = Component.literal("  [▶ " + candidate.getName().getString() + "]")
                    .withStyle(style -> style
                            .withColor(ChatFormatting.AQUA)
                            .withBold(true)
                            .withClickEvent(new ClickEvent.RunCommand("/mythicstrack " + candidate.getUUID()))
                            .withHoverEvent(new HoverEvent.ShowText(
                                    Component.literal("Click to track " + candidate.getName().getString())
                            )));
            tracker.sendSystemMessage(button);
        }
    }

    private static void handleTargetSelection(ServerPlayer tracker, UUID targetUuid) {
        MinecraftServer server = tracker.level().getServer();
        long now = server.getTickCount();

        Long deadline = PENDING_SELECTIONS.get(tracker.getUUID());
        if (deadline == null || now > deadline) {
            PENDING_SELECTIONS.remove(tracker.getUUID());
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cRight-click your Player Tracker first."));
            return;
        }

        if (ACTIVE_SESSIONS.containsKey(tracker.getUUID())) {
            PENDING_SELECTIONS.remove(tracker.getUUID());
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cYou already have an active tracking session!"));
            return;
        }

        if (targetUuid == null) {
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cInvalid target."));
            return;
        }

        if (targetUuid.equals(tracker.getUUID())) {
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cYou cannot track yourself!"));
            return;
        }

        ServerPlayer target = server.getPlayerList().getPlayer(targetUuid);
        if (target == null) {
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cThat player is no longer online."));
            return;
        }

        // Verify and consume exactly 1 Player Tracker from main hand or offhand
        ItemStack trackerStack = findHeldTracker(tracker);
        if (trackerStack.isEmpty()) {
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cHold your Player Tracker to activate it."));
            return;
        }

        PENDING_SELECTIONS.remove(tracker.getUUID());
        trackerStack.shrink(1);

        String dimId = target.level().dimension().identifier().toString();
        TrackingSession session = new TrackingSession(
                tracker.getUUID(),
                tracker.getName().getString(),
                target.getUUID(),
                target.getName().getString(),
                now + TRACK_DURATION_TICKS,
                dimId,
                target.getX(),
                target.getY(),
                target.getZ()
        );
        ACTIVE_SESSIONS.put(tracker.getUUID(), session);

        tracker.level().playSound(
                null,
                tracker.getX(), tracker.getY(), tracker.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS,
                0.8F,
                1.2F
        );
        tracker.sendSystemMessage(Component.literal(
                "§6[Mythics] §aNow tracking §e" + session.targetName + " §afor 5 minutes!"
        ));
        target.sendSystemMessage(Component.literal(
                "§6[Mythics] §cYou are being tracked by " + session.trackerName + "!"
        ));
    }

    private static ItemStack findHeldTracker(ServerPlayer player) {
        ItemStack main = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (ModItems.isPlayerTracker(main)) {
            return main;
        }
        ItemStack off = player.getItemInHand(InteractionHand.OFF_HAND);
        if (ModItems.isPlayerTracker(off)) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    private static void tick(MinecraftServer server) {
        long now = server.getTickCount();

        if (!PENDING_SELECTIONS.isEmpty()) {
            PENDING_SELECTIONS.entrySet().removeIf(entry -> now > entry.getValue());
        }

        if (ACTIVE_SESSIONS.isEmpty()) {
            return;
        }

        if (lastTickUpdate >= 0 && now - lastTickUpdate < UPDATE_INTERVAL_TICKS) {
            return;
        }
        lastTickUpdate = now;

        Iterator<Map.Entry<UUID, TrackingSession>> iter = ACTIVE_SESSIONS.entrySet().iterator();
        while (iter.hasNext()) {
            TrackingSession session = iter.next().getValue();
            ServerPlayer tracker = server.getPlayerList().getPlayer(session.trackerId);
            if (tracker == null) {
                iter.remove();
                ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
                if (target != null) {
                    target.sendSystemMessage(Component.literal("§6[Mythics] §aYou are no longer being tracked."));
                }
                continue;
            }

            if (now >= session.endTick) {
                iter.remove();
                tracker.sendSystemMessage(Component.literal("§6[Mythics] §ePlayer Tracker expired."));
                ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);
                if (target != null) {
                    target.sendSystemMessage(Component.literal("§6[Mythics] §aYou are no longer being tracked."));
                }
                continue;
            }

            String timeLeft = formatTimeLeft(session.endTick - now);
            ServerPlayer target = server.getPlayerList().getPlayer(session.targetId);

            if (target == null) {
                // Target is offline: show preserved last known coordinates & dimension
                String dimName = formatDimension(session.lastDimension);
                tracker.sendOverlayMessage(Component.literal(
                        "§6[Tracker] §e" + session.targetName
                                + " §7| §cOffline (Last: §f"
                                + Math.round(session.lastX) + ", "
                                + Math.round(session.lastY) + ", "
                                + Math.round(session.lastZ) + " §7in " + dimName + "§c) §7| §f" + timeLeft
                ));
                continue;
            }

            // Target is online: update last known location
            String targetDim = target.level().dimension().identifier().toString();
            session.lastDimension = targetDim;
            session.lastX = target.getX();
            session.lastY = target.getY();
            session.lastZ = target.getZ();
            session.hasLastKnown = true;

            String trackerDim = tracker.level().dimension().identifier().toString();
            if (trackerDim.equals(targetDim)) {
                double dist = tracker.position().distanceTo(target.position());
                String dir = getCardinalDirection(tracker.position(), target.position());
                tracker.sendOverlayMessage(Component.literal(
                        "§6[Tracker] §e" + session.targetName
                                + " §7| §b" + Math.round(dist) + "m §a(" + dir + ") §7| §f" + timeLeft
                ));
            } else {
                tracker.sendOverlayMessage(Component.literal(
                        "§6[Tracker] §e" + session.targetName
                                + " §7| §d" + formatDimension(targetDim) + " §7| §f" + timeLeft
                ));
            }

            if (now - session.lastTargetWarningTick >= 20L) {
                session.lastTargetWarningTick = now;
                target.sendOverlayMessage(Component.literal(
                        "§cTracked by " + session.trackerName + " §7(" + timeLeft + ")"
                ));
            }
        }
    }

    private static String getCardinalDirection(Vec3 from, Vec3 to) {
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        if (dx * dx + dz * dz < 1.0) {
            return "Here";
        }
        // Minecraft: -Z = North, +X = East, +Z = South, -X = West
        double angleDeg = Math.toDegrees(Math.atan2(dx, -dz));
        if (angleDeg < 0) {
            angleDeg += 360.0;
        }
        int index = (int) Math.round(angleDeg / 45.0) % 8;
        return switch (index) {
            case 0 -> "N";
            case 1 -> "NE";
            case 2 -> "E";
            case 3 -> "SE";
            case 4 -> "S";
            case 5 -> "SW";
            case 6 -> "W";
            case 7 -> "NW";
            default -> "N";
        };
    }

    private static String formatDimension(String dimId) {
        return switch (dimId) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "The Nether";
            case "minecraft:the_end" -> "The End";
            default -> dimId;
        };
    }

    private static String formatTimeLeft(long ticks) {
        long totalSec = Math.max(0L, (ticks + 19L) / 20L);
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return min + ":" + (sec < 10 ? "0" + sec : sec);
    }
}
