package com.yummy.naraka.util;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.core.posteffects.ChromaticAberrationConfig;
import com.yummy.naraka.core.posteffects.GlitchConfig;
import com.yummy.naraka.core.posteffects.NarakaPostEffects;
import com.yummy.naraka.core.posteffects.RyoikiTenkaiConfig;
import com.yummy.naraka.network.NetworkManager;
import com.yummy.naraka.network.packet.PostEffectConfigPacket;
import com.yummy.naraka.network.packet.SoundControlPacket;
import com.yummy.naraka.service.NarakaServices;
import com.yummy.naraka.util.interpolation.NarakaEasingFunctions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class NarakaSkillUtils {
    public static void shockwaveBlocks(Level level, BlockPos base, int radius, BiPredicate<BlockPos, Integer> positionPredicate, Supplier<Vec3> movementSupplier) {
        base = NarakaUtils.findAir(level, base, Direction.UP);

        NarakaUtils.square(base, radius, positionPredicate, blockPos -> {
            BlockPos floor = NarakaUtils.findFloor(level, blockPos);
            BlockState floorState = level.getBlockState(floor);
            BlockState aboveState = level.getBlockState(floor.above());
            if (aboveState.canBeReplaced() && floorState.isFaceSturdy(level, floor, Direction.UP))
                NarakaEntityUtils.createFloatingBlock(level, floor.above(), floorState, movementSupplier.get());
        });
    }

    public static void shockwaveBlocks(Level level, BlockPos base, int radius, Supplier<Vec3> movementSupplier) {
        shockwaveBlocks(level, base, radius, NarakaUtils.CIRCLE_OUTLINE, movementSupplier);
    }

    public static void sendParticleFront(ServerLevel level, Mob mob, LivingEntity target, ParticleOptions particle) {
        Vec3 deltaNormal = NarakaEntityUtils.getDirectionNormalVector(mob, target);
        Vec3 position = mob.position().add(deltaNormal);
        level.sendParticles(particle, position.x, position.y + mob.getEyeHeight(), position.z, 1, 0, 0, 0, 1);
    }

    public static void sendCircleParticle(ServerLevel level, Vec3 position, ParticleOptions particle, double radius) {
        for (int yRot = 0; yRot < 360; yRot++) {
            double x = Math.cos(Math.toRadians(yRot)) * radius;
            double z = Math.sin(Math.toRadians(yRot)) * radius;
            level.sendParticles(particle, position.x() + x, position.y() + 1.5, position.z() + z, 1, 0, 0, 0, 1);
        }
    }

    public static void sendTraceParticles(ServerLevel level, LivingEntity entity, ParticleOptions particle) {
        Vec3 movement = entity.getDeltaMovement();

        int count = 25;
        for (int i = 0; i < count; i++) {
            float delta = i / (float) count;

            double x = entity.getX() + Mth.lerp(delta, 0, movement.x) + entity.getRandom().nextDouble() * 0.3;
            double y = entity.getEyeY() + 0.5 + Mth.lerp(delta, 0, movement.y) + entity.getRandom().nextDouble() * 0.1;
            double z = entity.getZ() + Mth.lerp(delta, 0, movement.z) + entity.getRandom().nextDouble() * 0.3;
            level.sendParticles(particle, x, y, z, 1, 0, 0.01, 0, 0.1);
        }
    }

    public static void sendSphereParticles(ServerLevel level, LivingEntity entity, ParticleOptions particle, double speed) {
        for (int count = 0; count < 1500; count++) {
            double xRot = entity.getRandom().nextDouble() * Math.PI * 2;
            double yRot = entity.getRandom().nextDouble() * Math.PI * 2;
            double ySpeed = Math.sin(xRot);
            double base = Math.cos(xRot);

            double xSpeed = Math.cos(yRot) * base;
            double zSpeed = Math.sin(yRot) * base;

            level.sendParticles(particle, entity.getX(), entity.getEyeY(), entity.getZ(), 0, xSpeed, ySpeed, zSpeed, speed);
        }
    }

    public static void pullLivingEntities(ServerLevel level, Mob mob, Predicate<LivingEntity> targetPredicate, double scale) {
        pullEntities(level, mob, LivingEntity.class, targetPredicate, scale);
    }

    public static <T extends Entity> void pullEntities(ServerLevel level, Mob mob, Class<T> type, Predicate<T> targetPredicate, double scale) {
        AABB boundingBox = mob.getBoundingBox().inflate(80, 10, 80);
        level.getEntitiesOfClass(type, boundingBox, targetPredicate).forEach(target -> {
            Vec3 movement = mob.position().subtract(target.position())
                    .scale(scale);
            target.setDeltaMovement(movement);
            if (target instanceof ServerPlayer player && NarakaEntityUtils.isDamageablePlayer(player))
                NarakaEntityUtils.sendPlayerMovement(player, movement);
        });
    }

    public static void addPostEffect(List<ServerPlayer> players, Identifier... postEffectIds) {
        for (ServerPlayer player : players) {
            for (Identifier postEffectId : postEffectIds) {
                player.addPostEffect(postEffectId);
            }
        }
    }

    public static void removePostEffect(List<ServerPlayer> players, Identifier... postEffectIds) {
        for (ServerPlayer player : players) {
            for (Identifier postEffectId : postEffectIds) {
                player.removePostEffect(postEffectId);
            }
        }
    }

    public static void sendRyoikiTenkai(ServerPlayer player, RyoikiTenkaiConfig config) {
        Identifier postEffectId = config.type().id();
        player.addPostEffect(postEffectId);
        NetworkManager.clientbound().send(player, new PostEffectConfigPacket(config));
        registerPostEffectRemoveJob(player, postEffectId, config.restoreStartTime() + config.restoreDuration());

        player.addPostEffect(NarakaPostEffects.CHROMATIC_ABERRATION);
        NetworkManager.clientbound().send(player, new PostEffectConfigPacket(ChromaticAberrationConfig.DISTORTION_ONLY));
        registerPostEffectRemoveJob(player, NarakaPostEffects.CHROMATIC_ABERRATION, 50);

        player.sendPostEffects();
    }

    public static void sendHurtChromaticAberration(ServerPlayer player) {
        sendHurtChromaticAberration(player, ChromaticAberrationConfig.DEFAULT);
    }

    public static void sendHurtChromaticAberration(ServerPlayer player, ChromaticAberrationConfig config) {
        player.addPostEffect(NarakaPostEffects.CHROMATIC_ABERRATION);
        NetworkManager.clientbound().send(player, new PostEffectConfigPacket(config));
        NetworkManager.clientbound().send(player, new SoundControlPacket(SoundSource.MASTER, 0.1f, 10, NarakaEasingFunctions.EASE_OUT));
        NarakaServices.SERVER_JOB_MANAGER.register(
                NarakaMod.identifier(player.getPlainTextName() + ".volume.master.increase"),
                JobManager.createSimple(
                        10,
                        _ -> NetworkManager.clientbound()
                                .send(player, SoundControlPacket.increase(SoundSource.MASTER, 20, NarakaEasingFunctions.LINEAR))
                )
        );
        registerPostEffectRemoveJob(player, NarakaPostEffects.CHROMATIC_ABERRATION, config.duration());
        player.sendPostEffects();
    }

    public static void sendGlitch(ServerPlayer player, GlitchConfig config) {
        player.addPostEffect(NarakaPostEffects.GLITCH);
        NetworkManager.clientbound().send(player, new PostEffectConfigPacket(config));

        registerPostEffectRemoveJob(player, NarakaPostEffects.GLITCH, config.duration());
    }

    public static void registerPostEffectRemoveJob(ServerPlayer player, Identifier id, float duration) {
        NarakaServices.SERVER_JOB_MANAGER.register(
                NarakaMod.identifier(player.getPlainTextName() + ".post_effect." + id.getPath() + ".remove"),
                JobManager.createSimple(
                        Mth.ceil(duration),
                        _ -> player.removePostEffect(id)
                )
        );
    }

    public static void registerPostEffectRemoveJobs(List<ServerPlayer> players, Identifier id, float duration) {
        for (ServerPlayer player : players)
            registerPostEffectRemoveJob(player, id, duration);
    }
}
