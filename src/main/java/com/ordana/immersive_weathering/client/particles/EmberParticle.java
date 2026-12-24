package com.ordana.immersive_weathering.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class EmberParticle extends SingleQuadParticle {

    EmberParticle(ClientLevel level, SpriteSet spriteProvider, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        super(level, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.get(level.getRandom()));
        this.setSize(0.005F, 0.005F);
        this.quadSize *= this.random.nextFloat() * 0.6F + 1F;
        this.lifetime = (int) (10.0D + (Mth.randomBetween(level.getRandom(), 0.1f, 0.2f)));
        this.hasPhysics = false;
        this.friction = 0.0F;
        this.gravity = -0.005F;
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    public record EmberFactory(SpriteSet spriteProvider) implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux, RandomSource random) {
            return new EmberParticle(level, this.spriteProvider, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }
}
