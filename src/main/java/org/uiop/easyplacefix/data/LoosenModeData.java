package org.uiop.easyplacefix.data;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public final class LoosenModeData {
    private static final Logger LOGGER = LoggerFactory.getLogger("EasyPlaceFix");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_FILE =
            FabricLoader.getInstance().getConfigDir().resolve("loosenMode.json");
    private static final Type ITEM_IDS_TYPE = new TypeToken<Set<Integer>>() {}.getType();

    private static final Set<Item> ITEMS = new HashSet<>();

    static {
        loadFromFile();
    }

    private LoosenModeData() {
    }

    private static void loadFromFile() {
        ITEMS.clear();

        if (Files.notExists(CONFIG_FILE)) {
            saveToFile(Set.of());
            return;
        }

        try (var reader = Files.newBufferedReader(CONFIG_FILE, StandardCharsets.UTF_8)) {
            Set<Integer> itemIds = GSON.fromJson(reader, ITEM_IDS_TYPE);
            if (itemIds == null) {
                throw new JsonParseException("Expected a JSON array of item IDs");
            }

            for (Integer itemId : itemIds) {
                if (itemId == null || itemId < 0) {
                    LOGGER.warn("Ignoring invalid item ID in {}", CONFIG_FILE);
                    continue;
                }

                Item item = Item.byRawId(itemId);
                if (item == null || item == Items.AIR) {
                    LOGGER.warn("Ignoring unknown item ID {} in {}", itemId, CONFIG_FILE);
                    continue;
                }

                ITEMS.add(item);
            }
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Failed to load loosen mode item configuration from {}", CONFIG_FILE, exception);
            ITEMS.clear();
        }
    }

    public static boolean contains(Item item) {
        return ITEMS.contains(item);
    }

    public static void saveToFile(Collection<ItemStack> itemStacks) {
        Set<Integer> itemIds = new HashSet<>();
        Set<Item> savedItems = new HashSet<>();
        for (ItemStack stack : itemStacks) {
            if (stack != null && !stack.isEmpty()) {
                Item item = stack.getItem();
                savedItems.add(item);
                itemIds.add(Item.getRawId(item));
            }
        }

        Path parent = CONFIG_FILE.getParent();
        Path temporaryFile = null;
        try {
            Files.createDirectories(parent);
            temporaryFile = Files.createTempFile(parent, "loosenMode", ".tmp");
            try (var writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8)) {
                GSON.toJson(itemIds, writer);
            }

            try {
                Files.move(temporaryFile, CONFIG_FILE, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, CONFIG_FILE, StandardCopyOption.REPLACE_EXISTING);
            }

            ITEMS.clear();
            ITEMS.addAll(savedItems);
        } catch (IOException exception) {
            LOGGER.error("Failed to save loosen mode item configuration to {}", CONFIG_FILE, exception);
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException exception) {
                    LOGGER.warn("Failed to remove temporary configuration file {}", temporaryFile, exception);
                }
            }
        }
    }
}
