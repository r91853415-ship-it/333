package dev.sonicexe.client;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Фирменная частица. Для RING/WAVE параметры приходят в "скорости": x -- рост за тик, y -- начальный размер, z -- время жизни (тики).
 */
public class XenoParticle extends SpriteBillboardParticle {
    public static final int SPARK = 0, SHARD = 1, SMOKE = 2, FIRE = 3, GHOST = 4, RING = 5, WAVE = 6;
    private final int kind;
    private float growth;

    XenoParticle(ClientWorld w, double x, double y, double z, double vx, double vy, double vz, SpriteProvider sp, int kind) {
        super(w, x, y, z);
        this.kind = kind;
        this.setSprite(sp.getSprite(0, 1));
        this.collidesWithWorld = false;
        switch (kind) {
            case SPARK -> { maxAge = 12 + random.nextInt(10); scale = 0.14f + random.nextFloat() * 0.14f; gravityStrength = -0.15f; setVel(vx, vy, vz, 1.0); }
            case SHARD -> { maxAge = 16 + random.nextInt(10); scale = 0.12f + random.nextFloat() * 0.12f; gravityStrength = 0.9f; setVel(vx, vy + 0.12, vz, 1.0); collidesWithWorld = true; }
            case SMOKE -> { maxAge = 20 + random.nextInt(12); scale = 0.28f + random.nextFloat() * 0.2f; gravityStrength = -0.05f; setVel(vx, vy, vz, 0.6); }
            case FIRE -> { maxAge = 10 + random.nextInt(8); scale = 0.18f + random.nextFloat() * 0.14f; gravityStrength = -0.25f; setVel(vx, vy, vz, 1.0); }
            case GHOST -> { maxAge = 11; scale = 1.1f; alpha = 0.65f; setVel(0, 0, 0, 0); }
            default -> {     // RING, WAVE
                growth = (float) vx;
                scale = vy > 0 ? (float) vy : 1f;
                maxAge = vz > 0 ? (int) vz : 10;
                setVel(0, 0, 0, 0);
            }
        }
    }

    private void setVel(double vx, double vy, double vz, double k) { velocityX = vx * k; velocityY = vy * k; velocityZ = vz * k; }

    @Override
    public void tick() {
        prevPosX = x; prevPosY = y; prevPosZ = z;
        if (age++ >= maxAge) { markDead(); return; }
        float t = age / (float) maxAge;
        switch (kind) {
            case RING, WAVE -> { scale += growth; alpha = 1f - t * t; }
            case GHOST -> alpha = 0.65f * (1f - t);
            default -> {
                velocityY -= 0.04 * gravityStrength;
                move(velocityX, velocityY, velocityZ);
                velocityX *= 0.92; velocityZ *= 0.92; velocityY *= 0.96;
                alpha = 1f - t * t;
                if (kind != SMOKE) scale *= 0.97f; else scale *= 1.02f;
            }
        }
    }

    @Override
    public int getBrightness(float tint) { return 0xF000F0; }

    @Override
    public ParticleTextureSheet getType() { return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT; }

    /** Кольцо на земле рисуется плоским квадратом (с двух сторон), остальное -- обычной "табличкой". */
    @Override
    public void buildGeometry(VertexConsumer vc, Camera camera, float td) {
        if (kind != RING) { super.buildGeometry(vc, camera, td); return; }
        Vec3d cam = camera.getPos();
        float px = (float) (MathHelper.lerp(td, prevPosX, x) - cam.getX());
        float py = (float) (MathHelper.lerp(td, prevPosY, y) - cam.getY());
        float pz = (float) (MathHelper.lerp(td, prevPosZ, z) - cam.getZ());
        float s = scale;
        float u0 = getMinU(), u1 = getMaxU(), v0 = getMinV(), v1 = getMaxV();
        int l = getBrightness(td);
        vc.vertex(px - s, py, pz - s).texture(u1, v1).color(red, green, blue, alpha).light(l).next();
        vc.vertex(px - s, py, pz + s).texture(u1, v0).color(red, green, blue, alpha).light(l).next();
        vc.vertex(px + s, py, pz + s).texture(u0, v0).color(red, green, blue, alpha).light(l).next();
        vc.vertex(px + s, py, pz - s).texture(u0, v1).color(red, green, blue, alpha).light(l).next();
        vc.vertex(px + s, py, pz - s).texture(u0, v1).color(red, green, blue, alpha).light(l).next();
        vc.vertex(px + s, py, pz + s).texture(u0, v0).color(red, green, blue, alpha).light(l).next();
        vc.vertex(px - s, py, pz + s).texture(u1, v0).color(red, green, blue, alpha).light(l).next();
        vc.vertex(px - s, py, pz - s).texture(u1, v1).color(red, green, blue, alpha).light(l).next();
    }

    public static class Factory implements ParticleFactory<DefaultParticleType> {
        private final SpriteProvider sprites;
        private final int kind;
        public Factory(SpriteProvider sprites, int kind) { this.sprites = sprites; this.kind = kind; }

        @Override
        public Particle createParticle(DefaultParticleType type, ClientWorld w, double x, double y, double z, double vx, double vy, double vz) {
            return new XenoParticle(w, x, y, z, vx, vy, vz, sprites, kind);
        }
    }
}
