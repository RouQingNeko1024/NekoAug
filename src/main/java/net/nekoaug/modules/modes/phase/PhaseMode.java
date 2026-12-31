package net.nekoaug.modules.modes.phase;

import net.minecraft.util.AxisAlignedBB;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.player.Phase;
import net.nekoaug.utils.interfaces.MC;

public abstract class PhaseMode implements MC {
   private final String name;
   protected final Phase phase;

   public PhaseMode(Phase phase, String name) {
      this.phase = phase;
      this.name = name;
   }

   public String getName() {
      return this.name;
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onUpdate() {
   }

   public void onMove(EventMove event) {
   }

   public void onPacket(EventPacket event) {
   }

   protected boolean isInsideBlock() {
      return !mc.theWorld.getCollidingBoundingBoxesCapped(mc.thePlayer, mc.thePlayer.getEntityBoundingBox()).isEmpty();
   }

   protected boolean isBlockAtAir(double x, double y, double z) {
      return mc.theWorld.getBlockState(new net.minecraft.util.BlockPos(x, y, z)).getBlock() instanceof net.minecraft.block.BlockAir;
   }
}
