package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.EventStep;
import net.nekoaug.modules.movement.Fly;
import net.minecraft.block.BlockAir;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public class FunCraftFlyMode extends SimpleFlyMode {
   private int timerTicks = 0;

   public FunCraftFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.timerTicks = 0;
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      mc.getTimer().timerSpeed = (float)this.fly.funCraftTimer.getValue();
      this.timerTicks++;
      if (this.timerTicks >= 2) {
         mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY + 1.0E-5, mc.thePlayer.posZ);
         this.timerTicks = 0;
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (mc.thePlayer == null) {
         return;
      }
      BlockPos pos = event.getBlockPos();
      if (event.getBlock() instanceof BlockAir && (double)pos.getY() <= mc.thePlayer.posY) {
         event.setBoundingBox(AxisAlignedBB.fromBounds(
            (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(),
            (double)pos.getX() + 1.0, mc.thePlayer.posY, (double)pos.getZ() + 1.0
         ));
      }
   }

   @Override
   public void onJump(EventMoveInput event) {
      event.setJump(false);
   }

   @Override
   public void onStep(EventStep event) {
      event.setStepHeight(0.0F);
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         ((C03PacketPlayer)event.getPacket()).onGround = false;
      }
   }
}