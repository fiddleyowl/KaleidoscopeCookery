package com.github.ysbbbbbb.kaleidoscopecookery.init;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

public class ModSoundType {
    public static final ResourceKey<BlockSoundSet> POT = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "pot"));
    public static final ResourceKey<BlockSoundSet> RECIPE_BLOCK = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "recipe_block"));
}
