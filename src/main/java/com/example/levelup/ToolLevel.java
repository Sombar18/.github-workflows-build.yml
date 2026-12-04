package com.example.levelup;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Guarda y calcula el progreso de una herramienta (usos, nivel y bonus). */
public final class ToolLevel {
    public static final String KEY_USES = "levelup_uses";

    /** Usos necesarios para subir un nivel. */
    public static final int USES_PER_LEVEL = 20;
    /** Nivel máximo. */
    public static final int MAX_LEVEL = 50;
    /** Mejora por nivel (0.02 = +2% por nivel, +100% en el nivel 50). */
    public static final double BONUS_PER_LEVEL = 0.02;

    private ToolLevel() {}

    public static boolean isWeapon(ItemStack stack) {
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES);
    }

    public static boolean isMiner(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES)
                || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES);
    }

    public static boolean isUpgradable(ItemStack stack) {
        return !stack.isEmpty() && (isWeapon(stack) || isMiner(stack));
    }

    public static int getUses(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return data.copyTag().getIntOr(KEY_USES, 0);
    }

    public static int getLevel(ItemStack stack) {
        return Math.min(MAX_LEVEL, getUses(stack) / USES_PER_LEVEL);
    }

    /** Usos acumulados dentro del nivel actual (0 a USES_PER_LEVEL - 1). */
    public static int getProgress(ItemStack stack) {
        return getUses(stack) % USES_PER_LEVEL;
    }

    /** Mejora actual como fracción: 0.10 = +10%. */
    public static double getBonus(ItemStack stack) {
        return getLevel(stack) * BONUS_PER_LEVEL;
    }

    /**
     * Suma un uso. Devuelve el nivel nuevo si el ítem acaba de subir de nivel,
     * o -1 si no subió.
     */
    public static int addUse(ItemStack stack) {
        int maxUses = MAX_LEVEL * USES_PER_LEVEL;
        int uses = getUses(stack);
        if (uses >= maxUses) {
            return -1;
        }

        int newUses = uses + 1;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(KEY_USES, newUses));

        return newUses % USES_PER_LEVEL == 0 ? newUses / USES_PER_LEVEL : -1;
    }
}
