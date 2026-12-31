package net.nekoaug.modules.modes.phase;

import net.minecraft.network.play.client.C03PacketPlayer;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.player.Phase;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;

public class AutomaticPhaseMode extends PhaseMode {
   private final DoubleValue offsetValue;
   private final DoubleValue delayValue;
   private final BooleanValue freezeMotionValue;
   private long lastTime;
   private boolean aClip;

   public AutomaticPhaseMode(Phase phase, String name) {
      super(phase, name);
      this.offsetValue = new DoubleValue(phase, "Automatic-Offset", 4.0, -8.0, 8.0, 1).visibleWhen(() -> phase.isPhaseMode("Automatic"));
      this.delayValue = new DoubleValue(phase, "Automatic-PhaseDelay", 1000.0, 500.0, 5000.0, 0).visibleWhen(() -> phase.isPhaseMode("Automatic"));
      this.freezeMotionValue = (BooleanValue)new BooleanValue(phase, "Automatic-FreezeMotion", true).withVisibility(() -> phase.isPhaseMode("Automatic"));
   }

   @Override
   public void onEnable() {
      this.lastTime = System.currentTimeMillis();
      this.aClip = true;
   }

   @Override
   public void onUpdate() {
      if (System.currentTimeMillis() - this.lastTime >= (long)this.delayValue.getValue()) {
         if (this.aClip) {
            this.aClip = false;
            mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY - this.offsetValue.getValue(), mc.thePlayer.posZ);
         }
      } else if (this.freezeMotionValue.getValue()) {
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && mc.thePlayer != null && mc.thePlayer.ticksExisted < 20) {
         this.lastTime = System.currentTimeMillis();
         this.aClip = true;
      }
   }
}
