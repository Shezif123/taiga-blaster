package com.example.taigagun;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class TaigaBlasterItem extends Item {
    private static final float DAMAGE = 10.0F;   // 10 health points = 5 hearts
    private static final double RANGE = 48.0;    // blocks
    private static final int COOLDOWN = 10;      // ticks (half a second)

    private static final ResourceKey<DamageType> BULLET = ResourceKey.create(
            Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(TaigaGunMod.MOD_ID, "bullet"));

    public TaigaBlasterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, COOLDOWN);

        if (level instanceof ServerLevel server) {
            shoot(server, player);
        }
        return InteractionResult.CONSUME;
    }

    private void shoot(ServerLevel level, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        Vec3 end = start.add(direction.scale(RANGE));

        // Walls stop the shot
        HitResult wall = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        end = wall.getLocation();

        // Find the closest living entity on the line
        LivingEntity target = null;
        Vec3 hit = end;
        double best = start.distanceToSqr(end);
        for (Entity entity : level.getEntities(player,
                player.getBoundingBox().expandTowards(direction.scale(RANGE)).inflate(1.0))) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive() || entity.isSpectator()) continue;
            Optional<Vec3> point = entity.getBoundingBox().inflate(0.3).clip(start, end);
            if (point.isPresent() && start.distanceToSqr(point.get()) < best) {
                best = start.distanceToSqr(point.get());
                target = living;
                hit = point.get();
            }
        }

        // Glowing trail
        double length = start.distanceTo(hit);
        for (double d = 1.2; d < length; d += 0.5) {
            Vec3 p = start.add(direction.scale(d));
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y - 0.15, p.z, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.CRIT, hit.x, hit.y, hit.z, 12, 0.15, 0.15, 0.15, 0.3);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.0F, 1.6F);

        if (target != null) {
            DamageSource source = new DamageSource(level.registryAccess()
                    .lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BULLET), player);
            target.hurtServer(level, source, DAMAGE);
        }
    }
}
