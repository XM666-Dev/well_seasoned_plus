package net.syrupstudios.wellseasoned.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.syrupstudios.wellseasoned.WellSeasoned;
import net.syrupstudios.wellseasoned.loaders.Platform;

import java.lang.reflect.Method;

/** Optional access to the live Partial Hearts setting and the player's pixel pattern. */
final class PartialHeartsCompat {
    private static final int SIZE = 9;
    private static PartialHeartsCompat instance = find();
    private final Method singleRow;
    private final Method createMask;

    private PartialHeartsCompat(Class<?> manager) throws NoSuchMethodException {
        singleRow = manager.getMethod("isSingleRowHealth");
        createMask = manager.getMethod("createMask", float.class);
    }

    private static PartialHeartsCompat find() {
        if (!Platform.INSTANCE.isModLoaded("partialhearts")) return null;
        try {
            return new PartialHeartsCompat(Class.forName("net.dialingspoon.partialhearts.PatternManager"));
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // Older releases have no single-row mode.
            return null;
        }
    }

    static boolean singleRowEnabled() {
        if (instance == null) return false;
        try {
            return (boolean) instance.singleRow.invoke(null);
        } catch (ReflectiveOperationException | ClassCastException e) {
            disable(e);
            return false;
        }
    }

    private static void disable(Exception e) {
        instance = null;
        WellSeasoned.LOGGER.warn("Disabling Partial Hearts preview integration", e);
    }

    // The mask uses the fractional part of the last heart and special-cases very low health.
    // Pass the full scaled value, even when only one slot needs to be drawn.
    static boolean drawGain(GuiGraphics graphics, ResourceLocation sprite, int x, int y,
                            int slot, float current, float target) {
        float start = slot * 2.0F;
        float[] before;
        float[] after;
        try {
            before = current > start ? (float[]) instance.createMask.invoke(null, current) : null;
            after = target < start + 2 ? (float[]) instance.createMask.invoke(null, target) : null;
        } catch (ReflectiveOperationException | ClassCastException e) {
            disable(e);
            return false;
        }
        if (before == null && after == null) {
            ClientRenderCompat.blitHeart(graphics, sprite, x, y, SIZE);
            return true;
        }

        // Draw contiguous runs so custom patterns work without changing the mod's shader state.
        for (int row = 0; row < SIZE; row++) {
            int first = -1;
            for (int col = 0; col <= SIZE; col++) {
                int pixel = row * SIZE + col;
                if (col < SIZE && (before == null || before[pixel] == 1) && (after == null || after[pixel] == 0)) {
                    if (first < 0) first = col;
                } else if (first >= 0) {
                    /*? if >=1.20.5 {*/
                    graphics.blitSprite(sprite, SIZE, SIZE, first, row, x + first, y + row, col - first, 1);
                    /*?}*/
                    first = -1;
                }
            }
        }
        return true;
    }
}
