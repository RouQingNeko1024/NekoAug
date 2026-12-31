package net.nekoaug.modules.modes.longjump;

import java.util.function.BiFunction;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;

public class VulcanLongJumpMode extends AbstractLongJumpMode implements UpdateListener, PacketListener {
   private final DoubleValue repeatTimes;
   private final DoubleValue distance;
   private final BooleanValue onlyDamage;
   private final BooleanValue selfDamage;

   private boolean waitFlag;
   private boolean isFlagged;
   private boolean lastTickOnGround;
   private boolean isDamaged;
   private int damageJumpCount;

   public VulcanLongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "Vulcan");
      this.repeatTimes = new DoubleValue(this.parentModule, "Vulcan-RepeatTimes", 2.0, 1.0, 6.0, 0, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.distance = new DoubleValue(this.parentModule, "Vulcan-Distance", 7.0, 2.0, 8.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.onlyDamage = (BooleanValue)new BooleanValue(this.parentModule, "Vulcan-OnlyDamage", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.selfDamage = (BooleanValue)new BooleanValue(this.parentModule, "Vulcan-SelfDamage", true, this.modeSetting).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)25);
   }

   @Override
   public void onEnable() {
      this.waitFlag = false;
      this.isFlagged = false;
      this.isDamaged = false;
      this.damageJumpCount = 0;
      this.lastTickOnGround = mc.thePlayer.onGround;
      this.runSelfDamageCore();
   }

   @Override
   public void onDisable() {
      this.resetMotion(false);
      mc.getTimer().timerSpeed = 1.0F;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new VulcanLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   private void resetMotion(boolean includeY) {
      mc.thePlayer.motionX = 0.0;
      mc.thePlayer.motionZ = 0.0;
      if (includeY) {
         mc.thePlayer.motionY = 0.0;
      }
   }

   private boolean runSelfDamageCore() {
      LongJump longJump = (LongJump)this.parentModule;
      if (!this.onlyDamage.getValue() || !this.selfDamage.getValue()) {
         this.isDamaged = true;
         this.damageJumpCount = 999;
         return false;
      }

      if (this.isDamaged) {
         this.damageJumpCount = 999;
         return false;
      }

      this.mc.thePlayer.jumpMovementFactor = 0.0F;
      if (mc.thePlayer.onGround) {
         if (this.damageJumpCount >= 4) {
            mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
            this.isDamaged = true;
            this.damageJumpCount = 999;
            return false;
         }

         this.damageJumpCount++;
         this.resetMotion(true);
         mc.thePlayer.jump();
      }

      this.resetMotion(false);
      return true;
   }

   @Override
   public void onUpdate2() {
      LongJump longJump = (LongJump)this.parentModule;
      if (this.runSelfDamageCore()) {
         return;
      }

      if (this.onlyDamage.getValue() && mc.thePlayer.hurtTime == 0 && !this.waitFlag && !this.isFlagged) {
         mc.thePlayer.onGround = false;
         this.resetMotion(true);
         mc.thePlayer.jumpMovementFactor = 0.0F;
         return;
      }

      if (this.waitFlag && this.isFlagged) {
         mc.getTimer().timerSpeed = 0.5F;
         MoveUtil.strafe((float)this.distance.getValue());
         int times = (int)this.repeatTimes.getValue();

         for (int i = 0; i < times; i++) {
            mc.thePlayer.setPosition(mc.thePlayer.posX + mc.thePlayer.motionX, mc.thePlayer.posY, mc.thePlayer.posZ + mc.thePlayer.motionZ);
            mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
            mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - 0.0784, mc.thePlayer.posZ, true));
            mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
         }

         this.resetMotion(false);
         this.waitFlag = false;
         this.isFlagged = false;
         longJump.pendingJump = false;
      }

      if (this.waitFlag && !this.isFlagged && mc.thePlayer.onGround) {
         if (!this.lastTickOnGround) {
            mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - 0.0784, mc.thePlayer.posZ, true));
         }

         mc.getTimer().timerSpeed = 0.25F;
         mc.thePlayer.onGround = false;
         this.resetMotion(true);
         mc.thePlayer.jumpMovementFactor = 0.0F;
         this.lastTickOnGround = true;
         return;
      }

      if (longJump.pendingJump && mc.thePlayer.onGround && (!this.onlyDamage.getValue() || mc.thePlayer.hurtTime != 0)) {
         longJump.pendingJump = false;
         mc.thePlayer.jump();
         MoveUtil.strafe(0.485F);
         this.waitFlag = true;
         mc.getTimer().timerSpeed = 1.0F;
         this.lastTickOnGround = true;
      }

      this.lastTickOnGround = mc.thePlayer.onGround;
   }

   @Override
   public void onPacket(EventPacket event) {
      Object packet = event.getPacket();
      if (packet instanceof S08PacketPlayerPosLook) {
         if (this.waitFlag) {
            this.isFlagged = true;
         }
      } else if (packet instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity velocity = (S12PacketEntityVelocity)packet;
         if (mc.theWorld != null && mc.theWorld.getEntityByID(velocity.getEntityID()) == mc.thePlayer) {
            event.cancel();
         }
      }
   }

   @Override
   public void onPacket2(EventPacket event) {
      Object packet = event.getPacket();
      if (packet instanceof C03PacketPlayer) {
         if (this.damageJumpCount < 4) {
            ((C03PacketPlayer)packet).setOnGround(false);
         }
      } else if (packet instanceof C0FPacketConfirmTransaction) {
         int uid = ((C0FPacketConfirmTransaction)packet).getUid();
         if (uid >= -31767 && uid <= -30769) {
            event.cancel();
            mc.thePlayer.sendQueue.addToSendQueue((C0FPacketConfirmTransaction)packet);
         }
      }
   }
}
