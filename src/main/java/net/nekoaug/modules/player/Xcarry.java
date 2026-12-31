package net.nekoaug.modules.player;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.minecraft.network.play.client.C0DPacketCloseWindow;

public class Xcarry extends Module implements PacketListener {

   public Xcarry() {
       super("Xcarry", "Behalten des X Förmigen Inventares", Color.WHITE, Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onPacket2(EventPacket event) {
      if (event.getPacket() instanceof C0DPacketCloseWindow) {
         if (((C0DPacketCloseWindow)event.getPacket()).getWindowId() == mc.thePlayer.openContainer.windowId) {
            event.cancel();
         }
      }
   }
}
