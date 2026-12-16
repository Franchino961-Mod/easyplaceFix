package org.uiop.easyplacefix.until;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayDeque;
import java.util.Objects;

public final class ClientTaskScheduler {
    private static final ArrayDeque<ScheduledTask> TASKS = new ArrayDeque<>();

    private ClientTaskScheduler() {
    }

    public static void schedule(int delayTicks, Runnable action) {
        if (delayTicks < 1) {
            throw new IllegalArgumentException("delayTicks must be at least one");
        }

        ScheduledTask task = new ScheduledTask(delayTicks, Objects.requireNonNull(action, "action"));
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.isOnThread()) {
            TASKS.addLast(task);
        } else {
            client.execute(() -> TASKS.addLast(task));
        }
    }

    public static void tick() {
        int tasksToProcess = TASKS.size();
        for (int i = 0; i < tasksToProcess; i++) {
            if (TASKS.isEmpty()) {
                return;
            }
            ScheduledTask task = TASKS.removeFirst();
            if (--task.remainingTicks == 0) {
                task.action.run();
            } else {
                TASKS.addLast(task);
            }
        }
    }

    public static void clear() {
        TASKS.clear();
    }

    private static final class ScheduledTask {
        private int remainingTicks;
        private final Runnable action;

        private ScheduledTask(int remainingTicks, Runnable action) {
            this.remainingTicks = remainingTicks;
            this.action = action;
        }
    }
}
