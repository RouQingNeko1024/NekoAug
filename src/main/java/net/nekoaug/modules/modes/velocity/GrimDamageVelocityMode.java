package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C0APacketAnimation;

public class GrimDamageVelocityMode extends VelocityMode implements UpdateListener {

   public GrimDamageVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "GrimDamage");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new GrimDamageVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null || mc.thePlayer.hurtTime != 9) {
         return;
      }

      Entity target = null;
      for (Object o : mc.theWorld.loadedEntityList) {
         Entity entity = (Entity)o;
         if (entity instanceof EntityLivingBase && entity != mc.thePlayer && mc.thePlayer.getDistanceToEntity(entity) <= 3.0F) {
            target = entity;
            break;
         }
      }

      if (target != null) {
         for (int i = 0; i < 12; i++) {
            mc.thePlayer.sendQueue.addToSendQueue(new C02PacketUseEntity(target, C02PacketUseEntity.Action.ATTACK));
            mc.thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
         }
      }

      mc.thePlayer.motionX *= 0.07776;
      mc.thePlayer.motionZ *= 0.07776;
   }
}
