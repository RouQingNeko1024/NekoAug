package net.nekoaug.modules.movement;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.events.EventPacketDelay;
import net.nekoaug.events.listeners.LoadWorldListener;
import net.nekoaug.events.EventLoadWorld;
import net.nekoaug.events.listeners.PacketDelayListener;
import net.nekoaug.events.listeners.SoundListener;
import net.nekoaug.events.EventSound;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.events.EventMotion;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.utils.TimeHelper;

public class Timer extends Module implements MotionListener, LoadWorldListener, SoundListener, PacketDelayListener {
   public final DoubleValue time;
   public final BooleanValue timerAfterVelocity;
   public final DoubleValue timerAfterVelocityVal;
   public final BooleanValue timerAfterFallDamage;
   public final DoubleValue timerAfterFallDamageVal;
   public final BooleanValue timerAtBlink;
   public final DoubleValue timerAtBlinkVal;
   private final TimeHelper timeHelper;
   private boolean lastHurtWasFallDamage;
   private boolean packetDelayed;

   public Timer() {
       super("Timer", "Zeitschaltuhr", new Color(180, 176, 119), Categorys.MOVEMENT);
      this.time = new DoubleValue(this, "Time", 1.0, 0.1, 10.0, 2);
      this.timerAfterVelocity = new BooleanValue(this, "TimerAfterVelocity", false);
      DoubleValue stringValue = new DoubleValue(this, "TimerAfterVelocityVal", 1.0, 0.1, 10.0, 2);
      BooleanValue timerAfterVelocity2 = this.timerAfterVelocity;
      this.timerAfterVelocity.getClass();
      BooleanValue booleanValue = timerAfterVelocity2;
      this.timerAfterVelocityVal = stringValue.visibleWhen(() -> booleanValue.getValue());
      this.timerAfterFallDamage = new BooleanValue(this, "TimerAfterFallDamage", false);
      DoubleValue stringValue2 = new DoubleValue(this, "TimerAfterFallDamageVal", 1.0, 0.1, 10.0, 2);
      timerAfterVelocity2 = this.timerAfterFallDamage;
      this.timerAfterFallDamage.getClass();
      BooleanValue booleanValue2 = timerAfterVelocity2;
      this.timerAfterFallDamageVal = stringValue2.visibleWhen(() -> booleanValue2.getValue());
      this.timerAtBlink = new BooleanValue(this, "TimerAtBlink", false);
      DoubleValue stringValue3 = new DoubleValue(this, "TimerAtBlinkVal", 1.0, 0.1, 10.0, 2);
      timerAfterVelocity2 = this.timerAtBlink;
      this.timerAtBlink.getClass();
      BooleanValue booleanValue3 = timerAfterVelocity2;
      this.timerAtBlinkVal = stringValue3.visibleWhen(() -> booleanValue3.getValue());
      this.timeHelper = new TimeHelper();
      this.lastHurtWasFallDamage = false;
      this.packetDelayed = false;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)18, (byte)-4);
      this.toggleEventSubscription((byte)17);
      this.toggleEventSubscription((byte)35);
      this.toggleEventSubscription((byte)25);
   }

   @Override
   public void onMotion(EventMotion event) {
      this.setSuffix(String.valueOf(mc.getTimer().timerSpeed));
      if (mc.theWorld != null) {
         if (mc.thePlayer != null) {
            if (mc.thePlayer.hurtTime > 0 && this.timerAfterVelocity.getValue() && !this.lastHurtWasFallDamage) {
               mc.getTimer().timerSpeed = (float)Math.max(0.1, this.timerAfterVelocityVal.getValue());
            } else {
               if (mc.thePlayer.hurtTime > 0 && this.timerAfterFallDamage.getValue() && this.lastHurtWasFallDamage) {
                  mc.getTimer().timerSpeed = (float)Math.max(0.1, this.timerAfterFallDamageVal.getValue());
               } else if (this.packetDelayed && this.timerAtBlink.getValue()) {
                  mc.getTimer().timerSpeed = (float)Math.max(0.1, this.timerAtBlinkVal.getValue());
                  this.packetDelayed = false;
               } else {
                  mc.getTimer().timerSpeed = (float)Math.max(0.1, this.time.getValue());
               }
            }

            return;
         }
      }

      mc.getTimer().timerSpeed = 1.0F;
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      if (event.getWorld() == null) {
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   @Override
   public void onSound(EventSound event) {
      double x = event.getX();
      double d = 0.01;
      if (this.isWithinTolerance(x, mc.thePlayer.posX, d)) {
         x = event.getY();
         double d3 = 0.01;
         if (this.isWithinTolerance(x, mc.thePlayer.posY, d3)) {
            x = event.getZ();
            double d5 = 0.01;
            if (this.isWithinTolerance(x, mc.thePlayer.posZ, d5)) {
               if (event.getSoundName().equals("game.player.hurt.fall.small") || event.getSoundName().equals("game.player.hurt.fall.big")) {
                  this.timeHelper.reset();
               }

               if (event.getSoundName().equals("game.player.hurt")) {
                  this.lastHurtWasFallDamage = !this.timeHelper.reached2(100L);
               }
            }
         }
      }
   }

   @Override
   public void onPacketDelay(EventPacketDelay event) {
      if (event.isDelayed()) {
         this.packetDelayed = true;
      }
   }

   @Override
   public void onPacketDelay2(EventPacketDelay event) {
      if (event.isDelayed()) {
         this.packetDelayed = true;
      }
   }

   private boolean isWithinTolerance(double d, double d2, double d3) {
      return !(Math.abs(d - d2) > d3);
   }

}
