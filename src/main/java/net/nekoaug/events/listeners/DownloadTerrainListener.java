package net.nekoaug.events.listeners;


import net.nekoaug.events.EventDownloadTerrain;
import net.nekoaug.events.EventManager;
public interface DownloadTerrainListener {
   EventDownloadTerrain DOWNLOAD_TERRAIN_EVENT = new EventDownloadTerrain();

   void onDownloadTerrain();

   static void onDownloadTerrain2() {
      EventManager.getEventBus().post(8, DOWNLOAD_TERRAIN_EVENT);
   }
}
