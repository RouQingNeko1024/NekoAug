package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.EventClick;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventStep;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.EventPacketDelay;
import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.interfaces.MC;

public abstract class FlyMode implements MC {
   private final String name;
   public final Fly fly;
   public double startY;
   public double jumpY;

   public FlyMode(String str, Fly fly2) {
      this.name = str;
      this.fly = fly2;
   }

   public abstract void onEnable();

   public abstract void onDisable();

   public abstract void onPreUpdate();

   public abstract void onMotion(EventMotion event);

   public abstract void onMoveEntity(EventMoveEntity event);

   public void onMoveInput(EventMoveInput event) {
   }

   public String getName() {
      return this.name;
   }

   public void onJumpMove(EventMove event) {
   }

   public void onMoveFlying(EventMove event) {
   }

   public void onBlockBoundingBox(EventBlockBoundingBox event) {
   }

   public void onReadPacket(EventPacket event) {
   }

   public void onSendPacket(EventPacket event) {
   }

   public void onPostUpdate() {
   }

   public void onOutgoingPacketDelay(EventPacketDelay event) {
   }

   public void onIncomingPacketDelay(EventPacketDelay event) {
   }

   public void onClick(EventClick event) {
   }

   public void onEarlyTick() {
   }

   public void onSilentSlot() {
   }

   public void onUpdate() {
   }

   public void onPostMotion() {
   }

   public void onJump(EventMoveInput event) {
   }

   public void onStep(EventStep event) {
   }

   public void onPostStep() {
   }

}
