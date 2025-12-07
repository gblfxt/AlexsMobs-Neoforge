package com.github.alexthe666.alexsmobs.enchantment;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Enchantments are now data-driven in 1.21.
 * Define them in data/alexsmobs/enchantment/ JSON files.
 * This class provides ResourceKeys for referencing them.
 */
public class AMEnchantmentRegistry {

    public static final ResourceKey<Enchantment> STRADDLE_JUMP = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "straddle_jump"));
    public static final ResourceKey<Enchantment> STRADDLE_LAVAWAX = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "lavawax"));
    public static final ResourceKey<Enchantment> STRADDLE_SERPENTFRIEND = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "serpentfriend"));
    public static final ResourceKey<Enchantment> STRADDLE_BOARDRETURN = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "board_return"));
}
