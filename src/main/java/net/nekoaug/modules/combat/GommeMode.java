package net.nekoaug.modules.combat;

import java.awt.Color;
import java.util.ArrayList;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.SilentSlotListener;
import net.nekoaug.utils.TuplePair;
import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.utils.player.InventoryUtil;
import net.nekoaug.events.listeners.AttackEntityListener;
import net.nekoaug.utils.player.SilentSlotManager;
import net.nekoaug.settings.BooleanValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

public class GommeMode extends Module implements AttackEntityListener, SilentSlotListener {
   private final BooleanValue silentSlotSwitching;
   private Entity lastAttackedEntity;

   public GommeMode() {
       super("GommeMode", "GommeModus", new Color(167, 85, 250), Categorys.COMBAT);
      this.silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
      this.lastAttackedEntity = null;
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)1);
      this.toggleEventSubscription((byte)34);
   }

   public void onAttackEntity(EventAttackEntity event) {
      this.lastAttackedEntity = event.getTarget();
   }

   public void onSilentSlot() {
      if (this.lastAttackedEntity != null && this.lastAttackedEntity instanceof EntityLivingBase) {
         if (((EntityLivingBase)this.lastAttackedEntity).hurtTime < 6) {
            this.lastAttackedEntity = null;
         } else {
            ItemStack currentEquippedItem = mc.thePlayer.getCurrentEquippedItem();
            if ((currentEquippedItem == null || currentEquippedItem.getItem() instanceof ItemSword || !mc.thePlayer.isUsingItem()) && !mc.playerController.isHittingBlock) {
               ArrayList sortedWeapons = InventoryUtil.getSortedWeapons(mc.thePlayer.inventoryContainer, (byte)36);
               if (!sortedWeapons.isEmpty()) {
                  TuplePair tuplePair = (TuplePair)sortedWeapons.get(0);
                  if ((Integer)tuplePair.getSecond() - 36 != mc.thePlayer.inventory.currentItem) {
                     SilentSlotManager.requestSlot(this, (byte)8, (Integer)tuplePair.getSecond() - 36, this.silentSlotSwitching.getValue());
                  }
               }
            }
         }
      }
   }

}
