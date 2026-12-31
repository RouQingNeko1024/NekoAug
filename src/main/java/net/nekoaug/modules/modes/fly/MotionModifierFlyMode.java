package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.EventPacketDelay;
import net.nekoaug.modules.modes.motion.MotionModifierEngine;
import net.nekoaug.modules.misc.Dummy;
import net.nekoaug.modules.movement.Fly;

public class MotionModifierFlyMode extends FlyMode {
   private final MotionModifierEngine motionModifierEngine;
   public final Dummy dummy;

   public MotionModifierFlyMode(String str, Fly fly2) {
       super(str, fly2);
      this.dummy = new Dummy();
      this.motionModifierEngine = new MotionModifierEngine(this.dummy);
      this.motionModifierEngine.initRuleSettings();
   }

   @Override
   public void onEnable() {
      this.motionModifierEngine.onEnable();
   }

   @Override
   public void onDisable() {
      this.motionModifierEngine.onDisable();
   }

   @Override
   public void onPreUpdate() {
      this.motionModifierEngine.onPreUpdate();
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onPostUpdate() {
      this.motionModifierEngine.onPostUpdate();
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      this.motionModifierEngine.onMoveEntity(event);
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      this.motionModifierEngine.onMoveInput(event);
   }

   @Override
   public void onSendPacket(EventPacket event) {
      this.motionModifierEngine.onSendPacket(event);
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      this.motionModifierEngine.onOutgoingPacketDelay(event);
   }

   public MotionModifierEngine getMotionModifierEngine() {
      return this.motionModifierEngine;
   }
}
