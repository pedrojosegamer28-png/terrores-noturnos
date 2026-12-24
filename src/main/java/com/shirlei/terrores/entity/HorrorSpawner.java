package com.shirlei.terrores.entity;

import com.shirlei.terrores.TerroresNoturnos;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class HorrorSpawner {

    private HorrorSpawner() {
    }

    public static void tick(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isCreative() || player.isSpectator()) continue;
            boolean dark = world.isNight() || world.getLightLevel(player.getBlockPos()) <= 4;
            if (!dark) continue;
            if (world.random.nextFloat() > 0.18F) continue;
            if (world.getEntitiesByClass(HorrorMob.class, player.getBoundingBox().expand(48.0D), e -> true).size() >= 3) continue;
            trySpawn(world, player);
        }
    }

    private static void trySpawn(ServerWorld world, ServerPlayerEntity player) {
        double angle = world.random.nextDouble() * Math.PI * 2.0D;
        double dist = 9.0D + world.random.nextDouble() * 8.0D;
        double x = player.getX() + Math.cos(angle) * dist;
        double z = player.getZ() + Math.sin(angle) * dist;

        for (int dy = 1; dy >= -2; dy--) {
            BlockPos base = BlockPos.ofFloored(x, player.getY() + dy, z);
            if (!isSpotFree(world, base)) continue;
            if (!canSee(world, base, player)) continue;
            spawn(world, player, base);
            return;
        }
    }

    private static boolean isSpotFree(ServerWorld world, BlockPos pos) {
        if (!world.getBlockState(pos).isAir()) return false;
        if (!world.getBlockState(pos.up()).isAir()) return false;
        return !world.getBlockState(pos.down()).isAir();
    }

    private static boolean canSee(ServerWorld world, BlockPos from, ServerPlayerEntity player) {
        Vec3d a = Vec3d.ofCenter(from).add(0.0D, 0.5D, 0.0D);
        Vec3d b = player.getEyePos();
        for (int i = 1; i < 12; i++) {
            Vec3d p = a.lerp(b, i / 12.0D);
            BlockPos bp = BlockPos.ofFloored(p.x, p.y, p.z);
            var state = world.getBlockState(bp);
            if (state.isAir()) continue;
            if (state.isIn(BlockTags.IMPERMEABLE)) continue;
            if (state.isIn(BlockTags.DOORS)) continue;
            if (state.isIn(BlockTags.TRAPDOORS)) continue;
            return false;
        }
        return true;
    }

    private static void spawn(ServerWorld world, ServerPlayerEntity player, BlockPos pos) {
        float roll = world.random.nextFloat();
        HorrorMob mob;
        if (roll < 0.10F) {
            mob = new HorrorMob.Enaljack(TerroresNoturnos.ENALJACK, world);
        } else if (roll < 0.28F) {
            mob = new HorrorMob.Boca(TerroresNoturnos.BOCA, world);
        } else if (roll < 0.46F) {
            mob = new HorrorMob.Vigia(TerroresNoturnos.VIGIA, world);
        } else if (roll < 0.64F) {
            mob = new HorrorMob.Rastejador(TerroresNoturnos.RASTEJADOR, world);
        } else if (roll < 0.82F) {
            mob = new HorrorMob.Enforcado(TerroresNoturnos.ENFORCADO, world);
        } else {
            mob = new HorrorMob.Sussurador(TerroresNoturnos.SUSSURRADOR, world);
        }

        mob.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                world.random.nextFloat() * 360.0F, 0.0F);
        mob.setTarget(player);
        world.spawnEntity(mob);
    }
}
