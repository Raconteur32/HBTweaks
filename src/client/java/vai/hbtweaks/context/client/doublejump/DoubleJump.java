package vai.hbtweaks.context.client.doublejump;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import vai.hbtweaks.context.HBTweaksContext;
import vai.hbtweaks.context.client.config.HBConfig;

import java.util.Optional;
import java.util.stream.Stream;

public final class DoubleJump {
    private static final double MAX_FALL_DISTANCE = 15.0;

    private static boolean allowed = false;

    private static boolean jumpHeld = false;
    private static boolean doubleJumpUsed = true;
    private static boolean wasOnGround = true;

    private DoubleJump() {}

    public static void allow() {
        allowed = true;
    }

    public static void reset() {
        allowed = false;
        jumpHeld = false;
        doubleJumpUsed = true;
        wasOnGround = true;
    }

    public static boolean isAllowed() {
        return allowed;
    }

    public static boolean isClientSide() {
        return allowed && HBConfig.get().clientDoubleJump;
    }

    public static void announce() {
        HBTweaksContext.LOGGER.info("Double jump: {} logic", isClientSide() ? "client" : "server");
    }

    public static void tick(LocalPlayer player) {
        doubleJumpEvent(player);
        playerLandEvent(player);
        wasOnGround = player.onGround();
    }

    private static void doubleJumpEvent(LocalPlayer player) {
        if (!isClientSide()) return;

        if (!player.input.keyPresses.jump()) {
            jumpHeld = false;
            return;
        }

        if (jumpHeld) return;
        jumpHeld = true;

        if (!canDoubleJump(player)) return;

        nearAWall(player).ifPresent(wall -> doubleJump(player, wall));
    }

    private static void playerLandEvent(LocalPlayer player) {
        if (player.onGround()) {
            doubleJumpUsed = false;
        }
    }

    private static boolean canDoubleJump(LocalPlayer player) {
        return !player.getAbilities().mayfly
                && !isOnGround()
                && !player.isPassenger()
                && !player.isInWater()
                && !player.isInLava()
                && player.fallDistance < MAX_FALL_DISTANCE
                && !doubleJumpUsed;
    }

    private static void doubleJump(LocalPlayer player, BlockState wall) {
        doubleJumpUsed = true;

        Vec3 dir = player.getDeltaMovement();

        double walkSpeed = player.getAbilities().getWalkingSpeed() * 2.0;
        double multiplier = player.isSprinting() ? walkSpeed * 2 : walkSpeed * 1.5;
        Direction facing = player.getDirection();
        player.setDeltaMovement(
                dir.x + facing.getStepX() / (8 / multiplier),
                0.5,
                dir.z + facing.getStepZ() / (8 / multiplier));

        Level level = player.level();
        level.playLocalSound(player.getX(), player.getY(), player.getZ(),
                wall.getSoundType().getBreakSound(), SoundSource.MASTER, 1f, 1f, false);
        BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK_CRUMBLE, wall);
        RandomSource random = player.getRandom();
        for (int i = 0; i < 12; i++) {
            level.addParticle(particle,
                    player.getX() + random.nextGaussian() * 1.1,
                    player.getEyeY() + random.nextGaussian() * 1.1,
                    player.getZ() + random.nextGaussian() * 1.1,
                    random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
        }
    }

    /**
     * The only difference with the plugin. When the server reads the jump key, it does not have the
     * player's new position yet: its ground state is still the previous tick's, so the press of a
     * regular jump never counts as a double jump. This code runs at the end of the tick, once the
     * regular jump has already left the ground: the previous tick's state is what the server sees.
     */
    private static boolean isOnGround() {
        return wasOnGround;
    }

    @SuppressWarnings("deprecation") // blocksMotion is what Bukkit's Block#isSolid calls
    private static Optional<BlockState> nearAWall(LocalPlayer player) {
        Level level = player.level();
        Vec3 l = player.position();
        BlockState below = level.getBlockState(BlockPos.containing(l.add(0, -1.2, 0)));
        if (below.isAir() || !below.blocksMotion()) {
            return Stream.of(l, l.add(1, 0, 0), l.add(-1, 0, 0), l.add(0, 0, -1), l.add(0, 0, 1))
                    .map(BlockPos::containing).filter(pos -> isWall(level, pos)).map(level::getBlockState).findFirst();
        } else {
            return Stream.of(l, l.add(1, .8, 0), l.add(-1, .8, 0), l.add(0, .8, -1), l.add(0, .8, 1))
                    .map(BlockPos::containing).filter(pos -> isWall(level, pos)).map(level::getBlockState).findFirst();
        }
    }

    private static boolean isWall(Level level, BlockPos pos) {
        BlockState block = level.getBlockState(pos);
        return !block.isAir() && !block.liquid() && !block.getCollisionShape(level, pos).isEmpty();
    }
}
