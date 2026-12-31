package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.settings.StringValue;

public class NoBob extends Module implements UpdateListener {
   public final StringValue mode;

   public NoBob() {
       super("NoBob", "KeinBob", new Color(121, 232, 163), Categorys.RENDER);
      this.mode = new StringValue(this, "Mode", "Normal", new String[]{"Normal", "NoScreenBobbing"});
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
   }

   public void onUpdate() {
      if (this.mode.getSelectedValue().equals("Normal")) {
         mc.thePlayer.distanceWalkedModified = 0.0F;
      }
   }

}
