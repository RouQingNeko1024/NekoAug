package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.EventOrientCamera;
import net.nekoaug.events.listeners.OrientCameraListener;
import net.nekoaug.settings.BooleanValue;

public class Child extends Module implements OrientCameraListener {
   public final BooleanValue editEyeHeight;
   public final BooleanValue removeCapes;

   public Child() {
       super("Child", "Kind", new Color(52, 217, 148), Categorys.RENDER);
      this.editEyeHeight = new BooleanValue(this, "EditEyeHeight", true);
      this.removeCapes = new BooleanValue(this, "RemoveCapes", true);
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)24, (byte)3);
   }

   public void onOrientCamera(EventOrientCamera event) {
      if (this.editEyeHeight.getValue()) {
         event.setEyeHeight(0.85F);
      }
   }


}
