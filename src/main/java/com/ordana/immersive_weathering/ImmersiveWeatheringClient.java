package com.ordana.immersive_weathering;

import com.mojang.serialization.MapCodec;
import com.ordana.immersive_weathering.blocks.LeafPileBlock;
import com.ordana.immersive_weathering.client.particles.EmberParticle;
import com.ordana.immersive_weathering.client.particles.LeafParticle;
import com.ordana.immersive_weathering.client.particles.NormalGravityParticle;
import com.ordana.immersive_weathering.dynamicpack.ClientDynamicResourcesHandler;
import com.ordana.immersive_weathering.items.FlowerCrownItem;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.reg.ModEntities;
import com.ordana.immersive_weathering.reg.ModParticles;
import net.mehvahdjukaar.moonlight.api.client.renderer.FallingBlockRendererGeneric;
import net.mehvahdjukaar.moonlight.api.misc.EventCalled;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.set.leaves.LeavesType;
import net.mehvahdjukaar.moonlight.api.util.math.colors.RGBColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.GlowParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Set;

public class ImmersiveWeatheringClient {

    public static void init() {
        RegHelper.registerDynamicResourceProvider(new ClientDynamicResourcesHandler());

        ClientHelper.registerOptionalTexturePack(ImmersiveWeathering.res("visual_waxed_iron_items"), false);

        ClientHelper.addEntityRenderersRegistration(ImmersiveWeatheringClient::registerEntityRenderers);
        ClientHelper.addBlockColorsRegistration(ImmersiveWeatheringClient::registerBlockColors);
        ClientHelper.addParticleRegistration(ImmersiveWeatheringClient::registerParticles);
        ClientHelper.addItemModelPropertyRegistration(event ->
                event.registerRangeSelect(ImmersiveWeathering.res("supporter"), SupporterProperty.MAP_CODEC));
    }

    private static void registerEntityRenderers(ClientHelper.EntityRendererEvent event) {
        event.register(ModEntities.FALLING_ICICLE.get(), FallingBlockRendererGeneric::new);
        event.register(ModEntities.FALLING_LAYER.get(), FallingBlockRendererGeneric::new);
        event.register(ModEntities.FALLING_PROPAGULE.get(), FallingBlockRendererGeneric::new);
    }

    private static void registerParticles(ClientHelper.ParticleEvent event) {
        event.register(ModParticles.EMBERSPARK.get(), EmberParticle.EmberFactory::new);
        event.register(ModParticles.SCRAPE_RUST.get(), ScrapeRustFactory::new);
        event.register(ModParticles.MOSS.get(), NormalGravityParticle.Particle::new);
        event.register(ModParticles.GRAVITY_AZALEA_FLOWER.get(), NormalGravityParticle.Particle::new);

        event.register(ModParticles.AZALEA_FLOWER.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_BEE.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_JAR.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_BOB.get(), LeafParticle.SimpleLeafParticle::new);

        event.register(ModParticles.FLOWER_ACE.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_ARO.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_BI.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_ENBY.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_GAY.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_LESBIAN.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_RAINBOW.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_TRANS.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_GENDERQUEER.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_FLUID.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_INTERSEX.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_PAN.get(), LeafParticle.SimpleLeafParticle::new);

        event.register(ModParticles.FLOWER_FLAX.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_NEKOMASTER.get(), LeafParticle.SimpleLeafParticle::new);
        event.register(ModParticles.FLOWER_AKASHII.get(), LeafParticle.SimpleLeafParticle::new);
    }

    /**
     * Makes the scrape particle of the vanilla copper, with the colors of rust.
     */
    private static class ScrapeRustFactory extends GlowParticle.ScrapeProvider {

        public ScrapeRustFactory(SpriteSet spriteSet) {
            super(spriteSet);
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux, RandomSource random) {
            Particle p = super.createParticle(type, level, x, y, z, xAux, yAux, zAux, random);
            if (p instanceof GlowParticle glow) {
                if (random.nextBoolean()) {
                    glow.setColor(196 / 255f, 118 / 255f, 73 / 255f);
                } else {
                    glow.setColor(176 / 255f, 63 / 255f, 40 / 255f);
                }
            }
            return p;
        }
    }

    @EventCalled
    private static void registerBlockColors(ClientHelper.BlockColorEvent event) {
        ModBlocks.LEAF_PILES.forEach((type, leafPile) ->
                event.register(List.of(new LeafPileTintSource(type)), leafPile));

        // Tint index 0 is the dirt side, tint index 1 is the grass overlay.
        event.register(List.of(BlockTintSources.constant(-1), BlockTintSources.grassBlock()),
                ModBlocks.GRASSY_PERMAFROST.get(),
                ModBlocks.GRASSY_SILT.get(),
                ModBlocks.GRASSY_EARTHEN_CLAY.get(),
                ModBlocks.GRASSY_SANDY_DIRT.get(),
                ModBlocks.ROOTED_GRASS_BLOCK.get(),
                ModBlocks.FROSTY_GRASS.get(),
                ModBlocks.FROSTY_FERN.get());
    }

    /**
     * Gives the color of the leaves of the leaf pile, mixed with brown as the leaf pile gets older.
     */
    private record LeafPileTintSource(LeavesType type) implements BlockTintSource {

        private static final int BROWN = 0x7D5212;

        @Nullable
        private BlockTintSource leavesSource() {
            return Minecraft.getInstance().getBlockColors().getTintSource(type.leaves.defaultBlockState(), 0);
        }

        @Override
        public int color(BlockState state) {
            BlockTintSource source = leavesSource();
            int original = source == null ? -1 : source.color(type.leaves.defaultBlockState());
            return age(state, original);
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            BlockTintSource source = leavesSource();
            int original = source == null ? -1 : source.colorInWorld(type.leaves.defaultBlockState(), level, pos);
            return age(state, original);
        }

        private static int age(BlockState state, int original) {
            float percentage = state.getValue(LeafPileBlock.AGE) / 10f;
            int mixed = new RGBColor(original).asLAB().mixWith(new RGBColor(BROWN).asLAB(), percentage).asRGB().toInt();
            return 0xFF000000 | mixed;
        }

        @Override
        public Set<Property<?>> relevantProperties() {
            return Set.of(LeafPileBlock.AGE);
        }
    }

    /**
     * Gives the model index of the special flower crowns. The item model definition of the flower crown selects
     * the model with this value.
     */
    public record SupporterProperty() implements RangeSelectItemModelProperty {

        public static final MapCodec<SupporterProperty> MAP_CODEC = MapCodec.unit(new SupporterProperty());

        @Override
        public float get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            return FlowerCrownItem.getItemTextureIndex(itemStack);
        }

        @Override
        public MapCodec<SupporterProperty> type() {
            return MAP_CODEC;
        }
    }
}
