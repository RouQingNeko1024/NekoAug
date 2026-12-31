package net.nekoaug.utils;

import net.nekoaug.events.EventManager;
import net.nekoaug.events.listeners.TickListener;
import org.lwjgl.input.Mouse;

public class MouseWheelTracker implements TickListener {
   public int lastDelta = 0;
   public int accumulatedDelta = 0;

   public int consumeDelta() {
      int accumulatedDelta2 = this.accumulatedDelta;
      this.accumulatedDelta = 0;
      return accumulatedDelta2;
   }

   public MouseWheelTracker() {
      EventManager.getEventBus().subscribe(40, this);
   }

   public void unregister(int n, char ch, char ch2) {
      EventManager.getEventBus().unsubscribe(40, this);
   }

   @Override
   public void onTick4() {
      this.accumulatedDelta = 0;
   }

   public void pollMouseWheel() {
      this.lastDelta = Mouse.getDWheel();
      this.accumulatedDelta = this.accumulatedDelta + this.lastDelta;
   }
}
