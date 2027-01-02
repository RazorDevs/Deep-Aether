package io.github.razordevs.deep_aether.block.natural;

import com.aetherteam.aether.block.natural.AetherBushBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.IShearable;

/*
    This is for grass which is higher than a block but it is not a DoublePlantBlock.
*/
public class AetherMediumGrassBlock extends AetherBushBlock implements IShearable {
    public static final MapCodec<AetherMediumGrassBlock> CODEC = simpleCodec(AetherMediumGrassBlock::new);
    protected static final VoxelShape SHAPE = Block.box(2.0F, 0.0F, 2.0F, 14.0F, 20.0F, 14.0F);

    public MapCodec<AetherMediumGrassBlock> codec() {
        return CODEC;
    }

    public AetherMediumGrassBlock(Properties properties) {
        super(properties);
    }

    protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
