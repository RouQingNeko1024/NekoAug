package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.EventPerspective;
import net.nekoaug.events.listeners.PerspectiveListener;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;

public class AspectRatio extends Module implements PerspectiveListener {
   private final DoubleValue aspect;
   private final BooleanValue hand;

   public AspectRatio() {
       super("AspectRatio", "BildschirmVerzerrung", new Color(235, 119, 110), Categorys.RENDER);
      this.aspect = new DoubleValue(this, "Aspect", 1.0, 0.0, 5.0, 2);
      this.hand = new BooleanValue(this, "Hand", true);
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)48);
   }

   public void onPerspective(EventPerspective event) {
      if (!event.isHandPass() || this.hand.getValue()) {
         event.setAspectRatio(event.getAspectRatio() * (float)this.aspect.getValue());
      }
   }

}
