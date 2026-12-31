package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.modules.movement.Fly;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public class CollideFlyMode extends SimpleFlyMode {
   public CollideFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (!mc.gameSettings.keyBindJump.isKeyDown() && mc.gameSettings.keyBindSneak.isKeyDown()) {
         return;
      }
      Material material = event.getBlock().getMaterial();
      if (!material.blocksMovement() && material != Material.carpet && material != Material.vine && material != Material.snow && !(event.getBlock() instanceof BlockLadder)) {
         BlockPos pos = event.getBlockPos();
         event.setBoundingBox(new AxisAlignedBB(-2.0, -1.0, -2.0, 2.0, 1.0, 2.0).offset((double)pos.getX(), (double)pos.getY(), (double)pos.getZ()));
      }
   }
}