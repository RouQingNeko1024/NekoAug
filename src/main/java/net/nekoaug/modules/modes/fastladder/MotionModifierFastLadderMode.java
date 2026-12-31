package net.nekoaug.modules.modes.fastladder;

import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.MoveEntityListener;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.modes.motion.MotionModifierEngine;
import net.nekoaug.modules.movement.helper.FastLadderMotionModifier;
import net.nekoaug.modules.movement.helper.MotionModifierProvider;
import net.nekoaug.modules.misc.Dummy;
import net.nekoaug.modules.movement.FastLadder;
import net.nekoaug.settings.SettingGroup;

public class MotionModifierFastLadderMode extends FastLadderMode implements MotionModifierProvider, UpdateListener, MoveEntityListener, MoveInputListener, PacketListener {
   private final Dummy dummy;
   private final MotionModifierEngine motionModifierEngine;

   public MotionModifierFastLadderMode(FastLadder fastLadder, SettingGroup doubleValue, String str) {
       super(fastLadder, doubleValue, str);
      this.dummy = new Dummy();
      this.motionModifierEngine = new FastLadderMotionModifier(this, this.dummy, fastLadder);
      this.motionModifierEngine.initRuleSettings();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)20);
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)21);
      this.toggleEventSubscription((byte)26);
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
   public void onUpdate2() {
      this.motionModifierEngine.onPreUpdate();
   }

   @Override
   public void onUpdate() {
      this.motionModifierEngine.onPostUpdate();
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      this.motionModifierEngine.onMoveEntity(event);
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      this.motionModifierEngine.onMoveInput(event);
   }

   @Override
   public void onPacket2(EventPacket event) {
      this.motionModifierEngine.onSendPacket(event);
   }

   @Override
   public MotionModifierEngine getMotionModifierEngine() {
      return this.motionModifierEngine;
   }

   @Override
   public Dummy getDummy() {
      return this.dummy;
   }
}
