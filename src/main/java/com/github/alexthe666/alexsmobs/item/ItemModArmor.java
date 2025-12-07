package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.NeoForgeMod;

import javax.annotation.Nullable;
import java.util.List;

public class ItemModArmor extends ArmorItem {
    private final Holder<ArmorMaterial> materialHolder;

    public ItemModArmor(Holder<ArmorMaterial> armorMaterial, ArmorItem.Type slot) {
        super(armorMaterial, slot, new Item.Properties());
        this.materialHolder = armorMaterial;
    }

    @Override
    public void initializeClient(java.util.function.Consumer<IClientItemExtensions> consumer) {
        consumer.accept((IClientItemExtensions) AlexsMobs.PROXY.getArmorRenderProperties());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        if (this.materialHolder == AMArmorMaterials.CENTIPEDE) {
            tooltip.add(Component.translatable("item.alexsmobs.centipede_leggings.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.materialHolder == AMArmorMaterials.EMU) {
            tooltip.add(Component.translatable("item.alexsmobs.emu_leggings.desc").withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, context, tooltip, flagIn);
        if (this.materialHolder == AMArmorMaterials.ROADRUNNER) {
            tooltip.add(Component.translatable("item.alexsmobs.roadrunner_boots.desc").withStyle(ChatFormatting.BLUE));
        }
        if (this.materialHolder == AMArmorMaterials.RACCOON) {
            tooltip.add(Component.translatable("item.alexsmobs.frontier_cap.desc").withStyle(ChatFormatting.BLUE));
        }
        if (this.materialHolder == AMArmorMaterials.FROSTSTALKER) {
            tooltip.add(Component.translatable("item.alexsmobs.froststalker_helmet.desc").withStyle(ChatFormatting.AQUA));
        }
        if (this.materialHolder == AMArmorMaterials.ROCKY_ROLLER) {
            tooltip.add(Component.translatable("item.alexsmobs.rocky_chestplate.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.materialHolder == AMArmorMaterials.SOMBRERO && AlexsMobs.isAprilFools()) {
            tooltip.add(Component.translatable("item.alexsmobs.sombrero.special_desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.materialHolder == AMArmorMaterials.FLYING_FISH) {
            tooltip.add(Component.translatable("item.alexsmobs.flying_fish_boots.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.materialHolder == AMArmorMaterials.NOVELTY_HAT) {
            tooltip.add(Component.translatable("item.alexsmobs.novelty_hat.desc").withStyle(ChatFormatting.GRAY));
        }
        if (this.materialHolder == AMArmorMaterials.KIMONO) {
            tooltip.add(Component.translatable("item.alexsmobs.unsettling_kimono.desc").withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        if (this.materialHolder == AMArmorMaterials.CROCODILE) {
            return buildCrocAttributes();
        }
        if (this.materialHolder == AMArmorMaterials.MOOSE) {
            return buildMooseAttributes();
        }
        if (this.materialHolder == AMArmorMaterials.FLYING_FISH) {
            return buildFlyingFishAttributes();
        }
        if (this.materialHolder == AMArmorMaterials.KIMONO) {
            return buildKimonoAttributes();
        }
        return super.getDefaultAttributeModifiers();
    }

    private ItemAttributeModifiers buildCrocAttributes() {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(this.type.getSlot());
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "armor." + this.type.getName());

        ArmorMaterial mat = this.materialHolder.value();
        builder.add(Attributes.ARMOR, new AttributeModifier(id, mat.getDefense(this.type), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, mat.toughness(), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(NeoForgeMod.SWIM_SPEED, new AttributeModifier(id, 1.0, AttributeModifier.Operation.ADD_VALUE), slotGroup);
        if (mat.knockbackResistance() > 0) {
            builder.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, mat.knockbackResistance(), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        }
        return builder.build();
    }

    private ItemAttributeModifiers buildFlyingFishAttributes() {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(this.type.getSlot());
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "armor." + this.type.getName());

        ArmorMaterial mat = this.materialHolder.value();
        builder.add(Attributes.ARMOR, new AttributeModifier(id, mat.getDefense(this.type), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, mat.toughness(), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(NeoForgeMod.SWIM_SPEED, new AttributeModifier(id, 0.5, AttributeModifier.Operation.ADD_VALUE), slotGroup);
        return builder.build();
    }

    private ItemAttributeModifiers buildMooseAttributes() {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(this.type.getSlot());
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "armor." + this.type.getName());

        ArmorMaterial mat = this.materialHolder.value();
        builder.add(Attributes.ARMOR, new AttributeModifier(id, mat.getDefense(this.type), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, mat.toughness(), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE), slotGroup);
        if (mat.knockbackResistance() > 0) {
            builder.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, mat.knockbackResistance(), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        }
        return builder.build();
    }

    private ItemAttributeModifiers buildKimonoAttributes() {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(this.type.getSlot());
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "armor." + this.type.getName());

        ArmorMaterial mat = this.materialHolder.value();
        builder.add(Attributes.ARMOR, new AttributeModifier(id, mat.getDefense(this.type), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, mat.toughness(), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE), slotGroup);
        return builder.build();
    }

    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (this.materialHolder == AMArmorMaterials.CROCODILE) {
            return "alexsmobs:textures/armor/crocodile_chestplate.png";
        } else if (this.materialHolder == AMArmorMaterials.ROADRUNNER) {
            return "alexsmobs:textures/armor/roadrunner_boots.png";
        } else if (this.materialHolder == AMArmorMaterials.CENTIPEDE) {
            return "alexsmobs:textures/armor/centipede_leggings.png";
        } else if (this.materialHolder == AMArmorMaterials.MOOSE) {
            return "alexsmobs:textures/armor/moose_headgear.png";
        } else if (this.materialHolder == AMArmorMaterials.RACCOON) {
            return "alexsmobs:textures/armor/frontier_cap.png";
        } else if (this.materialHolder == AMArmorMaterials.SOMBRERO) {
            return "alexsmobs:textures/armor/sombrero.png";
        } else if (this.materialHolder == AMArmorMaterials.SPIKED_TURTLE_SHELL) {
            return "alexsmobs:textures/armor/spiked_turtle_shell.png";
        } else if (this.materialHolder == AMArmorMaterials.FEDORA) {
            return "alexsmobs:textures/armor/fedora.png";
        } else if (this.materialHolder == AMArmorMaterials.EMU) {
            return "alexsmobs:textures/armor/emu_leggings.png";
        } else if (this.materialHolder == AMArmorMaterials.FROSTSTALKER) {
            return "alexsmobs:textures/armor/froststalker_helmet.png";
        } else if (this.materialHolder == AMArmorMaterials.ROCKY_ROLLER) {
            return "alexsmobs:textures/armor/rocky_chestplate.png";
        } else if (this.materialHolder == AMArmorMaterials.FLYING_FISH) {
            return "alexsmobs:textures/armor/flying_fish_boots.png";
        } else if (this.materialHolder == AMArmorMaterials.NOVELTY_HAT) {
            return "alexsmobs:textures/armor/novelty_hat.png";
        } else if (this.materialHolder == AMArmorMaterials.KIMONO) {
            return "alexsmobs:textures/armor/unsettling_kimono.png";
        }
        return null;
    }
}
