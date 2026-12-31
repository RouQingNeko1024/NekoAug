package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;

public class Intave2NoWebMode extends AbstractNoWebMode implements UpdateListener, MoveInputListener {
   public Intave2NoWebMode(NoWeb noWeb, SettingGroup doubleValue) {
      super(noWeb, doubleValue, "Intave2");
   }

   @Override
   public void onEnable() {
      super.onEnable();
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)21);
   }

   @Override
   public void onDisable() {
   }

   public void onUpdate2() {
      if (mc.thePlayer.isInWeb() && MoveUtil.isMoving()) {
         if (((NoWeb)this.parentModule).blockPlaceTimer.reached2(600L) && mc.thePlayer.ticksExisted % this.getSlowTickInterval() != 0) {
            MoveUtil.setSpeed2(mc.thePlayer.isSprinting() ? 0.7F : 0.51F);
         }
      }
   }

   public void onMoveInput3(EventMoveInput event) {
      if (((NoWeb)this.parentModule).blockPlaceTimer.reached2(600L) && mc.thePlayer.isInWeb() && event.getMoveStrafe() == 0.0F && mc.gameSettings.keyBindForward.isKeyDown()) {
         event.setMoveForward(mc.thePlayer.ticksExisted % this.getSlowTickInterval() == 0 ? 0.0F : 1.0F);
      }
   }

   private int getSlowTickInterval() {
      return mc.thePlayer.isSprinting() ? 5 : 7;
   }

}
