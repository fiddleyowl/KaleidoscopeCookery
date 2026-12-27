package com.github.ysbbbbbb.kaleidoscopecookery.datagen;

import com.github.ysbbbbbb.kaleidoscopecookery.datagen.advancement.BaseAdvancement;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;

public class AdvancementGenerator extends AdvancementSubProvider {
    public AdvancementGenerator(BootstrapContext<Advancement> output) {
        super(output);
    }

    @Override
    public void generate() {
        BaseAdvancement.generate(output);
    }
}
