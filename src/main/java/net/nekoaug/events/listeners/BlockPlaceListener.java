package net.nekoaug.events.listeners;


import net.nekoaug.events.BlockPlaceStage;
import net.nekoaug.events.EventBlockPlace;
import net.nekoaug.events.EventManager;
public interface BlockPlaceListener {
   EventBlockPlace BLOCK_PLACE_EVENT = new EventBlockPlace();

   default void onBlockPlace(EventBlockPlace event) {
   }

   static EventBlockPlace onBlockPlace3(BlockPlaceStage blockPlaceStage) {
      BLOCK_PLACE_EVENT.reset(blockPlaceStage);
      EventManager.getEventBus().post(60, BLOCK_PLACE_EVENT);
      return BLOCK_PLACE_EVENT;
   }

   default void onBlockPlace2(EventBlockPlace event) {
   }
}
