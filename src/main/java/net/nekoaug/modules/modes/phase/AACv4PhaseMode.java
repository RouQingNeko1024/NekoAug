package net.nekoaug.modules.modes.phase;

import net.minecraft.network.play.client.C03PacketPlayer;
import net.nekoaug.modules.player.Phase;

public class AACv4PhaseMode extends PhaseMode {
   public AACv4PhaseMode(Phase phase, String name) {
      super(phase, name);
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(mc.thePlayer.posX, mc.thePlayer.posY - 1.0E-8, mc.thePlayer.posZ, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch, false));
      mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(mc.thePlayer.posX, mc.thePlayer.posY - 1.0, mc.thePlayer.posZ, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch, false));
      if (this.phase.isToggled()) {
         this.phase.toggle();
      }
   }
}
