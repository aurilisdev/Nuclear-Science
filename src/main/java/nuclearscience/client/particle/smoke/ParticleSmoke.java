package nuclearscience.client.particle.smoke;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.RandomSource;

public class ParticleSmoke extends SingleQuadParticle {
    private final SpriteSet sprites;

    public ParticleSmoke(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
	    ParticleOptionSmoke options, SpriteSet set) {
	// MC 1.21.9: the sprite-particle base is SingleQuadParticle; its 8-arg super
	// takes the starting sprite and initial velocities (first() consumes no
	// randomness).
	super(level, x, y, z, xSpeed, ySpeed, zSpeed, set.first());
	friction = 0.96F;
	gravity = options.gravity;
	speedUpWhenYMotionIsBlocked = true;
	sprites = set;
	xd = xSpeed;
	yd = ySpeed;
	zd = zSpeed;
	rCol = options.r;
	gCol = options.g;
	bCol = options.b;
	quadSize = options.scale;
	lifetime = options.lifetime;
	setSpriteFromAge(sprites);
	hasPhysics = options.hasPhysics;
    }

    @Override
    public Layer getLayer() {
	// MC 1.21.8 ParticleRenderType.PARTICLE_SHEET_OPAQUE
	return Layer.OPAQUE;
    }

    @Override
    public float getQuadSize(float scaleFactor) {
	return quadSize * Math.clamp((age + scaleFactor) / lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
	super.tick();
	setSprite(sprites.get(level.getRandom()));
    }

    public static class Factory implements ParticleProvider<ParticleOptionSmoke>,
	    ParticleResources.SpriteParticleRegistration<ParticleOptionSmoke> {

	private final SpriteSet sprites;

	public Factory(SpriteSet sprites) {
	    this.sprites = sprites;
	}

	@Override
	public @Nullable Particle createParticle(@SuppressWarnings("null") ParticleOptionSmoke type, ClientLevel level, double x, double y,
		double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
	    return new ParticleSmoke(level, x, y, z, xSpeed, ySpeed, zSpeed, type, sprites);
	}

	@Override
	public ParticleProvider<ParticleOptionSmoke> create(SpriteSet sprites) {
	    return new ParticleSmoke.Factory(sprites);
	}

    }
}
