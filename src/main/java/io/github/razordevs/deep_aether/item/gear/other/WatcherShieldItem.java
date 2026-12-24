package io.github.razordevs.deep_aether.item.gear.other;

import net.minecraft.world.item.ShieldItem;

public class WatcherShieldItem extends ShieldItem {
    public WatcherShieldItem(Properties properties) {
        super(properties);
    }

    /*
    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int useTick) {
        super.onUseTick(level, livingEntity, itemStack, useTick);
        if(level.isClientSide || (!level.getBlockState(livingEntity.blockPosition()).isAir() && !level.getBlockState(livingEntity.blockPosition()).is(Blocks.WATER))) return;

        level.getBlockState(livingEntity.blockPosition());
        var state = Blocks.LIGHT.defaultBlockState();
        state.setValue(WaterloggedTransparentBlock.WATERLOGGED, level.getBlockState(livingEntity.blockPosition()).is(Blocks.WATER));
        level.setBlock(livingEntity.blockPosition(), state, 3);
    }*/
}
