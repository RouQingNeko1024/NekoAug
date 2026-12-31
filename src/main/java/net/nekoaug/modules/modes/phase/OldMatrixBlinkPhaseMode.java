package net.nekoaug.modules.modes.phase;

import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.ChatComponentText;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.player.Phase;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.utils.MoveUtil;

public class OldMatrixBlinkPhaseMode extends PhaseMode {
   private final DoubleValue timerValue;
   private final DoubleValue clipDistanceValue;
   private final BooleanValue showFlagValue;
   private boolean matrixClip;
   private int flagCount;
   private int ticks;

   public OldMatrixBlinkPhaseMode(Phase phase, String name) {
      super(phase, name);
      this.timerValue = new DoubleValue(phase, "OldMatrixBlink-timer", 0.3, 0.1, 1.0, 2).visibleWhen(() -> phase.isPhaseMode("OldMatrixBlink"));
      this.clipDistanceValue = new DoubleValue(phase, "OldMatrixBlink-initialClipDistance", 0.1, 0.03, 0.3, 2).visibleWhen(() -> phase.isPhaseMode("OldMatrixBlink"));
      this.showFlagValue = (BooleanValue)new BooleanValue(phase, "OldMatrixBlink-showFlag", true).withVisibility(() -> phase.isPhaseMode("OldMatrixBlink"));
   }

   @Override
   public void onEnable() {
      this.matrixClip = false;
      this.ticks = 0;
      this.flagCount = 0;
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
   }

   @Override
   public void onMove(EventMove event) {
      if (this.flagCount > 5) {
         return;
      }
      if (mc.thePlayer.isCollidedHorizontally) {
         this.matrixClip = true;
      }
      if (this.matrixClip) {
         mc.getTimer().timerSpeed = (float)this.timerValue.getValue();
         this.ticks++;
         event.setForward(0.0F);
         event.setStrafe(0.0F);
         if (this.ticks >= 3) {
            this.ticks = 0;
            this.matrixClip = false;
         } else if (this.ticks >= 1) {
            double offset = this.ticks >= 2 ? 1.6 : this.clipDistanceValue.getValue();
            double direction = MoveUtil.getDirection();
            mc.thePlayer.setPosition(mc.thePlayer.posX + -Math.sin(direction) * offset, mc.thePlayer.posY, mc.thePlayer.posZ + Math.cos(direction) * offset);
         }
      } else {
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof S08PacketPlayerPosLook) {
         if (this.showFlagValue.getValue() && mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText("\u00a77[\u00a7c\u00a7lPhase\u00a77] \u00a7bFlag: \u00a7e\u00a7l" + this.flagCount));
         }
         this.flagCount++;
      }
   }
}
