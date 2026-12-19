package io.github.razordevs.deep_aether.datagen;

import io.github.razordevs.deep_aether.DeepAether;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class DADatagenUtils {

    public static Block fetchBlock(String name) {
        return BuiltInRegistries.BLOCK.get(DeepAether.get(name));
    }

    public static Item fetchItem(String name) {
        return BuiltInRegistries.ITEM.get(DeepAether.get(name));
    }
}
