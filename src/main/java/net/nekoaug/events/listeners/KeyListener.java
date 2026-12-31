package net.nekoaug.events.listeners;


import net.nekoaug.events.EventKey;
import net.nekoaug.events.EventManager;
import net.nekoaug.events.KeyInputSource;
public interface KeyListener {
   EventKey KEY_EVENT = new EventKey();

   default void onKey(EventKey event) {
   }

   default void onKey2(EventKey event) {
   }

   static EventKey onKey(int n, boolean flag, boolean flag2, KeyInputSource keyInputSource) {
      EventKey.reset(KEY_EVENT, keyInputSource, n, flag, flag2);
      EventManager.getEventBus().post(14, KEY_EVENT);
      return KEY_EVENT;
   }

   default void onKey3(EventKey event) {
   }
}
