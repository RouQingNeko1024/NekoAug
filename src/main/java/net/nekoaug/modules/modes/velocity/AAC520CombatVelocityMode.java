package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class AAC520CombatVelocityMode extends VelocityMode implements UpdateListener, PacketListener {
   private int templateX;
   private int templateY;
   private int templateZ;
   private boolean velocityInput;
   private final TimeHelper velocityTimer = new TimeHelper();

   public AAC520CombatVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "AAC5.2.0Combat");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.templateX = 0;
      this.templateY = 0;
      this.templateZ = 0;
      this.velocityInput = false;
   }

   @Override
   public void onDisable() {
      this.templateX = 0;
      this.templateY = 0;
      this.templateZ = 0;
      this.velocityInput = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new AAC520CombatVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }

      if (mc.thePlayer.hurtTime > 0 && this.velocityInput) {
         this.velocityInput = false;
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
         mc.thePlayer.motionY = 0.0;
         mc.thePlayer.jumpMovementFactor = -0.002F;
         mc.getNetHandler()
            .addToSendQueue(
               new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, 1.7976931348623157E+308, mc.thePlayer.posZ, true)
            );
      }

      if (this.velocityTimer.reached(80.0) && this.velocityInput) {
         this.velocityInput = false;
         mc.thePlayer.motionX = (double)this.templateX / 8000.0;
         mc.thePlayer.motionZ = (double)this.templateZ / 8000.0;
         mc.thePlayer.motionY = (double)this.templateY / 8000.0;
         mc.thePlayer.jumpMovementFactor = -0.002F;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity packet2 = (S12PacketEntityVelocity)packet;
         event.cancel();
         this.velocityInput = true;
         this.velocityTimer.reset();
         this.templateX = packet2.getMotionX();
         this.templateZ = packet2.getMotionZ();
         this.templateY = packet2.getMotionY();
      }
   }
}
