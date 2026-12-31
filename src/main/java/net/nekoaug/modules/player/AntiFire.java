package net.nekoaug.modules.player;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.minecraft.network.play.client.C03PacketPlayer;

public class AntiFire extends Module implements UpdateListener {
   public final BooleanValue onlyOnGround;
   public final DoubleValue maxPacketsPerTick;

   public AntiFire() {
       super("AntiFire", "GegenFeuer", new Color(252, 186, 3), Categorys.PLAYER);
      this.onlyOnGround = new BooleanValue(this, "OnlyOnGround", false);
      this.maxPacketsPerTick = new DoubleValue(this, "MaxPacketsPerTick", 20.0, 0.0, 100.0, 0);
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
   }

   public void onUpdate2() {
      if (mc.thePlayer.isBurning() && (mc.thePlayer.onGround || !this.onlyOnGround.getValue())) {
         for (int i = 0; (double)i < this.maxPacketsPerTick.getValue(); i++) {
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer(mc.thePlayer.onGround));
         }
      }
   }

}
