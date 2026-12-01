package com.github.ysbbbbbb.kaleidoscopecookery.client.resources;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ItemRenderReplacerReloadListener implements ResourceManagerReloadListener {
    public static final ItemRenderReplacer INSTANCE = new ItemRenderReplacer();

    private static final Identifier FILE_PATH = Identifier.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "models/item_render_replacer.json");
    private static final FileToIdConverter ITEM_MODELS = FileToIdConverter.json("items");

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        INSTANCE.clear();
        Codec<Identifier> modelCodec = Codec.STRING
                .comapFlatMap(value -> readModelId(value, resourceManager), Identifier::toString);
        Codec<ItemRenderReplacer> codec = ItemRenderReplacer.codec(modelCodec);
        resourceManager.listPacks().forEach((packResources) -> {
            IoSupplier<InputStream> resource = packResources.getResource(PackType.CLIENT_RESOURCES, FILE_PATH);
            if (resource == null) {
                return;
            }
            try (InputStream inputStream = resource.get();
                 InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                JsonElement jsonElement = JsonParser.parseReader(reader);
                var result = codec.parse(JsonOps.INSTANCE, jsonElement);
                result.resultOrPartial(message -> KaleidoscopeCookery.LOGGER.error(
                        "Invalid item render replacer data: {}", message)).ifPresent(INSTANCE::addAll);
                if (result.result().isPresent()) {
                    KaleidoscopeCookery.LOGGER.info("Successfully loaded item render replacer data");
                }
            } catch (Exception e) {
                KaleidoscopeCookery.LOGGER.error("Failed to load item render replacer resource", e);
            }
        });
    }

    private static DataResult<Identifier> readModelId(String value, ResourceManager resourceManager) {
        int separator = value.indexOf('#');
        if (separator < 0) {
            return Identifier.read(value);
        }
        if (!value.substring(separator + 1).equalsIgnoreCase("inventory")) {
            return DataResult.error(() -> "Unsupported item model variant: " + value);
        }
        // 旧物品模型只有在同 ID 的物品定义存在时才能替换。
        return Identifier.read(value.substring(0, separator)).flatMap(id -> {
            if (resourceManager.getResource(ITEM_MODELS.idToFile(id)).isEmpty()) {
                return DataResult.error(() -> "Missing item model definition for " + value);
            }
            return DataResult.success(id);
        });
    }
}
