package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Fly;
import net.minecraft.block.BlockAir;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public class FakeGroundFlyMode extends SimpleFlyMode {
   public FakeGroundFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      BlockPos pos = event.getBlockPos();
      if (event.getBlock() instanceof BlockAir && (double)pos.getY() <= this.jumpY) {
         event.setBoundingBox(AxisAlignedBB.fromBounds(
            (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(),
            (double)pos.getX() + 1.0, this.jumpY, (double)pos.getZ() + 1.0
         ));
      }
   }

   @Override
   public void onJump(EventMoveInput event) {
      if (this.fly.fakeGroundNoJump.getValue()) {
         event.setJump(false);
      } else if (this.fly.fakeGroundJumpUpY.getValue()) {
         this.jumpY += 1.0;
      }
   }
}