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
    It bothers me so much that there's a BushBlock with a full hitbox, then only a TallGrassBlock with a smaller one, but
    also expects to be 2 blocks high.
    Btw, lots of our plants and flowers do not derive from the Aether bush so they can be placed anywhere.
*/
public class AetherShortGrassBlock extends AetherBushBlock implements IShearable {
    public static final MapCodec<AetherShortGrassBlock> CODEC = simpleCodec(AetherShortGrassBlock::new);
    protected static final VoxelShape SHAPE = Block.box(2.0F, 0.0F, 2.0F, 14.0F, 13.0F, 14.0F);

    public MapCodec<AetherShortGrassBlock> codec() {
        return CODEC;
    }

    public AetherShortGrassBlock(Properties properties) {
        super(properties);
    }

    protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
