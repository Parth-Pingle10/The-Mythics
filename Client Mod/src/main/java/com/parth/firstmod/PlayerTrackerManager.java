package com.parth.firstmod;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class PlayerTrackerManager {

    private PlayerTrackerManager() {}

    public static final long TRACK_DURATION_TICKS = 5L * 60L * 20L; // 5 minutes
    private static final long UPDATE_INTERVAL_TICKS = 10L;
    private static final int GUI_ROWS = 6;
    private static final int GUI_SLOTS = GUI_ROWS * 9;
    private static final int PLAYER_SLOTS_PER_PAGE = 45;

    private static final Map<UUID, TrackingSession> ACTIVE_SESSIONS = new HashMap<>();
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

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID disconnectedId = handler.getPlayer().getUUID();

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
            lastTickUpdate = -1L;
        });

        ServerTickEvents.END_SERVER_TICK.register(PlayerTrackerManager::tick);
    }

    public static void onPlayerKilled(ServerPlayer victim, ServerPlayer killer) {
        if (victim == null || killer == null || victim == killer) {
            return;
        }
        TrackingSession session = ACTIVE_SESSIONS.get(killer.getUUID());
        if (session == null || !session.targetId.equals(victim.getUUID())) {
            return;
        }
        ACTIVE_SESSIONS.remove(killer.getUUID());
        killer.sendSystemMessage(Component.literal(
                "§6[Mythics] §eTracking ended — you killed §c" + session.targetName + "§e."
        ));
        victim.sendSystemMessage(Component.literal(
                "§6[Mythics] §aYou are no longer being tracked."
        ));
    }

    private static void openTargetSelection(ServerPlayer tracker) {
        if (ACTIVE_SESSIONS.containsKey(tracker.getUUID())) {
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cYou already have an active tracking session!"));
            return;
        }

        List<ServerPlayer> candidates = getOnlineCandidates(tracker);
        if (candidates.isEmpty()) {
            tracker.sendSystemMessage(Component.literal("§6[Mythics] §cNo valid online player available to track."));
            return;
        }

        tracker.openMenu(new SimpleMenuProvider(
                (containerId, playerInventory, player) -> new PlayerTrackerMenu(containerId, playerInventory, tracker),
                Component.literal("Player Tracker - Select Target")
        ));
    }

    private static List<ServerPlayer> getOnlineCandidates(ServerPlayer tracker) {
        MinecraftServer server = tracker.level().getServer();
        List<ServerPlayer> candidates = new ArrayList<>();
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (!other.getUUID().equals(tracker.getUUID())) {
                candidates.add(other);
            }
        }
        candidates.sort(Comparator.comparing(p -> p.getName().getString().toLowerCase(Locale.ROOT)));
        return candidates;
    }

    private static void handleTargetSelection(ServerPlayer tracker, UUID targetUuid) {
        MinecraftServer server = tracker.level().getServer();
        long now = server.getTickCount();

        if (ACTIVE_SESSIONS.containsKey(tracker.getUUID())) {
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

    private static final class PlayerTrackerMenu extends ChestMenu {
        private final SimpleContainer guiContainer;
        private final UUID[] slotTargets = new UUID[PLAYER_SLOTS_PER_PAGE];
        private int page = 0;
        private int totalPages = 1;

        PlayerTrackerMenu(int containerId, Inventory playerInventory, ServerPlayer tracker) {
            this(containerId, playerInventory, new SimpleContainer(GUI_SLOTS), tracker);
        }

        private PlayerTrackerMenu(
                int containerId,
                Inventory playerInventory,
                SimpleContainer guiContainer,
                ServerPlayer tracker
        ) {
            super(MenuType.GENERIC_9x6, containerId, playerInventory, guiContainer, GUI_ROWS);
            this.guiContainer = guiContainer;
            populatePage(tracker, 0);
        }

        private void populatePage(ServerPlayer tracker, int requestedPage) {
            List<ServerPlayer> candidates = getOnlineCandidates(tracker);
            this.totalPages = Math.max(1, (candidates.size() + PLAYER_SLOTS_PER_PAGE - 1) / PLAYER_SLOTS_PER_PAGE);
            this.page = Math.max(0, Math.min(requestedPage, this.totalPages - 1));

            for (int i = 0; i < GUI_SLOTS; i++) {
                this.guiContainer.setItem(i, ItemStack.EMPTY);
            }
            for (int i = 0; i < PLAYER_SLOTS_PER_PAGE; i++) {
                this.slotTargets[i] = null;
            }

            int start = this.page * PLAYER_SLOTS_PER_PAGE;
            int end = Math.min(candidates.size(), start + PLAYER_SLOTS_PER_PAGE);
            for (int i = start; i < end; i++) {
                int slot = i - start;
                ServerPlayer candidate = candidates.get(i);
                this.slotTargets[slot] = candidate.getUUID();
                this.guiContainer.setItem(slot, createPlayerHeadItem(candidate));
            }

            ItemStack filler = new ItemStack(Items.GLASS_PANE);
            filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
            for (int slot = PLAYER_SLOTS_PER_PAGE; slot < GUI_SLOTS; slot++) {
                this.guiContainer.setItem(slot, filler.copy());
            }

            if (this.page > 0) {
                ItemStack prev = new ItemStack(Items.ARROW);
                prev.set(
                        DataComponents.CUSTOM_NAME,
                        Component.literal("Previous Page")
                                .withStyle(style -> style.withColor(ChatFormatting.YELLOW).withItalic(false))
                );
                this.guiContainer.setItem(45, prev);
            }

            ItemStack pageInfo = new ItemStack(Items.COMPASS);
            pageInfo.set(
                    DataComponents.CUSTOM_NAME,
                    Component.literal("Page " + (this.page + 1) + " / " + this.totalPages)
                            .withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false))
            );
            this.guiContainer.setItem(49, pageInfo);

            if (this.page < this.totalPages - 1) {
                ItemStack next = new ItemStack(Items.ARROW);
                next.set(
                        DataComponents.CUSTOM_NAME,
                        Component.literal("Next Page")
                                .withStyle(style -> style.withColor(ChatFormatting.YELLOW).withItalic(false))
                );
                this.guiContainer.setItem(53, next);
            }
        }

        private static ItemStack createPlayerHeadItem(ServerPlayer candidate) {
            ItemStack head = new ItemStack(Items.PLAYER_HEAD);
            GameProfile profile = candidate.getGameProfile();
            if (profile != null) {
                PropertyMap properties = profile.properties() != null ? profile.properties() : PropertyMap.EMPTY;
                GameProfile resolved = new GameProfile(profile.id(), profile.name(), properties);
                head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(resolved));
            }
            head.set(
                    DataComponents.CUSTOM_NAME,
                    Component.literal(candidate.getName().getString())
                            .withStyle(style -> style.withColor(ChatFormatting.AQUA).withItalic(false))
            );
            head.set(
                    DataComponents.LORE,
                    new ItemLore(List.of(
                            Component.literal("Click to track this player.")
                                    .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false))
                    ))
            );
            return head;
        }

        @Override
        public boolean stillValid(Player player) {
            return player.isAlive() && player instanceof ServerPlayer sp && !findHeldTracker(sp).isEmpty();
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
            return false;
        }

        @Override
        public boolean canDragTo(Slot slot) {
            return false;
        }

        @Override
        public void clicked(int slotId, int button, ContainerInput input, Player player) {
            this.setCarried(ItemStack.EMPTY);
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return;
            }
            if (slotId >= 0 && slotId < GUI_SLOTS) {
                if (slotId == 45 && this.page > 0) {
                    populatePage(serverPlayer, this.page - 1);
                    this.broadcastFullState();
                    return;
                }
                if (slotId == 53 && this.page < this.totalPages - 1) {
                    populatePage(serverPlayer, this.page + 1);
                    this.broadcastFullState();
                    return;
                }
                if (slotId < PLAYER_SLOTS_PER_PAGE && this.slotTargets[slotId] != null) {
                    UUID targetUuid = this.slotTargets[slotId];
                    serverPlayer.closeContainer();
                    handleTargetSelection(serverPlayer, targetUuid);
                    return;
                }
            }
            this.broadcastFullState();
        }
    }
}
