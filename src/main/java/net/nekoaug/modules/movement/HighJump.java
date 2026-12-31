package net.nekoaug.modules.movement;

import java.awt.Color;
import java.util.function.BiFunction;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.settings.ModeSetting;
import net.nekoaug.modules.modes.highjump.MotionModifierHighJumpMode;
import net.nekoaug.modules.modes.highjump.DamageHighJumpMode;
import net.nekoaug.modules.modes.highjump.VanillaHighJumpMode;
import net.nekoaug.utils.player.PlayerUtil;
import net.nekoaug.settings.CustomSubModeFactory;
import net.nekoaug.events.EventMotion;

public class HighJump extends Module implements MotionListener {
   public final ModeSetting modes;
   private int jumpTicks;

   public HighJump() {
       super("HighJump", "Hochsprung", new Color(131, 184, 222), Categorys.MOVEMENT);
      BiFunction[] biFunctions = new BiFunction[]{VanillaHighJumpMode.factory(), DamageHighJumpMode.factory()};
      this.modes = new ModeSetting(this, "Modes", "Vanilla", biFunctions).enableCustomModes(MotionModifierHighJumpMode.factory());
      this.jumpTicks = 0;
   }

   public void onEnable() {
      this.jumpTicks = 0;
      if (mc.thePlayer != null && this.modes.getSelectedValue().equals("Damage")) {
         PlayerUtil.damageSelfShort();
      }
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)18);
   }

   public void onMotion(EventMotion event) {
      this.setSuffix(this.modes.getSelectedValue());
   }

}
