package net.nekoaug.modules.modes.criticals;

import java.util.function.BiFunction;
import net.minecraft.entity.EntityLivingBase;
import net.nekoaug.ClientManagers;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class GrimCriticalsMode extends SkidCriticalsModeBase implements MotionListener {
   public GrimCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "Grim");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new GrimCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)1);
      this.toggleEventSubscription((byte)18);
   }

   @Override
   public void onMotion(EventMotion event) {
      this.updateGrim();
   }

   @Override
   public void onMotion() {
      this.updateGrim();
   }

   private void updateGrim() {
      if (mc.thePlayer == null) {
         return;
      }
      if (!mc.thePlayer.onGround) {
         this.airtick++;
      } else {
         this.airtick = 0;
      }
      if (ClientManagers.moduleManager.blink.isToggled()) {
         this.blinktick = 100;
      } else {
         this.blinktick--;
      }
      if (this.dotimercri) {
         if (this.airtick == 1) {
            mc.gameSettings.keyBindJump.setPressed(false);
         }
         if (this.airtick >= 6 && this.airtick <= 10 && !mc.thePlayer.onGround) {
            mc.getTimer().timerSpeed = (float)this.timerValue.getValue();
         }
         if (this.airtick > 10 || this.airtick == 0 || mc.thePlayer.onGround) {
            mc.getTimer().timerSpeed = 1.0F;
            this.dotimercri = false;
         }
      }
      this.jump++;
   }

   @Override
   protected void onCritAttack(EntityLivingBase entity) {
      boolean blink = ClientManagers.moduleManager.blink.isToggled();
      if (!blink && this.blinktick <= 0) {
         if (mc.thePlayer.onGround && this.jump > 10 && this.airtick == 0 && !this.dotimercri && mc.thePlayer.hurtTime == 0) {
            mc.gameSettings.keyBindJump.setPressed(true);
            this.jump = 0;
            this.airtick = 0;
            this.dotimercri = true;
            mc.getTimer().timerSpeed = 2.0F - (float)this.timerValue.getValue();
         }
      } else if (mc.thePlayer.onGround && this.jump > 10) {
         mc.thePlayer.motionY = 0.41999998688698;
         this.jump = 0;
      }
   }
}
