package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;
import java.util.function.BiFunction;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;

public class MatrixFlagLongJumpMode extends AbstractLongJumpMode implements UpdateListener, PacketListener {
   private boolean tryFlag = true;

   public MatrixFlagLongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "MatrixFlag");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.tryFlag = false;
   }


   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new MatrixFlagLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      LongJump longJump = (LongJump)this.parentModule;
      if (longJump.pendingJump && mc.thePlayer.onGround) {
         longJump.pendingJump = false;
         this.tryFlag = true;
      }
      if (mc.thePlayer.onGround) {
         this.tryFlag = true;
      }
      if (this.tryFlag) {
         mc.thePlayer.motionY = 0.42;
         MoveUtil.setSpeed2(1.0F);
      } else {
         mc.thePlayer.motionX *= 1.03;
         mc.thePlayer.motionZ *= 1.03;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof S08PacketPlayerPosLook) {
         this.tryFlag = false;
      }
   }
}
