package org.uiop.easyplacefix.until;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class PlayerBlockAction {

    public static class openScreenAction {
        private static final AtomicInteger COUNT = new AtomicInteger();

        public static boolean run() {
            return COUNT.get() == 0;
        }

        public static void begin() {
            COUNT.incrementAndGet();
        }

        public static void finish() {
            COUNT.updateAndGet(count -> Math.max(0, count - 1));
        }

        public static void reset() {
            COUNT.set(0);
        }
    }

    public static class openSignEditorAction {
        private static final AtomicInteger COUNT = new AtomicInteger();

        public static boolean run() {
            return COUNT.get() == 0;
        }

        public static void begin() {
            COUNT.incrementAndGet();
        }

        public static void finish() {
            COUNT.updateAndGet(count -> Math.max(0, count - 1));
        }

        public static void reset() {
            COUNT.set(0);
        }
    }

    public static class useItemOnAction {
        private static final long BASE_PLACEMENT_COOLDOWN_MILLIS = 100;
        private static final int MAX_TRACKED_POSITIONS = 4096;
        private static final Map<BlockPos, Long> lastPlacementTimeMap = new HashMap<>();
        private static final AtomicReference<BlockState> PENDING_PISTON_STATE = new AtomicReference<>();
        private static long placementChecks;

        public static synchronized boolean isPlacementCooling(BlockPos pos) {
            long now = System.nanoTime();
            long cooldownNanos = getPlacementCooldownNanos();
            Long lastPlaceTime = lastPlacementTimeMap.get(pos);
            if (lastPlaceTime != null && now - lastPlaceTime < cooldownNanos) {
                return true;
            }

            if ((++placementChecks & 63) == 0 || lastPlacementTimeMap.size() >= MAX_TRACKED_POSITIONS) {
                lastPlacementTimeMap.entrySet().removeIf(entry ->
                        now - entry.getValue() >= cooldownNanos);
            }

            if (!lastPlacementTimeMap.containsKey(pos)
                    && lastPlacementTimeMap.size() >= MAX_TRACKED_POSITIONS) {
                return true;
            }
            lastPlacementTimeMap.put(pos, now);
            return false;
        }

        private static long getPlacementCooldownNanos() {
            MinecraftClient client = MinecraftClient.getInstance();
            PlayerListEntry playerEntry = client.player == null || client.getNetworkHandler() == null
                    ? null
                    : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            long pingMillis = playerEntry == null ? 0 : Math.max(0, playerEntry.getLatency());
            return TimeUnit.MILLISECONDS.toNanos(BASE_PLACEMENT_COOLDOWN_MILLIS + pingMillis);
        }

        public static void preparePistonPlacement(BlockState state) {
            PENDING_PISTON_STATE.set(state);
        }

        public static BlockState consumePistonPlacement() {
            return PENDING_PISTON_STATE.getAndSet(null);
        }

        public static synchronized void reset() {
            lastPlacementTimeMap.clear();
            placementChecks = 0;
            PENDING_PISTON_STATE.set(null);
        }
    }
}
