package com.rpg.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class CrimsonAscendingParticle extends SingleQuadParticle {

    private final SpriteSet sprites;

    protected CrimsonAscendingParticle(
        ClientLevel level,
        double x, double y, double z,
        double xSpeed, double ySpeed, double zSpeed,
        SpriteSet sprites
    ) {
        super(level, x, y, z, sprites.first());
        this.sprites = sprites;
        this.friction = 0.96F;
        this.gravity = -0.015F;
        this.hasPhysics = true;
        this.xd = xSpeed + (this.random.nextDouble() - 0.5) * 0.02;
        this.yd = ySpeed + 0.03 + this.random.nextDouble() * 0.03;
        this.zd = zSpeed + (this.random.nextDouble() - 0.5) * 0.02;
        this.quadSize = 0.12F + this.random.nextFloat() * 0.12F;
        this.lifetime = 12 + this.random.nextInt(20);

        // Rojo carmesí para la Máscara del Hambre
        float colorRand = this.random.nextFloat();
        this.rCol = 0.85F + colorRand * 0.15F;
        this.gCol = 0.05F + colorRand * 0.05F;
        this.bCol = 0.10F + colorRand * 0.08F;
        this.alpha = 0.0F;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        float lifeRatio = (float) this.age / (float) this.lifetime;
        if (lifeRatio < 0.25F) {
            this.alpha = lifeRatio / 0.25F;
        } else if (lifeRatio > 0.65F) {
            this.alpha = (1.0F - lifeRatio) / 0.35F;
        } else {
            this.alpha = 1.0F;
        }

        this.yd += 0.003;
        this.move(this.xd, this.yd, this.zd);

        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;

        if (this.onGround) {
            this.xd *= 0.7;
            this.zd *= 0.7;
        }

        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public int getLightCoords(float partialTick) {
        return 15728880;
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    public record Provider(FabricSpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(
            SimpleParticleType type,
            ClientLevel level,
            double x, double y, double z,
            double xSpeed, double ySpeed, double zSpeed,
            RandomSource random
        ) {
            return new CrimsonAscendingParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
