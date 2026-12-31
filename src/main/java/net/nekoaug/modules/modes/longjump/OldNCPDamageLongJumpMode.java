package net.nekoaug.modules.modes.longjump;

import java.util.function.BiFunction;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.StringValue;
import net.nekoaug.utils.MoveUtil;

public class OldNCPDamageLongJumpMode extends AbstractLongJumpMode implements UpdateListener, PacketListener {
   private static final double[] JUMP_Y_POS_ARR = new double[]{
      0.0, 0.41999998688698, 0.7531999805212, 1.00133597911214, 1.16610926093821, 1.24918707874468,
      1.24918707874468, 1.1707870772188, 1.0155550727022, 0.78502770378924, 0.4807108763317, 0.10408037809304
   };

   private final StringValue damageMode;
   private final DoubleValue boostSpeedValue;
   private final DoubleValue boostValue;
   private final BooleanValue instantDamage;

   private double x;
   private double y;
   private double z;
   private int balance;
   private float boostSpeed;
   private boolean damageStat;
   private boolean hasJumped;
   private int airTick;

   public OldNCPDamageLongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "OldNCPDamage");
      this.damageMode = (StringValue)new StringValue(this.parentModule, "OldNCPDamage-Mode", "Normal", new String[]{"Normal", "OldHypixel"}, this.modeSetting).withVisibility(() -> this.isSelected());
      this.boostSpeedValue = new DoubleValue(this.parentModule, "OldNCPDamage-BoostSpeed", 1.2, 1.0, 2.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.boostValue = new DoubleValue(this.parentModule, "OldNCPDamage-Boost", 4.25, 1.0, 10.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.instantDamage = (BooleanValue)new BooleanValue(this.parentModule, "OldNCPDamage-DamageInstant", false, this.modeSetting).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.hasJumped = false;
      this.damageStat = false;
      this.airTick = 0;
      this.balance = this.instantDamage.getValue() ? 114514 : 0;
      this.x = mc.thePlayer.posX;
      this.y = mc.thePlayer.posY;
      this.z = mc.thePlayer.posZ;
      this.boostSpeed = (float)this.boostSpeedValue.getValue();
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new OldNCPDamageLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      LongJump longJump = (LongJump)this.parentModule;
      if (!this.damageStat) {
         mc.thePlayer.setPosition(this.x, this.y, this.z);
         mc.thePlayer.onGround = false;
         mc.thePlayer.motionY = 0.0;
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
         mc.thePlayer.jumpMovementFactor = 0.0F;
         if (this.balance >= JUMP_Y_POS_ARR.length * 3) {
            for (int i = 0; i < 3; i++) {
               for (double jumpY : JUMP_Y_POS_ARR) {
                  mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(this.x, this.y + jumpY, this.z, false));
               }
            }

            mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(this.x, this.y, this.z, true));
            this.damageStat = true;
            mc.thePlayer.onGround = true;
            longJump.pendingJump = true;
            this.airTick = 0;
         }

         return;
      }

      this.airTick++;
      if (longJump.pendingJump && mc.thePlayer.onGround) {
         longJump.pendingJump = false;
         if (!this.hasJumped) {
            mc.thePlayer.jump();
            this.hasJumped = true;
         }

         if (this.damageMode.getSelectedValue().equals("OldHypixel")) {
            MoveUtil.strafe(0.472F + 0.08F * this.boostSpeed);
            mc.thePlayer.motionY = 0.419999;
         } else {
            MoveUtil.strafe(0.50F * (float)this.boostValue.getValue());
         }

         this.airTick = 0;
      }

      if (this.damageMode.getSelectedValue().equals("OldHypixel")) {
         mc.thePlayer.motionY += 0.0049;
         if (this.airTick <= 10) {
            MoveUtil.strafe(0.278F * this.boostSpeed);
            this.boostSpeed -= 0.0008F + (float)this.boostSpeedValue.getValue() * 0.000167F;
         }
      }
   }

   @Override
   public void onPacket2(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && !this.damageStat) {
         this.balance++;
         event.cancel();
      }
   }
}
