package net.nekoaug.modules.modes.nofall;

import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.player.NoFall;
import net.nekoaug.utils.interfaces.MC;

public abstract class NoFallMode implements MC {
   private final String name;
   protected final NoFall parent;

   public NoFallMode(String str, NoFall noFall) {
      this.name = str;
      this.parent = noFall;
   }

   public String getName() {
      return this.name;
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onUpdate() {
   }

   public void onTick() {
   }

   public void onMotion(EventMotion event) {
   }

   public void onMove(EventMove event) {
   }

   public void onPacket(EventPacket event) {
   }

   public void onReadPacket(EventPacket event) {
   }

   public void onBlockBoundingBox(EventBlockBoundingBox event) {
   }

   public void onJump() {
   }
}
