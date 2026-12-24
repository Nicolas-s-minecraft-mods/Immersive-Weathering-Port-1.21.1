package com.ordana.immersive_weathering.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class NormalGravityParticle extends SingleQuadParticle {

    protected NormalGravityParticle(ClientLevel level, SpriteSet spriteProvider, double x, double y, double z) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D, spriteProvider.get(level.getRandom()));
        this.setSize(1.0F, 1.0F);
        this.quadSize *= this.random.nextFloat() * 0.6F + 0.4F;
        this.gravity = 1.0F;
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    public record Particle(SpriteSet spriteProvider) implements ParticleProvider<SimpleParticleType> {

        @Override
        public NormalGravityParticle createParticle(SimpleParticleType particleType, ClientLevel level, double x, double y, double z,
                                                    double xAux, double yAux, double zAux, RandomSource random) {
            return new NormalGravityParticle(level, this.spriteProvider, x, y, z);
        }
    }
}
