package com.sorrowmist.useless.content.blockentities;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** Stores one paged-menu position for each player who used a block entity. */
public final class PagedMenuPageMemory {
    private static final String TAG = "PagedMenuPages";

    private final Map<UUID, Integer> pages = new HashMap<>();
    private final Runnable markChanged;

    public PagedMenuPageMemory(Runnable markChanged) {
        this.markChanged = Objects.requireNonNull(markChanged, "markChanged");
    }

    public int get(UUID playerId) {
        return Math.max(0, pages.getOrDefault(playerId, 0));
    }

    public void set(UUID playerId, int page) {
        Objects.requireNonNull(playerId, "playerId");
        int normalized = Math.max(0, page);
        Integer previous = pages.get(playerId);
        if (normalized == 0) {
            if (previous == null) return;
            pages.remove(playerId);
            markChanged.run();
            return;
        }
        if (previous != null && previous == normalized) return;
        pages.put(playerId, normalized);
        markChanged.run();
    }

    public void load(ValueInput input) {
        pages.clear();
        if (!input.keySet().contains(TAG)) return;

        ValueInput savedPages = input.childOrEmpty(TAG);
        for (String key : savedPages.keySet()) {
            try {
                int page = savedPages.getIntOr(key, 0);
                if (page > 0) {
                    pages.put(UUID.fromString(key), page);
                }
            } catch (IllegalArgumentException ignored) {
                // 手工改过或损坏的存档里可能有不合法玩家键，忽略。
            }
        }
    }

    public void save(ValueOutput output) {
        if (pages.isEmpty()) {
            output.discard(TAG);
            return;
        }

        ValueOutput savedPages = output.child(TAG);
        pages.forEach((playerId, page) -> savedPages.putInt(playerId.toString(), page));
    }
}
