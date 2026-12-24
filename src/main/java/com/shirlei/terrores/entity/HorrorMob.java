package com.shirlei.terrores.entity;

import com.shirlei.terrores.TerroresNoturnos;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class HorrorMob extends HostileEntity {

    public enum Kind { ENALJACK, BOCA, VIGIA, RASTEJADOR, ENFORCADO, SUSSURRADOR }

    private int chatCooldown = 300;
    private int specialCooldown = 120;
    private int bookCooldown = 20 * 90;

    protected HorrorMob(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 40;
        this.setPersistent();
    }

    public abstract Kind kind();

    public static DefaultAttributeContainer.Builder stats(double health, double damage, double speed, double range) {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, health)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, damage)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, range);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.05D, true));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 32.0F));
        this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.9D));
        this.goalSelector.add(4, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.horizontalCollision && this.getTarget() != null && this.age % 2 == 0) {
            Vec3d v = this.getVelocity();
            this.setVelocity(v.x, 0.30D, v.z);
            this.velocityModified = true;
        }

        if (!this.getWorld().isClient) {
            if (--this.chatCooldown <= 0) {
                this.chatCooldown = 20 * (35 + this.random.nextInt(50));
                this.whisper();
            }
            if (--this.specialCooldown <= 0) {
                this.specialCooldown = 80 + this.random.nextInt(80);
                this.special();
            }
            if (this.kind() == Kind.ENALJACK && --this.bookCooldown <= 0) {
                this.bookCooldown = 20 * (100 + this.random.nextInt(80));
                this.dropBook();
            }
        }
    }

    private void whisper() {
        String[] lines;
        switch (this.kind()) {
            case ENALJACK:
                lines = new String[]{
                        "Enaljack: voce esta me olhando?",
                        "Enaljack: eu vi voce ontem.",
                        "Enaljack: abre a porta...",
                        "Enaljack: por que voce nao responde?",
                        "Enaljack: eu nao pisca."};
                break;
            case BOCA:
                lines = new String[]{"A Boca: abriu...", "A Boca: eu entro sem bater."};
                break;
            case VIGIA:
                lines = new String[]{"O Vigia: eu estava atras de voce.", "O Vigia: nao olha pra tras."};
                break;
            case RASTEJADOR:
                lines = new String[]{"O Rastejador: corre.", "O Rastejador: eu sinto cheiro de medo."};
                break;
            case ENFORCADO:
                lines = new String[]{"O Enforcado: me solta...", "O Enforcado: a corda no seu teto."};
                break;
            default:
                lines = new String[]{"O Sussurador: fica um pouco...", "O Sussurador: apaga a luz."};
                break;
        }
        this.say(lines[this.random.nextInt(lines.length)]);
    }

    protected void say(String message) {
        if (this.getWorld() instanceof ServerWorld sw) {
            for (ServerPlayerEntity p : sw.getPlayers()) {
                if (p.squaredDistanceTo(this) < 3600.0D) {
                    p.sendMessage(Text.literal(message).formatted(Formatting.DARK_RED, Formatting.ITALIC), false);
                }
            }
        }
    }

    private void special() {
        switch (this.kind()) {
            case ENALJACK:
                this.breakWall();
                this.stare();
                break;
            case BOCA:
                this.scream();
                this.breakWall();
                break;
            case VIGIA:
                this.blinkBehindPlayer();
                break;
            case RASTEJADOR:
                this.crawl();
                break;
            case ENFORCADO:
                this.leap();
                break;
            default:
                this.curses();
                break;
        }
    }

    private void breakWall() {
        BlockPos base = this.getBlockPos().offset(this.getMovementDirection(), 1);
        for (int i = 0; i <= 1; i++) {
            BlockPos pos = base.up(i);
            if (this.getWorld().getBlockState(pos).isAir()) continue;
            float hardness = this.getWorld().getBlockState(pos).getHardness(this.getWorld(), pos);
            if (hardness < 0.0F || hardness > 45.0F) continue;
            this.getWorld().breakBlock(pos, false);
        }
    }

    private void stare() {
        if (!(this.getTarget() instanceof PlayerEntity p)) return;
        if (this.squaredDistanceTo(p) < 225.0D && this.isStaring(p)) {
            this.getNavigation().stop();
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0), this);
        }
    }

    private boolean isStaring(PlayerEntity p) {
        Vec3d look = p.getRotationVec(1.0F).normalize();
        Vec3d dir = this.getEyePos().subtract(p.getEyePos()).normalize();
        return look.dotProduct(dir) > 0.96D;
    }

    private void scream() {
        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        sw.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENTITY_WARDEN_ROAR, SoundCategory.HOSTILE, 2.0F, 1.2F);
        for (ServerPlayerEntity p : sw.getPlayers()) {
            if (p.squaredDistanceTo(this) < 256.0D) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 140, 0), this);
                Vec3d push = p.getPos().subtract(this.getPos()).normalize().multiply(1.2D);
                p.setVelocity(push.x, 0.35D, push.z);
                p.velocityModified = true;
            }
        }
    }

    private void blinkBehindPlayer() {
        if (!(this.getTarget() instanceof PlayerEntity p)) return;
        if (!this.isStaring(p) || this.squaredDistanceTo(p) > 400.0D) return;
        Vec3d back = p.getPos().subtract(p.getRotationVec(1.0F).multiply(2.5D, 0.0D, 2.5D));
        this.requestTeleport(back.x, p.getY(), back.z);
        this.lookAtEntity(p, 180.0F, 180.0F);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 80, 0), this);
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.HOSTILE, 1.0F, 0.6F);
        }
    }

    private void crawl() {
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 2), this);
        if (this.getTarget() instanceof LivingEntity t && this.squaredDistanceTo(t) < 9.0D) {
            t.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 120, 0), this);
        }
    }

    private void leap() {
        if (!(this.getTarget() instanceof LivingEntity t)) return;
        if (!this.isOnGround()) return;
        double dx = t.getX() - this.getX();
        double dz = t.getZ() - this.getZ();
        double d = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
        if (d > 14.0D || d < 3.0D) return;
        this.setVelocity(dx / d * 0.9D, 0.75D, dz / d * 0.9D);
        this.velocityModified = true;
    }

    private void curses() {
        if (!(this.getTarget() instanceof LivingEntity t)) return;
        if (this.squaredDistanceTo(t) > 100.0D) return;
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 0), this);
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 0), this);
    }

    private void dropBook() {
        if (this.getWorld() instanceof ServerWorld sw) {
            ItemEntity ie = new ItemEntity(sw, this.getX(), this.getY() + 0.5D, this.getZ(),
                    new ItemStack(TerroresNoturnos.LIVRO_ENALJACK));
            ie.setPickupDelay(20);
            sw.spawnEntity(ie);
            this.say("Enaljack: leve. sao 7 paginas.");
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living) {
            switch (this.kind()) {
                case RASTEJADOR:
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0), this);
                    break;
                case SUSSURRADOR:
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 140, 1), this);
                    break;
                case ENFORCADO:
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 0), this);
                    break;
                case BOCA:
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0), this);
                    break;
                default:
                    break;
            }
        }
        return hit;
    }

    public static class Enaljack extends HorrorMob {
        public Enaljack(EntityType<? extends HostileEntity> type, World world) {
            super(type, world);
        }

        @Override
        public Kind kind() {
            return Kind.ENALJACK;
        }
    }

    public static class Boca extends HorrorMob {
        public Boca(EntityType<? extends HostileEntity> type, World world) {
            super(type, world);
        }

        @Override
        public Kind kind() {
            return Kind.BOCA;
        }
    }

    public static class Vigia extends HorrorMob {
        public Vigia(EntityType<? extends HostileEntity> type, World world) {
            super(type, world);
        }

        @Override
        public Kind kind() {
            return Kind.VIGIA;
        }
    }

    public static class Rastejador extends HorrorMob {
        public Rastejador(EntityType<? extends HostileEntity> type, World world) {
            super(type, world);
        }

        @Override
        public Kind kind() {
            return Kind.RASTEJADOR;
        }
    }

    public static class Enforcado extends HorrorMob {
        public Enforcado(EntityType<? extends HostileEntity> type, World world) {
            super(type, world);
        }

        @Override
        public Kind kind() {
            return Kind.ENFORCADO;
        }
    }

    public static class Sussurador extends HorrorMob {
        public Sussurador(EntityType<? extends HostileEntity> type, World world) {
            super(type, world);
        }

        @Override
        public Kind kind() {
            return Kind.SUSSURRADOR;
        }
    }
}
