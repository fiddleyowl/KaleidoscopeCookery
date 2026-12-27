package com.github.ysbbbbbb.kaleidoscopecookery.datagen.tag;

import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.world.entity.EntityTypeIds;

import java.util.concurrent.CompletableFuture;

public class TagEntityType extends EntityTypeTagsProvider {
    public TagEntityType(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(TagMod.PIG_OIL_SOURCE)
                .add(EntityTypeIds.PIG, EntityTypeIds.PIGLIN, EntityTypeIds.PIGLIN_BRUTE, EntityTypeIds.HOGLIN, EntityTypeIds.ZOMBIFIED_PIGLIN, EntityTypeIds.ZOGLIN);

        this.tag(TagMod.MILLSTONE_BIND_BLACKLIST).add(EntityTypeIds.PLAYER);

        this.tag(TagMod.RICE_GROWTH_BOOSTER).add(
                EntityTypeIds.COD, EntityTypeIds.SALMON, EntityTypeIds.TROPICAL_FISH,
                EntityTypeIds.PUFFERFISH, EntityTypeIds.TADPOLE, EntityTypeIds.AXOLOTL
        );
    }
}
