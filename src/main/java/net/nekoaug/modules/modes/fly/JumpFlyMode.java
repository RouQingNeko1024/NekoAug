package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.modules.movement.Fly;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public class JumpFlyMode extends SimpleFlyMode {
   public JumpFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      if (mc.thePlayer.onGround && !mc.thePlayer.movementInput.jump) {
         mc.thePlayer.jump();
      }
      if ((mc.gameSettings.keyBindJump.isKeyDown() && !mc.gameSettings.keyBindSneak.isKeyDown()) || mc.thePlayer.onGround) {
         this.jumpY = mc.thePlayer.posY;
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      BlockPos pos = event.getBlockPos();
      boolean condition = !mc.gameSettings.keyBindJump.isKeyDown() && mc.gameSettings.keyBindSneak.isKeyDown()
         ? (double)pos.getY() < this.jumpY
         : (double)pos.getY() <= this.jumpY;
      Material material = event.getBlock().getMaterial();
      if (!material.blocksMovement() && material != Material.carpet && material != Material.vine && material != Material.snow && !(event.getBlock() instanceof BlockLadder) && condition) {
         event.setBoundingBox(AxisAlignedBB.fromBounds((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)pos.getX() + 1.0, 1.0, (double)pos.getZ() + 1.0));
      }
   }
}