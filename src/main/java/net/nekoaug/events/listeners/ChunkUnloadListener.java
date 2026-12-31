package net.nekoaug.events.listeners;


import net.nekoaug.events.EventChunkUnload;
import net.nekoaug.events.EventManager;
public interface ChunkUnloadListener {
   EventChunkUnload CHUNK_UNLOAD_EVENT = new EventChunkUnload();

   static void onChunkUnload(long l) {
      EventChunkUnload.reset(CHUNK_UNLOAD_EVENT, l);
      EventManager.getEventBus().post(64, CHUNK_UNLOAD_EVENT);
   }

   void onChunkUnload2(long l);
}
