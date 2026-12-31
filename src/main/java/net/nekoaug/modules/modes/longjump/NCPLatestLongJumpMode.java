package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;
import java.util.function.BiFunction;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;

public class NCPLatestLongJumpMode extends AbstractLongJumpMode implements UpdateListener, PacketListener {
   private final DoubleValue boost;
   private final BooleanValue oldMMC;
   private boolean canBoost = false;
   private boolean cancelTeleport = false;

   public NCPLatestLongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "NCPLatest");
      this.boost = new DoubleValue(this.parentModule, "NCPLatestBoost", 1.05, 0.1, 5.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.oldMMC = (BooleanValue)new BooleanValue(this.parentModule, "NCPLatestOldMMC", false, this.modeSetting).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.canBoost = false;
      this.cancelTeleport = false;
   }

   @Override
   public void onDisable() {
      this.canBoost = false;
      this.cancelTeleport = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new NCPLatestLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      LongJump longJump = (LongJump)this.parentModule;
      if (longJump.pendingJump && mc.thePlayer.onGround) {
         longJump.pendingJump = false;
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, false));
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - (this.oldMMC.getValue() ? 2.0 : 0.1), mc.thePlayer.posZ, false));
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, false));
         this.cancelTeleport = true;
         this.canBoost = true;
      }
      if (mc.thePlayer.onGround) {
         if (this.canBoost) {
            mc.thePlayer.jump();
            if (this.oldMMC.getValue()) {
               MoveUtil.setSpeed2(0.7F);
            } else {
               MoveUtil.setSpeed2((float)this.boost.getValue());
            }
            this.canBoost = false;
         }
      } else if (this.canBoost && !this.oldMMC.getValue()) {
         MoveUtil.setSpeed2((float)(this.boost.getValue() * 0.96));
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof S08PacketPlayerPosLook && this.cancelTeleport) {
         this.cancelTeleport = false;
      }
   }
}
