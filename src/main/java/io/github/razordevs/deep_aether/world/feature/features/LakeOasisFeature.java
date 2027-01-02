package io.github.razordevs.deep_aether.world.feature.features;

import com.aetherteam.aether.block.AetherBlocks;
import com.mojang.serialization.Codec;
import io.github.razordevs.deep_aether.DeepAether;
import io.github.razordevs.deep_aether.init.DABlocks;
import io.github.razordevs.deep_aether.util.DAStructureUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * @see <a href="https://github.com/SAGUMEDREAM/ReverieDreams/blob/master/common/src/main/java/cc/thonly/reverie_dreams/world/gen/feature/FloatingIslandFeature.java">
 *     FloatingIslandFeature
 *     </a>
 */
public class LakeOasisFeature extends Feature<NoneFeatureConfiguration> {
    //TODO: Make a FeatureConfiguration for blocks and more customization
    private static final int Y_THRESHOLD = 20;
    private static final int GRAVITITE_PROBABILITY = 500; // 1 in N
    private static final double ISLAND_EDGE_SMOOTHNESS = .12;
    private static final double LAKE_EDGE_SMOOTHNESS = .15;
    private static final double INNER_PROJ_CIRCLE = .72;

    public LakeOasisFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        LevelAccessor world = ctx.level();
        var level = ctx.level().getLevel();
        var rand = world.getRandom();
        BlockPos topPlane = ctx.origin().above(10 + rand.nextInt(Y_THRESHOLD));

        int rx = 12 + rand.nextInt(6);
        int ry = 10 + rand.nextInt(3);
        int rz = 12 + rand.nextInt(6);

        int ox = rand.nextInt(6) - 3;
        int oz = rand.nextInt(6) - 3;

        var noise = new SimplexNoise(rand);

        BlockPos lobeTopCenter = topPlane.offset(ox, 0, oz);
        generateIsland(world, lobeTopCenter, rx, ry, rz, noise, world.getRandom());
        decorateTop(world, lobeTopCenter, rx, rz, world.getRandom());

        var wellPos = lobeTopCenter.offset(0, -7, 0);
        DAStructureUtils.generateStructure(level, wellPos, DeepAether.get("wells/well_" + (rand.nextInt(3) + 1)));
        return true;
    }

    private void sprinkleGrass(LevelAccessor world, BlockPos topCenter, int rx, int rz, RandomSource random) {
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                if (random.nextFloat() < 0.15f) {
                    BlockPos pos = topCenter.offset(x, 0, z);
                    if (world.getBlockState(pos).is(AetherBlocks.AETHER_GRASS_BLOCK.get()) && world.isEmptyBlock(pos.above())) {
                        BlockState state;
                        if(random.nextBoolean()){
                            state = DABlocks.BUSHY_GRASS.get().defaultBlockState();
                        } else {
                            state = DABlocks.BUSHY_GRASS_SHOOTS.get().defaultBlockState();
                        }
                        world.setBlock(pos.above(), state, 3);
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
            for (int j = 1; j <= 2; j++) {
                BlockPos pos = topCenter.offset(x, j, z);
                if (!world.getBlockState(pos).is(AetherBlocks.AETHER_GRASS_BLOCK.get()))
                    continue;
                BlockPos above = pos.above();
                if (!world.isEmptyBlock(above))
                    continue;

                int roll = random.nextInt(2);
                switch (roll) {
                    case 0,
                         2 -> {
                    }
                    case 1 ->
                            world.setBlock(above, DABlocks.HIGHLAND_SHRUB.get().defaultBlockState(), 3);
                }
            }
        }
        sprinkleGrass(world, topCenter, rx, rz, random);
    }

    private void generateLake(LevelAccessor world, BlockPos topCenter, int rx, int ry, int rz, SimplexNoise noise) {
        for (int x = -rx + 4; x <= rx - 4; x++) {
            for (int z = -rz + 4; z <= rz - 4; z++) {
                var noiseValue = noise.getValue(x * LAKE_EDGE_SMOOTHNESS, z * LAKE_EDGE_SMOOTHNESS);
                double sampleX = x + noiseValue;
                double sampleZ = z + noiseValue;

                double proj = (sampleX * sampleX) / (double) ((rx - 4) * (rx - 4)) + (sampleZ * sampleZ) / (double) ((rz - 4) * (rz - 4));
                if (proj > 1.0)
                    continue;

                int maxDepth = (int) Math.floor(10 * Math.sqrt(1.0 - proj));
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


    private void generateIsland(LevelAccessor world, BlockPos topCenter, int rx, int ry, int rz, SimplexNoise noise, RandomSource random) {
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                double sampleX = x + noise.getValue(x * ISLAND_EDGE_SMOOTHNESS, z * ISLAND_EDGE_SMOOTHNESS);
                double sampleZ = z + noise.getValue(x * ISLAND_EDGE_SMOOTHNESS, z * ISLAND_EDGE_SMOOTHNESS);

                double proj = (sampleX * sampleX) / (double) (rx * rx) + (sampleZ * sampleZ) / (double) (rz * rz);
                if (proj > 1.0)
                    continue;

                int maxDepth = (int) Math.floor(ry * Math.sqrt(1.0 - proj));
                if (maxDepth <= 0)
                    continue;

                for (int dy = 0; dy >= -maxDepth; dy--) {
                    BlockPos pos = topCenter.offset(x, dy, z);
                    if (!this.canReplaceBlock(world.getBlockState(pos))) {
                        continue;
                    }

                    var state = AetherBlocks.AETHER_GRASS_BLOCK.get().defaultBlockState();

                    if (dy == 0) {
                        if(proj > INNER_PROJ_CIRCLE)
                            state = AetherBlocks.AETHER_DIRT.get().defaultBlockState();
                        else
                            state = AetherBlocks.AETHER_GRASS_BLOCK.get().defaultBlockState();
                    } else if (dy >= -1 - random.nextInt(3)) {
                        state = AetherBlocks.AETHER_DIRT.get().defaultBlockState();
                    } else {
                        if (world.getRandom().nextInt(GRAVITITE_PROBABILITY) == 0)
                            state = AetherBlocks.GRAVITITE_ORE.get().defaultBlockState();
                        else
                            state = AetherBlocks.HOLYSTONE.get().defaultBlockState();
                    }
                    world.setBlock(pos, state, 3);
                }

                BlockPos pos = topCenter.offset(x, 1, z);
                if (!this.canReplaceBlock(world.getBlockState(pos))) {
                    continue;
                }
                if(proj > INNER_PROJ_CIRCLE)
                    world.setBlock(pos, AetherBlocks.AETHER_GRASS_BLOCK.get().defaultBlockState(), 3);
            }
        }
        this.generateLake(world, topCenter, rx, ry, rz, noise);
    }

    private boolean canReplaceBlock(BlockState state) {
        return !state.is(BlockTags.FEATURES_CANNOT_REPLACE);
    }
}