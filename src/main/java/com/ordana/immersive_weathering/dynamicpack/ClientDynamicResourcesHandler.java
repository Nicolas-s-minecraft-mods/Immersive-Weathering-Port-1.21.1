package com.ordana.immersive_weathering.dynamicpack;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ordana.immersive_weathering.ImmersiveWeathering;
import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.reg.ModItems;
import net.mehvahdjukaar.moonlight.api.events.AfterLanguageLoadEvent;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.resources.RPUtils;
import net.mehvahdjukaar.moonlight.api.resources.ResType;
import net.mehvahdjukaar.moonlight.api.resources.StaticResource;
import net.mehvahdjukaar.moonlight.api.resources.assets.LangBuilder;
import net.mehvahdjukaar.moonlight.api.resources.pack.DynamicClientResourceProvider;
import net.mehvahdjukaar.moonlight.api.resources.pack.PackGenerationStrategy;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceGenTask;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceSink;
import net.mehvahdjukaar.moonlight.api.resources.textures.Palette;
import net.mehvahdjukaar.moonlight.api.resources.textures.PaletteColor;
import net.mehvahdjukaar.moonlight.api.resources.textures.TextureImage;
import net.mehvahdjukaar.moonlight.api.set.leaves.LeavesType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Generates the assets of the leaf piles and of the barks of the modded wood types: block states, models, item
 * model definitions and textures. The textures use the textures of the resource packs that are loaded.
 */
public class ClientDynamicResourcesHandler extends DynamicClientResourceProvider {

    private static final String[] LEAF_PILE_MODEL_HEIGHTS = {"1", "2", "4", "6", "8", "10", "12", "14", "16"};

    public static final Predicate<String> LOOKS_LIKE_LEAF_TEXTURE = s -> {
        s = Identifier.parse(s).getPath();
        return !s.contains("_bushy") && !s.contains("_snow") && !s.contains("_overlay");
    };

    public ClientDynamicResourcesHandler() {
        super(ImmersiveWeathering.res("generated_pack"), PackGenerationStrategy.REGEN_ON_EVERY_RELOAD);
    }

    @Override
    public boolean canUseExternalResourcePacks() {
        return true;
    }

    @Override
    protected boolean generateDebugResources() {
        return PlatHelper.isDev() || CommonConfigs.DEBUG_RESOURCES.get();
    }

    @Override
    protected Collection<String> gatherSupportedNamespaces() {
        return List.of(ImmersiveWeathering.MOD_ID);
    }

    @Override
    protected void regenerateDynamicAssets(Consumer<ResourceGenTask> executor) {
        executor.accept(this::generateLeafPileAssets);
        executor.accept(this::generateBarkAssets);
    }

    /**
     * Tells if another resource pack, for example the static assets of the mod, already holds the item model
     * definition of the item. The generator does not replace these assets.
     */
    private static boolean hasStaticAssets(ResourceManager manager, ResourceSink sink, Identifier itemId) {
        return sink.alreadyHasAssetAtLocation(manager, itemId, ResType.ITEMS);
    }

    /**
     * Gives the path of the heavy texture of a leaf pile: {@code heavy_<type>_leaf_pile} for a vanilla leaves type
     * and {@code <namespace>/heavy_<type>_leaf_pile} for a modded leaves type.
     */
    private static String heavyPath(String id) {
        int slash = id.lastIndexOf('/');
        return id.substring(0, slash + 1) + "heavy_" + id.substring(slash + 1);
    }

    private void generateLeafPileAssets(ResourceManager manager, ResourceSink sink) {
        StaticResource blockState = StaticResource.getOrLog(manager,
                ResType.BLOCKSTATES.getPath(ImmersiveWeathering.res("oak_leaf_pile")));
        StaticResource itemModel = StaticResource.getOrLog(manager,
                ResType.ITEM_MODELS.getPath(ImmersiveWeathering.res("oak_leaf_pile")));
        List<StaticResource> blockModels = new ArrayList<>();
        for (String height : LEAF_PILE_MODEL_HEIGHTS) {
            StaticResource model = StaticResource.getOrLog(manager, ResType.BLOCK_MODELS.getPath(
                    ImmersiveWeathering.res("leaf_piles/oak_leaf_pile_height" + height)));
            if (model != null) blockModels.add(model);
        }

        ModBlocks.LEAF_PILES.forEach((leafType, pile) -> {
            String id = Utils.getID(pile).getPath();
            if (hasStaticAssets(manager, sink, ImmersiveWeathering.res(id))) return;

            try {
                if (blockState != null) sink.addSimilarJsonResource(manager, blockState, "oak_leaf_pile", id);
                if (itemModel != null) sink.addSimilarJsonResource(manager, itemModel, "oak_leaf_pile", id);
                sink.addItemModelDefinition(ImmersiveWeathering.res(id),
                        leafPileItemDefinition(manager, leafType, ImmersiveWeathering.res("item/" + id)));
            } catch (Exception ex) {
                ImmersiveWeathering.LOGGER.error("Failed to generate the leaf pile block state or item model for {}",
                        pile, ex);
            }

            try {
                Identifier leavesTexture;
                try {
                    leavesTexture = RPUtils.findFirstBlockTextureLocation(manager, leafType.leaves, LOOKS_LIKE_LEAF_TEXTURE);
                } catch (Exception exception) {
                    ImmersiveWeathering.LOGGER.warn("Failed to find a texture for the leaf pile {}. The oak texture is used.", pile);
                    leavesTexture = RPUtils.findFirstBlockTextureLocation(manager, Blocks.OAK_LEAVES, s -> true);
                }
                for (StaticResource model : blockModels) {
                    addLeafPileModel(sink, model, id, leavesTexture);
                }
            } catch (Exception ex) {
                ImmersiveWeathering.LOGGER.error("Failed to generate the leaf pile models for {}", pile, ex);
            }

            Identifier textureRes = ImmersiveWeathering.res("block/" + heavyPath(id));
            if (sink.alreadyHasTextureAtLocation(manager, textureRes)) return;
            try (TextureImage baseTexture = TextureImage.open(manager,
                    RPUtils.findFirstBlockTextureLocation(manager, leafType.leaves, LOOKS_LIKE_LEAF_TEXTURE))) {
                Palette targetPalette = Palette.fromImage(baseTexture);
                if (targetPalette.getDarkest().getOccurrence() > 5) {
                    targetPalette.increaseDown();
                }
                int dark = targetPalette.getDarkest().value();
                TextureImage heavy = baseTexture.makeCopy();
                heavy.forEachPixel(p -> {
                    if (ARGB.alpha(p.getValue()) == 0) p.setValue(dark);
                });
                sink.addAndCloseTexture(textureRes, () -> heavy);
            } catch (Exception ex) {
                ImmersiveWeathering.LOGGER.error("Could not generate the heavy leaf pile texture for {}", leafType, ex);
            }
        });
    }

    /**
     * Makes the item model definition of a leaf pile. The tints come from the item model definition of the leaves.
     */
    private static JsonObject leafPileItemDefinition(ResourceManager manager, LeavesType leafType, Identifier model) {
        JsonObject inner = new JsonObject();
        inner.addProperty("type", "minecraft:model");
        inner.addProperty("model", model.toString());
        Item leavesItem = leafType.leaves.asItem();
        try {
            JsonObject leavesDefinition = StaticResource.getOrThrow(manager,
                    ResType.ITEMS.getPath(Utils.getID(leavesItem))).toJson().getAsJsonObject("model");
            if (leavesDefinition != null && leavesDefinition.has("tints")) {
                inner.add("tints", leavesDefinition.get("tints").deepCopy());
            }
        } catch (Exception ignored) {
            // The leaves have no item model definition with a tint: the leaf pile item has no tint.
        }
        if (!inner.has("tints")) inner.add("tints", new JsonArray());
        JsonObject root = new JsonObject();
        root.add("model", inner);
        return root;
    }

    private static void addLeafPileModel(ResourceSink sink, StaticResource resource, String id, Identifier texturePath) {
        String string = new String(resource.data, StandardCharsets.UTF_8);
        String path = resource.location.getPath().replace("oak_leaf_pile", id);

        string = string.replace("immersive_weathering:block/light_oak_leaves", texturePath.toString());
        string = string.replace("immersive_weathering:block/medium_oak_leaves", texturePath.toString());
        string = string.replace("heavy_oak_leaves", heavyPath(id));

        sink.addBytes(ImmersiveWeathering.res(path), string.getBytes(StandardCharsets.UTF_8), ResType.GENERIC);
    }

    private void generateBarkAssets(ResourceManager manager, ResourceSink sink) {
        StaticResource itemModel = StaticResource.getOrLog(manager,
                ResType.ITEM_MODELS.getPath(ImmersiveWeathering.res("oak_bark")));
        StaticResource itemDefinition = StaticResource.getOrLog(manager,
                ResType.ITEMS.getPath(ImmersiveWeathering.res("oak_bark")));

        ModItems.BARK.forEach((woodType, bark) -> {
            String id = Utils.getID(bark).getPath();
            if (hasStaticAssets(manager, sink, ImmersiveWeathering.res(id))) return;
            try {
                if (itemModel != null) sink.addSimilarJsonResource(manager, itemModel, "oak_bark", id);
                if (itemDefinition != null) sink.addSimilarJsonResource(manager, itemDefinition, "oak_bark", id);
            } catch (Exception ex) {
                ImmersiveWeathering.LOGGER.error("Failed to generate the bark item model for {}", bark, ex);
            }
        });

        try (TextureImage template = TextureImage.open(manager, ImmersiveWeathering.res("item/bark_template"))) {
            ModItems.BARK.forEach((type, bark) -> {
                if (hasStaticAssets(manager, sink, Utils.getID(bark))) return;
                Identifier textureRes = ImmersiveWeathering.res("item/" + Utils.getID(bark).getPath());
                if (sink.alreadyHasTextureAtLocation(manager, textureRes)) return;
                try {
                    sink.addAndCloseTexture(textureRes, () -> makeBarkTexture(manager, template, type));
                } catch (Exception ex) {
                    ImmersiveWeathering.LOGGER.error("Failed to make the bark texture for {}", type, ex);
                }
            });
        } catch (Exception e) {
            ImmersiveWeathering.LOGGER.error("Could not generate the bark textures", e);
        }
    }

    /**
     * Fills the bark template with the log texture. A white pixel of the template becomes transparent, a
     * transparent pixel takes the log texture and the other pixels take the darkest color of the log texture.
     */
    private static TextureImage makeBarkTexture(ResourceManager manager, TextureImage template, WoodType type) {
        try (TextureImage logTexture = TextureImage.open(manager,
                RPUtils.findFirstBlockTextureLocation(manager, type.log, s -> !s.contains("top")))) {
            Palette palette = Palette.fromImage(logTexture);
            palette.increaseDown();
            PaletteColor dark = palette.getDarkest();
            TextureImage newImage = template.makeCopy();
            newImage.forEachPixel(p -> {
                int darkBorder = p.getValue();
                if (darkBorder == -1) {
                    p.setValue(0);
                } else if (ARGB.alpha(darkBorder) == 0) {
                    p.setValue(logTexture.getPixel(p.x() % logTexture.imageWidth(), p.y() % logTexture.imageHeight()));
                } else {
                    p.setValue(dark.value());
                }
            });
            return newImage;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    protected void addDynamicTranslations(AfterLanguageLoadEvent lang) {
        ModItems.BARK.forEach((type, bark) ->
                LangBuilder.addDynamicEntry(lang, "item.immersive_weathering.bark", type, bark));
        ModBlocks.LEAF_PILES.forEach((type, leaf) ->
                LangBuilder.addDynamicEntry(lang, "block.immersive_weathering.leaf_pile", type, leaf));
    }
}
