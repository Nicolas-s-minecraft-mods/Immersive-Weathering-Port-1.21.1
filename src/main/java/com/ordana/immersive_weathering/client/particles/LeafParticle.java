package com.ordana.immersive_weathering.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class LeafParticle extends SingleQuadParticle {
    private final float rotationSpeed;

    LeafParticle(ClientLevel level, SpriteSet spriteProvider, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        super(level, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.get(level.getRandom()));
        this.setSize(1.0F, 1.0F);
        this.quadSize *= this.random.nextFloat() * 0.6F + 0.4F;
        this.lifetime = (int) (16.0D / (this.random.nextDouble() * 0.8D + 0.2D));
        this.hasPhysics = true;
        this.friction = 1.0F;
        this.gravity = 1.0F;
        this.rotationSpeed = (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.oRoll = this.roll;
            this.roll += (float) Math.PI * this.rotationSpeed * 2.0F;
            if (this.onGround) {
                this.oRoll = this.roll = 0.0F;
            }

            this.move(this.xd, this.yd, this.zd);
            this.yd -= 0.003D;
            this.yd = Math.max(this.yd, -0.14D);
        }
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    /**
     * Makes a falling leaf. The second auxiliary value is the vertical speed. A value of 0 gives the default speed.
     */
    public record SimpleLeafParticle(SpriteSet spriteProvider) implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double vel, double yAux, double zAux, RandomSource random) {
            if (vel == 0) vel = -3;
            return new LeafParticle(level, this.spriteProvider, x, y, z, 0.0D, vel, 0.0D);
        }
    }
}
