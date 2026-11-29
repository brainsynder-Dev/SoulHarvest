package org.bsdevelopment.soul_harvest.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.bsdevelopment.soul_harvest.blocks.RiftPadBlock;
import org.bsdevelopment.soul_harvest.blocks.base.DirectionalPlateBlock;
import org.bsdevelopment.soul_harvest.blocks.entity.base.DataSaverBlockEntity;
import org.bsdevelopment.soul_harvest.blocks.entity.base.ILinkable;
import org.bsdevelopment.soul_harvest.config.ModConfig;
import org.bsdevelopment.soul_harvest.network.PacketHandler;
import org.bsdevelopment.soul_harvest.network.client.RiftTeleportPayload;
import org.bsdevelopment.soul_harvest.registry.ModBlocks;
import org.bsdevelopment.soul_harvest.registry.ModParticles;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class RiftPadBlockEntity extends DataSaverBlockEntity implements ILinkable {
    private static final Map<GlobalPos, Long> LAST_SOUND_TIMES = new HashMap<>();
    private BlockPos destinationPos = null;

    public RiftPadBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlocks.RIFT_PAD.getTileEntityType(), pos, blockState);
    }

    public void teleportEntity(ServerLevel level, Entity entity) {
        if (destinationPos == null || entity.isOnPortalCooldown()) return;

        BlockState destinationState = level.getBlockState(destinationPos);
        if (!destinationState.is(ModBlocks.DESTINATION_PAD.getBlock())) {
            linkPosition(null);
            return;
        }

        if ((entity instanceof Mob) && isDestinationOverloaded(level)) {
            entity.discard();
            return;
        }

        level.sendParticles(ModParticles.RIFT_WARP.get(), worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, 30, 0.3, 0.4, 0.3, 0);

        float yaw = destinationState.getValue(DirectionalPlateBlock.FACING).toYRot();
        Vec3 destination = new Vec3(destinationPos.getX() + 0.5, destinationPos.getY() + 0.0625, destinationPos.getZ() + 0.5);
        entity.teleportTo(level, destination.x, destination.y, destination.z, Set.of(), yaw, entity.getXRot(), true);
        PacketHandler.sendPayloadToTracking(entity, new RiftTeleportPayload(entity.getId(), destination, yaw));
        entity.setPortalCooldown(10);
        level.gameEvent(GameEvent.TELEPORT, destinationPos, GameEvent.Context.of(entity));
        for (int ring = 0; ring < 3; ring++) level.sendParticles(ModParticles.ARRIVAL_RING.get(), destinationPos.getX() + 0.5, destinationPos.getY() + 1.6 - ring * 0.6, destinationPos.getZ() + 0.5, 0, ring * 4, 0, 0, 1);

        playTeleportSound(level);
    }

    @Override
    public void linkPosition(BlockPos pos) {
        destinationPos = pos;
        setChanged();
        if (level != null) level.setBlockAndUpdate(worldPosition, getBlockState().setValue(RiftPadBlock.LINKED, pos != null));
    }

    @Override
    public boolean isLinked() {
        return destinationPos != null;
    }

    @Override
    public void loadData(CompoundTag tag, HolderLookup.Provider registries) {
        if (!tag.contains("bound_destination")) return;

        CompoundTag compound = tag.getCompoundOrEmpty("bound_destination");
        destinationPos = new BlockPos(compound.getIntOr("x", 0), compound.getIntOr("y", 0), compound.getIntOr("z", 0));
    }

    @Override
    public void saveData(CompoundTag tag, HolderLookup.Provider registries) {
        if (destinationPos == null) return;

        CompoundTag compound = new CompoundTag();
        compound.putInt("x", destinationPos.getX());
        compound.putInt("y", destinationPos.getY());
        compound.putInt("z", destinationPos.getZ());
        tag.put("bound_destination", compound);
    }

    private boolean isDestinationOverloaded(ServerLevel level) {
        if (!ModConfig.riftPadLagProtection) return false;

        long lagTickTime = TimeUnit.MILLISECONDS.toNanos(ModConfig.riftPadLagTickTime);
        if (ModConfig.riftPadCheckTickTime && (level.getServer().getAverageTickTimeNanos() <= lagTickTime)) return false;

        int radius = ModConfig.riftPadDestinationRadius;
        AABB destinationArea = new AABB(destinationPos).inflate(radius, 2, radius);
        return level.getEntitiesOfClass(Mob.class, destinationArea).size() >= ModConfig.riftPadMaxDestinationMobs;
    }

    private void playTeleportSound(ServerLevel level) {
        if (ModConfig.riftPadSoundVolume <= 0) return;

        long gameTime = level.getGameTime();
        GlobalPos destination = GlobalPos.of(level.dimension(), destinationPos);
        LAST_SOUND_TIMES.values().removeIf(lastSoundTime -> gameTime - lastSoundTime >= ModConfig.riftPadSoundCooldown || lastSoundTime > gameTime);
        if (LAST_SOUND_TIMES.containsKey(destination)) return;

        LAST_SOUND_TIMES.put(destination, gameTime);
        level.playSound(null, destinationPos, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.BLOCKS, ModConfig.riftPadSoundVolume, 0.5f);
    }
}
