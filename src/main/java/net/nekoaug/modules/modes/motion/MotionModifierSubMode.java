package net.nekoaug.modules.modes.motion;

import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.EventPacketDelay;
import net.nekoaug.events.listeners.MoveEntityListener;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.listeners.PacketDelayListener;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.movement.helper.MotionModifierProvider;
import net.nekoaug.settings.CustomSubModeFactory;
import net.nekoaug.modules.Module;
import net.nekoaug.modules.misc.Dummy;
import net.nekoaug.settings.SettingGroup;

public class MotionModifierSubMode extends AbstractSubMode implements PacketDelayListener, PacketListener, MoveInputListener, MotionModifierProvider, UpdateListener, MoveEntityListener {
   private final MotionModifierEngine motionModifierEngine;
   private final Dummy dummy;

   @Override
   public void onMoveInput3(EventMoveInput event) {
      this.motionModifierEngine.onMoveInput(event);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)20);
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)21);
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)25);
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      this.motionModifierEngine.onMoveEntity(event);
   }

   public MotionModifierSubMode(Module module, SettingGroup doubleValue, String str) {
       super(module, doubleValue, str);
      this.dummy = new Dummy();
      this.motionModifierEngine = new MotionModifierEngine(this.dummy);
      this.motionModifierEngine.initRuleSettings();
   }

   @Override
   public void onPacket2(EventPacket event) {
      this.motionModifierEngine.onSendPacket(event);
   }

   public static CustomSubModeFactory factory() {
      return (obj, obj2, obj3) -> new MotionModifierSubMode((Module)obj, (SettingGroup)obj2, (String)obj3);
   }

   @Override
   public void onUpdate2() {
      this.motionModifierEngine.onPreUpdate();
   }

   @Override
   public void onPacketDelay(EventPacketDelay event) {
      this.motionModifierEngine.onOutgoingPacketDelay(event);
   }

   @Override
   public void onDisable() {
      this.motionModifierEngine.onDisable();
   }

   @Override
   public void onUpdate() {
      this.motionModifierEngine.onPostUpdate();
   }

   @Override
   public Dummy getDummy() {
      return this.dummy;
   }

   @Override
   public MotionModifierEngine getMotionModifierEngine() {
      return this.motionModifierEngine;
   }

   @Override
   public void onEnable() {
      this.motionModifierEngine.onEnable();
   }
}
