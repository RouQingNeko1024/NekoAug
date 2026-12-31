package net.nekoaug.events.listeners;


import net.nekoaug.events.EventChunkLoad;
import net.nekoaug.events.EventManager;
public interface ChunkLoadListener {
   void onChunkLoad(EventChunkLoad event);

   static void onChunkLoad(int n, int n2) {
      EventManager.getEventBus().post(56, new EventChunkLoad(n, n2));
   }
}
