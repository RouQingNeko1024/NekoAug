package net.nekoaug.modules.misc;

import java.awt.Color;
import java.util.HashMap;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.ui.notifications.NotificationLevel;
import net.nekoaug.ui.notifications.NotificationManager;
import net.nekoaug.events.listeners.LoadWorldListener;
import net.nekoaug.events.EventLoadWorld;
import net.nekoaug.NekoAug;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.options.NotificationCategoryOption;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPotion;

public class BeverageNotify extends Module implements TickListener, LoadWorldListener {
   private final BooleanValue deadPlayers;
   private final DoubleValue notifyDelay;
   private final HashMap notifiedCooldowns;

   public BeverageNotify() {
       super("BeverageNotify", "GetränkeWarnung", new Color(245, 200, 66), Categorys.MISC);
      this.deadPlayers = (BooleanValue)(new BooleanValue(this, "DeadPlayers", true)).markVisualOnly();
      this.notifyDelay = (DoubleValue)(new DoubleValue(this, "NotifyDelay", 4000.0, 0.0, 10000.0, 0)).markVisualOnly();
      this.notifiedCooldowns = new HashMap();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.notifiedCooldowns.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
      this.toggleEventSubscription((byte)17);
   }

   @Override
   public void onTick() {
      mc.theWorld.playerEntities.stream().filter(obj -> this.shouldNotifyDrinking((EntityPlayer)obj)).forEach(obj2 -> this.notifyPlayerDrinking((EntityPlayer)obj2));
   }

   private boolean shouldNotifyDrinking(EntityPlayer player) {
      boolean flag = (!player.isDead || this.deadPlayers.getValue())
         && !(player instanceof EntityPlayerSP)
         && player.isUsingItem()
         && player.getCurrentEquippedItem() != null
         && player.getCurrentEquippedItem().getItem() instanceof ItemPotion;
      if (flag) {
         Long val = (Long)this.notifiedCooldowns.get(player.getName());
         if (val != null) {
            if (val > System.currentTimeMillis()) {
               return false;
            }

            this.notifiedCooldowns.remove(player.getName());
         }
      }

      return flag;
   }

   private void notifyPlayerDrinking(EntityPlayer player) {
      String str = "§e"
         + player.getName()
         + "§r is drinking "
         + (player.getCurrentEquippedItem() != null ? "\"" + player.getCurrentEquippedItem().getDisplayName() + "\"" : "")
         + "!";
      this.sendChatMessage2(str);
      if (NekoAug.getInstance().getModuleManager().notifications.isToggled() && NotificationCategoryOption.BEVERAGE_NOTIFICATION.isSelected()) {
         NotificationLevel info = NotificationLevel.INFO;
         NotificationManager.pushNotification("BeverageNotify", str, info);
      }

      this.notifiedCooldowns.put(player.getName(), (long)((double)System.currentTimeMillis() + this.notifyDelay.getValue()));
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.notifiedCooldowns.clear();
   }

}
