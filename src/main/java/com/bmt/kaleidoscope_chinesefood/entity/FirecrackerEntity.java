package com.bmt.kaleidoscope_chinesefood.entity;

import com.bmt.kaleidoscope_chinesefood.init.ModEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class FirecrackerEntity extends ThrowableItemProjectile {

   public FirecrackerEntity(EntityType<FirecrackerEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public FirecrackerEntity(Level pLevel, LivingEntity pShooter) {
      super(ModEntities.FIRECRACKER, pShooter, pLevel, new ItemStack(ModItems.FIRECRACKER));
   }

   /** 1.2.0：发射器射出鞭炮（ProjectileItem.asProjectile 用的坐标构造）。 */
   public FirecrackerEntity(Level pLevel, double pX, double pY, double pZ) {
      super(ModEntities.FIRECRACKER, pX, pY, pZ, pLevel, new ItemStack(ModItems.FIRECRACKER));
   }

   protected Item getDefaultItem() {
      return ModItems.FIRECRACKER;
   }

   protected void onHit(HitResult pResult) {
      super.onHit(pResult);
      if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
         serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, 1.0F);
         com.bmt.kaleidoscope_chinesefood.network.FirecrackerBurst.explode(serverLevel, this, this.getOwner(), this.getX(), this.getY(), this.getZ());
         this.discard();
      }
   }

}
