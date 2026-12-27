package com.github.ysbbbbbb.kaleidoscopecookery.datagen.tag;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.world.entity.EntityTypes;

import java.util.concurrent.CompletableFuture;

public class TagEntityType extends EntityTypeTagsProvider {
    public TagEntityType(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider, KaleidoscopeCookery.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(TagMod.PIG_OIL_SOURCE)
                .add(EntityTypes.PIG, EntityTypes.PIGLIN, EntityTypes.PIGLIN_BRUTE, EntityTypes.HOGLIN, EntityTypes.ZOMBIFIED_PIGLIN, EntityTypes.ZOGLIN);

        this.tag(TagMod.MILLSTONE_BIND_BLACKLIST).add(EntityTypes.PLAYER);

        this.tag(TagMod.RICE_GROWTH_BOOSTER).add(
                EntityTypes.COD, EntityTypes.SALMON, EntityTypes.TROPICAL_FISH,
                EntityTypes.PUFFERFISH, EntityTypes.TADPOLE, EntityTypes.AXOLOTL
        );
    }
}
