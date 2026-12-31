package net.nekoaug.modules.misc;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.NekoAug;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.utils.TimeHelper;

public class AquaMessenger extends Module implements TickListener {
   public boolean pendingConnectWarning;
   private final TimeHelper timeHelper;

   public AquaMessenger() {
       super("AquaMessenger", "WasserBote", new Color(52, 235, 195), Categorys.MISC);
      this.pendingConnectWarning = false;
      this.timeHelper = new TimeHelper();
   }

   public void onEnable() {
      this.pendingConnectWarning = true;
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
   }

   public void onTick() {
      if (this.timeHelper.reached2(10000L) && !NekoAug.getInstance().getUsername().isEmpty()) {
         if (this.pendingConnectWarning) {
            this.sendChatMessage2("Attention: chat messages are unsecure!");
            this.timeHelper.reset();
            this.pendingConnectWarning = false;
         }
      }
   }

}
