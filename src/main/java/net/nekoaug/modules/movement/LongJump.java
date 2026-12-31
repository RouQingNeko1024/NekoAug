package net.nekoaug.modules.movement;

import java.awt.Color;
import java.util.function.BiFunction;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.utils.LicenseTimestampStore;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.settings.Setting;
import net.nekoaug.settings.ModeSetting;
import net.nekoaug.modules.modes.longjump.OldCubeCraftLongJumpMode;
import net.nekoaug.modules.modes.longjump.IntaveBoatLongJumpMode;
import net.nekoaug.modules.modes.longjump.MotionModifierLongJumpMode;
import net.nekoaug.modules.modes.longjump.OldZoneCraftLongJumpMode;
import net.nekoaug.modules.modes.longjump.MinemenLongJumpMode;
import net.nekoaug.modules.modes.longjump.NcpLongJumpMode;
import net.nekoaug.modules.modes.longjump.AACv1LongJumpMode;
import net.nekoaug.modules.modes.longjump.AACv2LongJumpMode;
import net.nekoaug.modules.modes.longjump.AACv3LongJumpMode;
import net.nekoaug.modules.modes.longjump.GrimLongJumpMode;
import net.nekoaug.modules.modes.longjump.HypixelLongJumpMode;
import net.nekoaug.modules.modes.longjump.SpartanLongJumpMode;
import net.nekoaug.modules.modes.longjump.BoostLongJumpMode;
import net.nekoaug.modules.modes.longjump.RedeskyLongJumpMode;
import net.nekoaug.modules.modes.longjump.BuzzLongJumpMode;
import net.nekoaug.modules.modes.longjump.HycraftLongJumpMode;
import net.nekoaug.modules.modes.longjump.MatrixFlagLongJumpMode;
import net.nekoaug.modules.modes.longjump.OldMatrixHurtLongJumpMode;
import net.nekoaug.modules.modes.longjump.NCPLatestLongJumpMode;
import net.nekoaug.modules.modes.longjump.VerusDamageLongJumpMode;
import net.nekoaug.modules.modes.longjump.OldNCPDamageLongJumpMode;
import net.nekoaug.modules.modes.longjump.VulcanLongJumpMode;
import net.nekoaug.settings.CustomSubModeFactory;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.events.EventMotion;
import net.nekoaug.settings.BooleanValue;

public class LongJump extends Module implements MotionListener {
   private final ModeSetting modes;
   private final BooleanValue autoDisable;
   private int groundTicks;
   public boolean pendingJump;

   public LongJump() {
       super("LongJump", "Weitsprung", new Color(243, 45, 134), Categorys.MOVEMENT);
      BiFunction[] biFunctions = new BiFunction[]{
         NcpLongJumpMode.factory(),
         OldCubeCraftLongJumpMode.factory(),
         OldZoneCraftLongJumpMode.factory(),
         MinemenLongJumpMode.factory(),
         IntaveBoatLongJumpMode.factory(),
         AACv1LongJumpMode.factory(),
         AACv2LongJumpMode.factory(),
         AACv3LongJumpMode.factory(),
         GrimLongJumpMode.factory(),
         HypixelLongJumpMode.factory(),
         SpartanLongJumpMode.factory(),
         BoostLongJumpMode.factory(),
         RedeskyLongJumpMode.factory(),
         BuzzLongJumpMode.factory(),
         HycraftLongJumpMode.factory(),
         MatrixFlagLongJumpMode.factory(),
         OldMatrixHurtLongJumpMode.factory(),
         NCPLatestLongJumpMode.factory(),
         VerusDamageLongJumpMode.factory(),
         OldNCPDamageLongJumpMode.factory(),
         VulcanLongJumpMode.factory()
      };
      this.modes = new ModeSetting(this, "Modes", "NCP", biFunctions).enableCustomModes(MotionModifierLongJumpMode.factory());
      this.autoDisable = (BooleanValue)new BooleanValue(this, "AutoDisable", true).withVisibility(() -> this.isAutoDisableVisible());
      this.groundTicks = 0;
   }

   @Override
   public void onEnable() {
      this.groundTicks = 0;
      this.pendingJump = true;
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)18);
   }

   @Override
   public void onMotion(EventMotion event) {
      this.setSuffix(this.modes.getSelectedValue());
      if (!this.modes.getSelectedValue().equals("IntaveBoat") && mc.thePlayer.onGround) {
         if (this.groundTicks > 0) {
            if (this.isLicenseTimestampValid() && this.autoDisable.getValue()) {
               this.setToggled(false);
               return;
            }
         }

         this.groundTicks++;
         if (this.groundTicks % 2 == 0) {
            this.pendingJump = true;
         }
      }
   }

   private boolean isAutoDisableVisible() {
      return !this.modes.getSelectedValue().equals("IntaveBoat");
   }

   private boolean isLicenseTimestampValid() {
      byte[] timestampBytes = LicenseTimestampStore.timestampBytes;
      boolean flag = false;
      if (timestampBytes != null) {
         long l = 0L;

         for (int i = 0; i < 8; i++) {
            l <<= 8;
            l |= (long)(timestampBytes[i] & 255);
         }

         long l2 = System.currentTimeMillis() - l;
         String str = "518400000";
         long l3 = 0L;
         int n = 0;
         int length = str.length();

         while (n < length) {
            int n2 = Character.digit(str.charAt(n++), 10);
            l3 *= 10L;
            l3 -= (long)n2;
         }

         l3 = -l3;
         flag = l2 <= l3;
      }

      return flag;
   }


}
