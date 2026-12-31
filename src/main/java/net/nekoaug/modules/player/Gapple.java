package net.nekoaug.modules.player;

import java.awt.Color;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.EventUpdate;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;

/**
 * Reference: EDNeko liquidbounce Gapple module.
 *
 * 冻结自己 -> 拦下移动包 -> 吃满 ticks 个 C03 后一次性把"切槽 + 使用 + 松手 + 切回"发出去，
 * 用被拦下来的移动包补足服务器看到的位移样本，避免被判定为卡墙。
 */
public class Gapple extends Module implements UpdateListener, PacketListener {
   public final DoubleValue eatTicks;
   public final BooleanValue chatMessage;
   public final BooleanValue freeze;
   private int ticks;
   private int pauseTicks;
   private int slot = -1;
   private float yaw;
   private float pitch;
   private boolean cancelMove;
   private boolean motionSaved;
   private double savedMotionX;
   private double savedMotionY;
   private double savedMotionZ;

   public Gapple() {
      super("Gapple", "Goldapfel", new Color(255, 205, 60), Categorys.PLAYER);
      this.eatTicks = new DoubleValue(this, "Ticks", 36.0, 32.0, 40.0, 0);
      this.chatMessage = new BooleanValue(this, "ChatMessage", true);
      this.freeze = new BooleanValue(this, "Freeze", true);
   }

   @Override
   public void onEnable() {
      this.ticks = 0;
      this.pauseTicks = 0;
      this.cancelMove = false;
      this.motionSaved = false;
      this.slot = this.findGapple();
      if (this.slot < 0) {
         if (this.chatMessage.getValue()) {
            this.sendChatMessage2("§c没有金苹果了！");
         }

         this.setToggled(false);
      } else if (this.chatMessage.getValue()) {
         this.sendChatMessage2("§a开始吃金苹果");
      }
   }

   @Override
   public void onDisable() {
      this.ticks = 0;
      this.pauseTicks = 0;
      this.cancelMove = false;
      this.restoreMotion();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onPacket2(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof C03PacketPlayer && this.cancelMove && this.ticks < (int)this.eatTicks.getValue()) {
         if (packet instanceof C03PacketPlayer.C05PacketPlayerLook) {
            C03PacketPlayer.C05PacketPlayerLook look = (C03PacketPlayer.C05PacketPlayerLook)packet;
            this.yaw = look.getYaw();
            this.pitch = look.getPitch();
         }

         this.ticks++;
         event.setCancelled(true);
      }
   }

   @Override
   public void onUpdate(EventUpdate event) {
      if (mc.thePlayer == null || mc.theWorld == null) {
         return;
      }

      this.slot = this.findGapple();
      if (this.slot < 0) {
         if (this.chatMessage.getValue()) {
            this.sendChatMessage2("§c没有金苹果了！");
         }

         this.setToggled(false);
         return;
      }

      if (this.pauseTicks > 0) {
         this.pauseTicks--;
         this.restoreMotion();
         return;
      }

      if (this.freeze.getValue()) {
         if (!this.motionSaved) {
            this.savedMotionX = mc.thePlayer.motionX;
            this.savedMotionY = mc.thePlayer.motionY;
            this.savedMotionZ = mc.thePlayer.motionZ;
            this.motionSaved = true;
         }

         this.cancelMove = true;
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
      }

      if (this.ticks >= (int)this.eatTicks.getValue()) {
         mc.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange(this.slot));
         mc.thePlayer.sendQueue.addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getStackInSlot(this.slot)));
         this.releaseTicks();
         mc.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
         mc.thePlayer.sendQueue.addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getStackInSlot(mc.thePlayer.inventory.currentItem)));
         this.pauseTicks = 1;
         this.ticks = 0;
         this.cancelMove = false;
         this.restoreMotion();
         if (this.chatMessage.getValue() && mc.thePlayer.ticksExisted % 20 == 0) {
            this.sendChatMessage2("§6正在吃金苹果...");
         }
      }
   }

   private void releaseTicks() {
      mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(this.yaw, this.pitch, mc.thePlayer.onGround));

      for (int i = 1; i < this.ticks; i++) {
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer(mc.thePlayer.onGround));
      }
   }

   private void restoreMotion() {
      if (this.motionSaved) {
         mc.thePlayer.motionX = this.savedMotionX;
         mc.thePlayer.motionY = this.savedMotionY;
         mc.thePlayer.motionZ = this.savedMotionZ;
         this.motionSaved = false;
      }
   }

   private int findGapple() {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = mc.thePlayer.inventory.getStackInSlot(i);
         if (stack != null && stack.getItem() == Items.golden_apple) {
            return i;
         }
      }

      return -1;
   }
}
