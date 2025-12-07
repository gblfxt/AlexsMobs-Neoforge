package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

/**
 * Armor materials in 1.21 are now data-driven records registered in a registry.
 * This class provides static holders for the armor materials.
 */
public class AMArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> DEF_REG = DeferredRegister.create(Registries.ARMOR_MATERIAL, AlexsMobs.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ROADRUNNER = registerMaterial("roadrunner",
            createDefense(3, 3, 3, 3), 20, SoundEvents.ARMOR_EQUIP_TURTLE, 0, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CROCODILE = registerMaterial("crocodile",
            createDefense(2, 5, 7, 3), 25, SoundEvents.ARMOR_EQUIP_TURTLE, 1, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CENTIPEDE = registerMaterial("centipede",
            createDefense(6, 6, 6, 6), 22, SoundEvents.ARMOR_EQUIP_TURTLE, 0.5F, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MOOSE = registerMaterial("moose",
            createDefense(3, 3, 3, 3), 21, SoundEvents.ARMOR_EQUIP_TURTLE, 0.5F, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> RACCOON = registerMaterial("raccoon",
            createDefense(3, 3, 3, 3), 21, SoundEvents.ARMOR_EQUIP_LEATHER, 2.5F, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SOMBRERO = registerMaterial("sombrero",
            createDefense(2, 2, 2, 2), 30, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SPIKED_TURTLE_SHELL = registerMaterial("spiked_turtle_shell",
            createDefense(3, 3, 3, 3), 30, SoundEvents.ARMOR_EQUIP_TURTLE, 1F, 0.2F, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FEDORA = registerMaterial("fedora",
            createDefense(2, 2, 2, 2), 30, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EMU = registerMaterial("emu",
            createDefense(4, 4, 4, 4), 20, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TARANTULA_HAWK_ELYTRA = registerMaterial("tarantula_hawk_elytra",
            createDefense(3, 3, 3, 3), 5, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FROSTSTALKER = registerMaterial("froststalker",
            createDefense(3, 3, 3, 3), 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ROCKY_ROLLER = registerMaterial("rocky_roller",
            createDefense(2, 5, 7, 3), 10, SoundEvents.ARMOR_EQUIP_TURTLE, 0.5F, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FLYING_FISH = registerMaterial("flying_fish",
            createDefense(1, 1, 1, 1), 8, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NOVELTY_HAT = registerMaterial("novelty_hat",
            createDefense(2, 2, 2, 2), 30, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0, () -> Ingredient.EMPTY);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> KIMONO = registerMaterial("kimono",
            createDefense(3, 3, 3, 3), 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0, () -> Ingredient.EMPTY);

    private static EnumMap<ArmorItem.Type, Integer> createDefense(int boots, int leggings, int chestplate, int helmet) {
        EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.BOOTS, boots);
        map.put(ArmorItem.Type.LEGGINGS, leggings);
        map.put(ArmorItem.Type.CHESTPLATE, chestplate);
        map.put(ArmorItem.Type.HELMET, helmet);
        map.put(ArmorItem.Type.BODY, chestplate); // For body armor like horse armor
        return map;
    }

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> registerMaterial(
            String name,
            EnumMap<ArmorItem.Type, Integer> defense,
            int enchantmentValue,
            Holder<SoundEvent> equipSound,
            float toughness,
            float knockbackResistance,
            Supplier<Ingredient> repairIngredient) {

        return DEF_REG.register(name, () -> new ArmorMaterial(
                defense,
                enchantmentValue,
                equipSound,
                repairIngredient,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, name))),
                toughness,
                knockbackResistance
        ));
    }
}
