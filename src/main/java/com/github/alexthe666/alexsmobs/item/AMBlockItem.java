package com.github.alexthe666.alexsmobs.item;

import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.registries.DeferredHolder;

public class AMBlockItem extends BlockItem implements CustomTabBehavior {

    private final DeferredHolder<Block, Block> blockSupplier;

    public AMBlockItem(DeferredHolder<Block, Block> blockSupplier, Item.Properties props) {
        super((Block)null, props);
        this.blockSupplier = blockSupplier;
    }

    @Override
    public Block getBlock() {
        return blockSupplier.get();
    }

    public boolean canFitInsideCraftingRemainingItems() {
        return !(blockSupplier.get() instanceof ShulkerBoxBlock);
    }

    @Override
    public void onDestroyed(ItemEntity itemEntity, DamageSource damageSource) {
        if (this.blockSupplier.get() instanceof ShulkerBoxBlock) {
            ItemStack itemstack = itemEntity.getItem();
            CustomData customData = itemstack.get(DataComponents.BLOCK_ENTITY_DATA);
            if (customData != null) {
                CompoundTag compoundtag = customData.copyTag();
                if (compoundtag.contains("Items", 9)) {
                    ListTag listtag = compoundtag.getList("Items", 10);
                    ItemUtils.onContainerDestroyed(itemEntity, listtag.stream().map(CompoundTag.class::cast).map(tag -> ItemStack.parseOptional(itemEntity.level().registryAccess(), tag)).toList());
                }
            }
        }
    }


    @Override
    public boolean canBeHurtBy(ItemStack stack, DamageSource damage) {
        return (this != AMBlockRegistry.TRANSMUTATION_TABLE.get().asItem() || !damage.is(DamageTypeTags.IS_EXPLOSION));
    }

    @Override
    public void fillItemCategory(CreativeModeTab.Output contents) {
        if(blockSupplier.equals(AMBlockRegistry.SAND_CIRCLE) || blockSupplier.equals(AMBlockRegistry.RED_SAND_CIRCLE)){

        }else{
            contents.accept(this);
        }
    }

    public InteractionResult useOn(UseOnContext context) {
        return blockSupplier.equals(AMBlockRegistry.TRIOPS_EGGS) ? InteractionResult.PASS : super.useOn(context);
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if(blockSupplier.equals(AMBlockRegistry.TRIOPS_EGGS)){
            BlockHitResult blockhitresult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            BlockHitResult blockhitresult1 = blockhitresult.withPosition(blockhitresult.getBlockPos().above());
            InteractionResult interactionresult = super.useOn(new UseOnContext(player, hand, blockhitresult1));
            return new InteractionResultHolder<>(interactionresult, player.getItemInHand(hand));
        }else{
            return super.use(level, player, hand);
        }
    }
}
