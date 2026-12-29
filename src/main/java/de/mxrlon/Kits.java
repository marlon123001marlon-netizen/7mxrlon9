package de.mxrlon;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.level.Level;
import org.slf4j.LoggerFactory;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.Objects;

/** Speichern, Laden und Zeichnen der Inventare. Slotnummern wie im Spielerinventar (0-40). */
public class Kits {
    private static final org.slf4j.Logger LOG = LoggerFactory.getLogger("7mxrlon");
    private static final Map<JsonElement, ItemStack> CACHE = new IdentityHashMap<>();
    private static Object cacheRegistries;

    public static Config.Kit active() {
        int i = Config.data.activeKit;
        return i >= 0 && i < Config.data.kits.size() ? Config.data.kits.get(i) : null;
    }

    public static ItemStack get(Config.Kit kit, int slot) {
        JsonElement json = kit.slots.get(String.valueOf(slot));
        var level = Minecraft.getInstance().level;
        if (json == null || level == null) return ItemStack.EMPTY;
        // Nach Welt- oder Serverwechsel gelten andere Registries (z. B. Enchantments), also neu einlesen
        if (cacheRegistries != level.registryAccess()) {
            CACHE.clear();
            cacheRegistries = level.registryAccess();
        }
        return CACHE.computeIfAbsent(json, key -> parse(key, level));
    }

    /** Neue Einträge sind SNBT-Text (behält Zahlentypen der Server-Daten), alte sind JSON. */
    private static ItemStack parse(JsonElement json, Level level) {
        try {
            var result = json.isJsonPrimitive()
                    ? ItemStack.CODEC.parse(level.registryAccess().createSerializationContext(NbtOps.INSTANCE),
                            TagParser.parseCompoundFully(json.getAsString()))
                    : ItemStack.CODEC.parse(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), json);
            return result.result().orElse(ItemStack.EMPTY);
        } catch (Exception e) {
            LOG.warn("Gespeichertes Item konnte nicht gelesen werden", e);
            return ItemStack.EMPTY;
        }
    }

    private static Optional<String> encode(ItemStack stack, Level level) {
        return ItemStack.CODEC.encodeStart(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), stack)
                .result().map(Object::toString);
    }

    public static void set(Config.Kit kit, int slot, ItemStack stack) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (stack.isEmpty()) {
            kit.slots.remove(String.valueOf(slot));
            return;
        }
        var text = encode(stack, level);
        if (text.isEmpty()) {
            // Server-Item mit ungültigen Daten: Aussehen, Name und Verzauberungen einzeln retten
            ItemStack safe = new ItemStack(stack.getItem(), Math.min(stack.getCount(), 99));
            for (var type : List.of(DataComponents.ITEM_MODEL, DataComponents.CUSTOM_MODEL_DATA,
                    DataComponents.CUSTOM_NAME, DataComponents.ITEM_NAME, DataComponents.LORE,
                    DataComponents.ENCHANTMENTS, DataComponents.ENCHANTMENT_GLINT_OVERRIDE,
                    DataComponents.CUSTOM_DATA, DataComponents.DYED_COLOR, DataComponents.TRIM,
                    DataComponents.PROFILE)) {
                ItemStack attempt = safe.copy();
                copy(stack, attempt, type);
                if (encode(attempt, level).isPresent()) safe = attempt;
            }
            text = encode(safe, level);
        }
        text.ifPresent(value -> kit.slots.put(String.valueOf(slot), new JsonPrimitive(value)));
    }

    private static <T> void copy(ItemStack from, ItemStack to, DataComponentType<T> type) {
        T value = from.get(type);
        if (value != null) to.set(type, value);
    }

    public static int[] pos(int slot) {
        if (slot < 9) return new int[]{8 + slot * 18, 142};
        if (slot < 36) return new int[]{8 + (slot % 9) * 18, 84 + (slot / 9 - 1) * 18};
        if (slot < 40) return new int[]{8, 8 + (39 - slot) * 18};
        return new int[]{77, 62};
    }

    /** 0 = keine Markierung, sonst Farbe: rot falsch/fehlt, gelb andere Enchants/Anzahl, grün richtig. */
    private static int status(ItemStack wanted, ItemStack actual) {
        if (wanted.isEmpty()) return actual.isEmpty() ? 0 : 0xA0E5383B;
        if (!ItemStack.isSameItem(wanted, actual) || !Objects.equals(
                wanted.get(DataComponents.POTION_CONTENTS), actual.get(DataComponents.POTION_CONTENTS))) return 0xA0E5383B;
        boolean otherEnchants = !wanted.getEnchantments().isEmpty()
                && !wanted.getEnchantments().equals(actual.getEnchantments());
        return otherEnchants || actual.getCount() < wanted.getCount() ? 0xA0F2C230 : 0xA03FCB5A;
    }

    public static void draw(GuiGraphics g, int x, int y, Config.Kit kit, boolean compare) {
        var mc = Minecraft.getInstance();
        g.fill(x, y, x + 176, y + 166, 0xFF000000);
        g.fill(x + 1, y + 1, x + 175, y + 165, 0xFFC6C6C6);
        g.fill(x + 26, y + 8, x + 75, y + 78, 0xFF101014);
        for (int slot = 0; slot <= 40; slot++) {
            int sx = x + pos(slot)[0], sy = y + pos(slot)[1];
            g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFFFFFFFF);
            g.fill(sx - 1, sy - 1, sx + 16, sy + 16, 0xFF373737);
            g.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
            ItemStack wanted = get(kit, slot);
            if (compare && mc.player != null) {
                int color = status(wanted, mc.player.getInventory().getItem(slot));
                if (color != 0) g.fill(sx, sy, sx + 16, sy + 16, color);
            }
            if (!wanted.isEmpty()) {
                g.renderItem(wanted, sx, sy);
                g.renderItemDecorations(mc.font, wanted, sx, sy);
            }
        }
    }
}
