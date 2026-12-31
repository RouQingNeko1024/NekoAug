package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;
import java.util.function.BiFunction;
import net.minecraft.network.play.client.C03PacketPlayer;

public class VerusDamageLongJumpMode extends AbstractLongJumpMode implements UpdateListener {
   private boolean damaged = false;

   public VerusDamageLongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "VerusDamage");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
      if (mc.thePlayer == null) {
         return;
      }
      if (!MoveUtil.isMoving()) {
         ((LongJump)this.parentModule).sendChatMessage2("Pls move while toggling LongJump.");
         return;
      }
      mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 3.0001, mc.thePlayer.posZ, false));
      mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch, false));
      mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch, true));
      this.damaged = true;
   }

   @Override
   public void onDisable() {
      this.damaged = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new VerusDamageLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer.isInWater() || mc.thePlayer.isInLava() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder()) {
         this.parentModule.setToggled(false);
         return;
      }
      if (this.damaged && MoveUtil.isMoving()) {
         mc.thePlayer.jumpMovementFactor = 0.15F;
         mc.thePlayer.motionY += 0.015;
         if (mc.thePlayer.motionY <= -0.4330104027478734) {
            mc.thePlayer.motionX = 0.0;
            mc.thePlayer.motionZ = 0.0;
            this.parentModule.setToggled(false);
         }
      }
   }
}
