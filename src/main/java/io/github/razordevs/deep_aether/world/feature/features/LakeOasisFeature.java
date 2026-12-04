package io.github.razordevs.deep_aether.world.feature.features;

import com.aetherteam.aether.block.AetherBlocks;
import com.mojang.serialization.Codec;
import io.github.razordevs.deep_aether.init.DABlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * @see <a href="https://github.com/SAGUMEDREAM/ReverieDreams/blob/master/common/src/main/java/cc/thonly/reverie_dreams/world/gen/feature/FloatingIslandFeature.java">
 *     FloatingIslandFeature
 *     </a>
 */
public class LakeOasisFeature extends Feature<NoneFeatureConfiguration> {
    private static final int Y_THRESHOLD = 30;

    public LakeOasisFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        LevelAccessor world = ctx.level();
        BlockPos topPlane = ctx.origin().above(10 + world.getRandom().nextInt(Y_THRESHOLD));

        int rx = 12 + world.getRandom().nextInt(6);
        int ry = 7 + world.getRandom().nextInt(3);
        int rz = 12 + world.getRandom().nextInt(6);

        int ox = world.getRandom().nextInt(6) - 3;
        int oz = world.getRandom().nextInt(6) - 3;

        BlockPos lobeTopCenter = topPlane.offset(ox, 0, oz);
        generateHemisphereDownFlatTop(world, lobeTopCenter, rx, ry, rz);
        generateLake(world, lobeTopCenter, rx, ry, rz);
        decorateTop(world, lobeTopCenter, rx, rz, world.getRandom());
        return true;
    }

    private void sprinkleGrass(LevelAccessor world, BlockPos topCenter, int rx, int rz, RandomSource random) {
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                if (random.nextFloat() < 0.1f) {
                    BlockPos pos = topCenter.offset(x, 0, z);
                    if (world.getBlockState(pos).is(AetherBlocks.AETHER_GRASS_BLOCK.get()) && world.isEmptyBlock(pos.above())) {
                        world.setBlock(pos.above(), DABlocks.FEATHER_GRASS.get().defaultBlockState(), 3);
                    }
                }
            }
        }
    }


    private void generateLake(LevelAccessor world, BlockPos topCenter, int rx, int ry, int rz) {
        for (int x = -rx + 4; x <= rx - 4; x++) {
            for (int z = -rz + 4; z <= rz - 4; z++) {
                double proj = (x * x) / (double) ((rx - 4) * (rx - 4)) + (z * z) / (double) ((rz - 4) * (rz - 4));
                if (proj > 1.0)
                    continue;

                int maxDepth = (int) Math.floor(ry * Math.sqrt(1.0 - proj));
                if (maxDepth <= 0)
                    continue;

                for (int dy = 0; dy >= -maxDepth + 2; dy--) {
                    BlockPos offsetPos = topCenter.offset(x, dy, z);
                    if (this.canReplaceBlock(world.getBlockState(offsetPos))) {
                        world.setBlock(offsetPos, Blocks.WATER.defaultBlockState(), 2);
                    }
                }
            }
        }
    }


    private void decorateTop(LevelAccessor world, BlockPos topCenter, int rx, int rz, RandomSource random) {
        int decorations = 5 + random.nextInt(8);

        for (int i = 0; i < decorations; i++) {
            int x = random.nextInt(rx * 2 + 1) - rx;
            int z = random.nextInt(rz * 2 + 1) - rz;
            BlockPos pos = topCenter.offset(x, 0, z);
            if (!world.getBlockState(pos).is(AetherBlocks.AETHER_GRASS_BLOCK.get()))
                continue;
            BlockPos above = pos.above();
            if (!world.isEmptyBlock(above))
                continue;

            int roll = random.nextInt(2);
            switch (roll) {
                case 0, 2 -> {}
                case 1 -> world.setBlock(above, DABlocks.AERLAVENDER.get().defaultBlockState(), 3);
            }
        }
        sprinkleGrass(world, topCenter, rx, rz, random);
    }


    private void generateHemisphereDownFlatTop(LevelAccessor world, BlockPos topCenter, int rx, int ry, int rz) {
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                double proj = (x * x) / (double) (rx * rx) + (z * z) / (double) (rz * rz);
                if (proj > 1.0)
                    continue;

                int maxDepth = (int) Math.floor(ry * Math.sqrt(1.0 - proj));
                if (maxDepth <= 0)
                    continue;

                for (int dy = 0; dy >= -maxDepth; dy--) {
                    BlockPos pos = topCenter.offset(x, dy, z);

                    if (dy == 0) {
                        world.setBlock(pos, AetherBlocks.AETHER_GRASS_BLOCK.get().defaultBlockState(), 3);
                    } else if (dy >= -2) {
                        world.setBlock(pos, AetherBlocks.AETHER_DIRT.get().defaultBlockState(), 3);
                    } else {
                        world.setBlock(pos, AetherBlocks.HOLYSTONE.get().defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    private boolean canReplaceBlock(BlockState state) {
        return !state.is(BlockTags.FEATURES_CANNOT_REPLACE);
    }
}