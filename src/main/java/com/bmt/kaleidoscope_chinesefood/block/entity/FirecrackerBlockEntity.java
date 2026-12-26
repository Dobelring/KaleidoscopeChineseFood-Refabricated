package com.bmt.kaleidoscope_chinesefood.block.entity;

import com.bmt.kaleidoscope_chinesefood.client.light.DynamicLightRequests;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class FirecrackerBlockEntity extends BlockEntity {
   private int fuse = -1;
   private static final Random RANDOM = new Random();

   public FirecrackerBlockEntity(BlockPos pPos, BlockState pBlockState) {
      super(ModBlockEntities.FIRECRACKER, pPos, pBlockState);
   }

   public static void tick(Level level, BlockPos pos, BlockState state, FirecrackerBlockEntity be) {
      if (be.fuse > 0) {
         be.fuse--;
         be.setChanged();
         if (!level.isClientSide()) {
            level.sendBlockUpdated(pos, state, state, 3);
         }

         if (level.isClientSide()) {
            DynamicLightRequests.request(pos, 10);
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 0.6;
            double z = pos.getZ() + 0.5;

            for (int i = 0; i < 2; i++) {
               level.addParticle(ParticleTypes.FLAME, x + (RANDOM.nextDouble() - 0.5) * 0.05, y, z + (RANDOM.nextDouble() - 0.5) * 0.05, 0.0, 0.05, 0.0);
            }

            level.addParticle(ParticleTypes.SMOKE, x + (RANDOM.nextDouble() - 0.5) * 0.03, y + 0.08, z + (RANDOM.nextDouble() - 0.5) * 0.03, 0.0, 0.03, 0.0);
         }

         if (be.fuse == 0) {
            if (level.isClientSide()) {
               DynamicLightRequests.remove(pos);
            }

            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
               serverLevel.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, 1.0F);
               com.bmt.kaleidoscope_chinesefood.network.FirecrackerBurst.explode(serverLevel, null, null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
               level.removeBlock(pos, false);
            }
         }
      }
   }

   @Override
   public void setRemoved() {
      if (this.level != null && this.level.isClientSide() && this.fuse > 0) {
         DynamicLightRequests.remove(this.worldPosition);
      }

      super.setRemoved();
   }

   public void ignite() {
      if (this.fuse == -1) {
         this.fuse = 30;
         this.setChanged();
         if (this.level != null && !this.level.isClientSide()) {
            this.level
               .playSound(
                  null,
                  this.worldPosition.getX() + 0.5,
                  this.worldPosition.getY() + 0.5,
                  this.worldPosition.getZ() + 0.5,
                  SoundEvents.CREEPER_PRIMED,
                  SoundSource.BLOCKS,
                  1.0F,
                  1.0F
               );
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         }
      }
   }


   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      output.putInt("Fuse", this.fuse);
   }

   public void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.fuse = input.getIntOr("Fuse", -1);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag tag = super.getUpdateTag(registries);
      tag.putInt("Fuse", this.fuse);
      return tag;
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
