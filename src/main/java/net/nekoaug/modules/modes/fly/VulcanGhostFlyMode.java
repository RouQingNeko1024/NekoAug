package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.movement.Fly;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.material.Material;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;

public class VulcanGhostFlyMode extends SimpleFlyMode {
   public VulcanGhostFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      mc.thePlayer.addChatMessage(new ChatComponentText("Ensure that you sneak on landing."));
      mc.thePlayer.addChatMessage(new ChatComponentText("After landing, go backward (Air) and go forward to landing location, then sneak again."));
      mc.thePlayer.addChatMessage(new ChatComponentText("And then you can turn off fly."));
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (event.getPacket() instanceof S08PacketPlayerPosLook) {
         event.cancel();
      }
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