package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.events.listeners.AttackEntityListener;
import net.nekoaug.utils.MoveUtil;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.play.client.C03PacketPlayer;

public class IntaveSemiCriticalsMode extends CriticalsMode implements AttackEntityListener {

   public IntaveSemiCriticalsMode(Criticals criticals, SettingGroup doubleValue) {
      super(criticals, doubleValue, "IntaveSemi");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)1);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new IntaveSemiCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (mc.thePlayer == null) {
         return;
      }

      Criticals criticals = (Criticals)this.parentModule;
      if (mc.thePlayer.isBurning() && criticals.ignoreOnFire.getValue()) {
         return;
      }

      if (!mc.thePlayer.isSprinting() && criticals.onlyWhileSprinting.getValue()) {
         return;
      }

      if (mc.thePlayer.onGround && !MoveUtil.isMoving()) {
         double x = mc.thePlayer.posX;
         double y = mc.thePlayer.posY;
         double z = mc.thePlayer.posZ;
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y - 1.0E-9, z, false));
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 1.0E-9, z, false));
      }
   }
}
