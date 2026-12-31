package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;
import java.util.function.BiFunction;

public class SpartanLongJumpMode extends AbstractLongJumpMode implements UpdateListener {
   private boolean canBoost = false;
   private boolean jumped = false;

   public SpartanLongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "Spartan");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
      this.canBoost = false;
      this.jumped = false;
   }

   @Override
   public void onDisable() {
      this.canBoost = false;
      this.jumped = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new SpartanLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      LongJump longJump = (LongJump)this.parentModule;
      if (longJump.pendingJump && mc.thePlayer.onGround) {
         longJump.pendingJump = false;
         mc.thePlayer.jump();
         MoveUtil.setSpeed2(0.42F);
         this.canBoost = true;
         this.jumped = true;
         return;
      }
      if (!this.jumped && mc.thePlayer.onGround) {
         this.canBoost = false;
      }
      if (this.jumped) {
         this.jumped = false;
         MoveUtil.setSpeed2((float)(MoveUtil.getSpeed() * 1.35));
         return;
      }
      if (this.canBoost) {
         MoveUtil.setSpeed2((float)(MoveUtil.getSpeed() * 1.28));
      }
   }
}
