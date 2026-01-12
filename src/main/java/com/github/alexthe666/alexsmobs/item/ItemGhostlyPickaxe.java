package com.github.alexthe666.alexsmobs.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class ItemGhostlyPickaxe extends PickaxeItem {

    public ItemGhostlyPickaxe(Properties props) {
        super(Tiers.IRON, props);
    }

    public static boolean shouldStoreInGhost(LivingEntity player, ItemStack stack){
        return player instanceof Player && ((Player)player).getInventory().getFreeSlot() == -1 ;
    }

    public float getDestroySpeed(ItemStack stack, BlockState blockState) {
        return blockState.is(BlockTags.MINEABLE_WITH_PICKAXE) ? 20.0F : 1.0F;
    }

    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity user) {
        if(shouldStoreInGhost(user, stack)){
            if(user instanceof Player){
                Player player = (Player)user;
                player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
                player.causeFoodExhaustion(0.005F);
            }
            if(!level.isClientSide){
                BlockEntity blockentity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
                Block.getDrops(state, (ServerLevel)level, pos, blockentity, user, stack).forEach((item) -> {
                    putItemInGhostInventoryOrDrop(user, stack, item);
                });
                state.spawnAfterBreak((ServerLevel)level, pos, stack, true);
                int exp = state.getExpDrop(level, pos, blockentity, user, stack);
                if(exp > 0){
                    state.getBlock().popExperience((ServerLevel)level, pos, exp);
                }
            }
        }
        return super.mineBlock(stack, level, state, pos, user);
    }

    private static void putItemInGhostInventoryOrDrop(LivingEntity user, ItemStack pickaxe, ItemStack item) {
        CompoundTag compoundtag = pickaxe.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        SimpleContainer container = new SimpleContainer(9);
        if(compoundtag.contains("Items")){
            ListTag itemsList = compoundtag.getList("Items", 10);
            for (int i = 0; i < itemsList.size(); i++) {
                CompoundTag itemTag = itemsList.getCompound(i);
                int slot = itemTag.getByte("Slot") & 255;
                if (slot >= 0 && slot < container.getContainerSize()) {
                    container.setItem(slot, ItemStack.parseOptional(user.level().registryAccess(), itemTag));
                }
            }
        }
        if(user instanceof Player){
            Player player = (Player) user;
            if(player.getInventory().add(item)){
                return;
            }else if(container.canAddItem(item)){
                ItemStack leftover = container.addItem(item);
                ListTag itemsList = new ListTag();
                for (int i = 0; i < container.getContainerSize(); i++) {
                    ItemStack stackAt = container.getItem(i);
                    if (!stackAt.isEmpty()) {
                        CompoundTag itemTag = new CompoundTag();
                        itemTag.putByte("Slot", (byte) i);
                        stackAt.save(user.level().registryAccess(), itemTag);
                        itemsList.add(itemTag);
                    }
                }
                compoundtag.put("Items", itemsList);
                pickaxe.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundtag));
                item = leftover;

            }
        }
        if(!item.isEmpty()){
            user.spawnAtLocation(item);
        }
    }

    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean offhand) {
        super.inventoryTick(stack, level, entity, i, offhand);
        if(entity instanceof Player){
            Player player = (Player) entity;
            if(player.tickCount % 3 == 0){
                CompoundTag compoundtag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                SimpleContainer container = new SimpleContainer(9);
                boolean flag = false;
                if(compoundtag.contains("Items")){
                    ListTag itemsList = compoundtag.getList("Items", 10);
                    for (int j = 0; j < itemsList.size(); j++) {
                        CompoundTag itemTag = itemsList.getCompound(j);
                        int slot = itemTag.getByte("Slot") & 255;
                        if (slot >= 0 && slot < container.getContainerSize()) {
                            container.setItem(slot, ItemStack.parseOptional(level.registryAccess(), itemTag));
                        }
                    }
                }
                for(int slot = 0; slot < container.getContainerSize(); slot++) {
                    ItemStack stackAt = container.getItem(slot);
                    if(!stackAt.isEmpty() && player.addItem(stackAt)){
                        container.removeItem(slot, stack.getCount());
                        flag = true;
                        break;
                    }
                }
                if (flag) {
                    ListTag itemsList = new ListTag();
                    for (int j = 0; j < container.getContainerSize(); j++) {
                        ItemStack stackAt = container.getItem(j);
                        if (!stackAt.isEmpty()) {
                            CompoundTag itemTag = new CompoundTag();
                            itemTag.putByte("Slot", (byte) j);
                            stackAt.save(level.registryAccess(), itemTag);
                            itemsList.add(itemTag);
                        }
                    }
                    compoundtag.put("Items", itemsList);
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundtag));
                }
            }
        }
    }

    public boolean isValidRepairItem(ItemStack pickaxe, ItemStack stack) {
        return stack.is(Items.PHANTOM_MEMBRANE);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, tooltip, flagIn);
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag compoundtag = customData.copyTag();
        if (compoundtag.contains("Items", 9)) {
            SimpleContainer container = new SimpleContainer(9);
            ListTag itemsList = compoundtag.getList("Items", 10);
            for (int k = 0; k < itemsList.size(); k++) {
                CompoundTag itemTag = itemsList.getCompound(k);
                int slot = itemTag.getByte("Slot") & 255;
                if (slot >= 0 && slot < container.getContainerSize()) {
                    container.setItem(slot, ItemStack.parseOptional(context.registries(), itemTag));
                }
            }
            int i = 0;
            int j = 0;

            for(int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack itemstack = container.getItem(slot);
                if (!itemstack.isEmpty()) {
                    ++j;
                    if (i <= 4) {
                        ++i;
                        MutableComponent mutablecomponent = itemstack.getHoverName().copy();
                        mutablecomponent.append(" x").append(String.valueOf(itemstack.getCount()));
                        tooltip.add(mutablecomponent.withStyle(ChatFormatting.DARK_AQUA));
                    }
                }
            }

            if (j - i > 0) {
                tooltip.add(Component.translatable("container.shulkerBox.more", j - i).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
            }
        }
    }

    private void dropAllContents(Level level, Vec3 vec3, ItemStack pickaxe){
        CustomData customData = pickaxe.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag compoundtag = customData.copyTag();
        if (compoundtag.contains("Items", 9)) {
            SimpleContainer container = new SimpleContainer(9);
            ListTag itemsList = compoundtag.getList("Items", 10);
            for (int i = 0; i < itemsList.size(); i++) {
                CompoundTag itemTag = itemsList.getCompound(i);
                int slot = itemTag.getByte("Slot") & 255;
                if (slot >= 0 && slot < container.getContainerSize()) {
                    container.setItem(slot, ItemStack.parseOptional(level.registryAccess(), itemTag));
                }
            }
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack itemstack = container.getItem(slot);
                if (!itemstack.isEmpty()) {
                    ItemEntity itemEntity = new ItemEntity(level, vec3.x, vec3.y, vec3.z, itemstack.copy());
                    if(level.addFreshEntity(itemEntity)){
                        container.removeItem(slot, itemstack.getCount());
                    }
                }
            }
            ListTag newItemsList = new ListTag();
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stackAt = container.getItem(i);
                if (!stackAt.isEmpty()) {
                    CompoundTag itemTag = new CompoundTag();
                    itemTag.putByte("Slot", (byte) i);
                    stackAt.save(level.registryAccess(), itemTag);
                    newItemsList.add(itemTag);
                }
            }
            compoundtag.put("Items", newItemsList);
            pickaxe.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundtag));
        }
    }

    public void onDestroyed(ItemEntity itemEntity) {
        dropAllContents(itemEntity.level(), itemEntity.position(), itemEntity.getItem());
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return 700;
    }
}
