package net.nekoaug.events.listeners;

import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventSilentSlot;
import de.florianmichael.dietrichevents2.StateTypes;

public interface SilentSlotListener {
   EventSilentSlot SILENT_SLOT_EVENT = new EventSilentSlot();

   void onSilentSlot();

   default void onSilentSlot2() {
   }

   static void onSilentSlot(StateTypes stateTypes) {
      EventSilentSlot.setState(SILENT_SLOT_EVENT, stateTypes);
      EventManager.getEventBus().post(34, SILENT_SLOT_EVENT);
   }
}
