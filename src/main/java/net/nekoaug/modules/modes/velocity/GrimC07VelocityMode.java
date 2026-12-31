package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class GrimC07VelocityMode extends VelocityMode implements PacketListener, TickListener {
   private final BooleanValue alwaysValue;
   private final BooleanValue onlyAirValue;
   private final BooleanValue worldValue;
   private final BooleanValue sendC03Value;
   private final BooleanValue c06Value;
   private final DoubleValue flagPauseValue;
   private boolean gotVelo;
   private final TimeHelper flagTimer = new TimeHelper();

   public GrimC07VelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "GrimC07");
      this.alwaysValue = (BooleanValue)new BooleanValue(this.parentModule, "Always", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.onlyAirValue = (BooleanValue)new BooleanValue(this.parentModule, "OnlyBreakAir", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.worldValue = (BooleanValue)new BooleanValue(this.parentModule, "BreakOnWorld", false, this.modeSetting).withVisibility(() -> this.isSelected());
      this.sendC03Value = (BooleanValue)new BooleanValue(this.parentModule, "SendC03", false, this.modeSetting).withVisibility(() -> this.isSelected());
      this.c06Value = (BooleanValue)new BooleanValue(this.parentModule, "Send1.17C06", false, this.modeSetting).withVisibility(() -> this.isSelected());
      this.flagPauseValue = new DoubleValue(this.parentModule, "FlagPause-Time", 50.0, 0.0, 5000.0, 0, this.modeSetting).visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)40);
   }

   @Override
   public void onEnable() {
      this.gotVelo = false;
      this.flagTimer.reset();
   }

   @Override
   public void onDisable() {
      this.gotVelo = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new GrimC07VelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S08PacketPlayerPosLook) {
         this.flagTimer.reset();
      }

      if (!this.flagTimer.reached(this.flagPauseValue.getValue()) && mc.thePlayer != null && mc.thePlayer.ticksExisted > 20) {
         this.gotVelo = false;
         return;
      }

      if (packet instanceof S12PacketEntityVelocity && mc.thePlayer != null && ((S12PacketEntityVelocity)packet).getEntityID() == mc.thePlayer.getEntityId()) {
         event.cancel();
         this.gotVelo = true;
      } else if (packet instanceof S27PacketExplosion) {
         event.cancel();
         this.gotVelo = true;
      }
   }

   @Override
   public void onTick() {
      if (!this.flagTimer.reached(this.flagPauseValue.getValue())) {
         this.gotVelo = false;
         return;
      }

      if (mc.thePlayer != null && mc.theWorld != null) {
         if (this.gotVelo || this.alwaysValue.getValue()) {
            BlockPos pos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
            if (this.checkBlock(pos) || this.checkBlock(pos.up())) {
               this.gotVelo = false;
            }
         }
      }
   }

   private boolean checkBlock(BlockPos pos) {
      if (!this.onlyAirValue.getValue() || mc.theWorld.isAirBlock(pos)) {
         if (this.sendC03Value.getValue()) {
            if (this.c06Value.getValue()) {
               mc.getNetHandler()
                  .addToSendQueue(
                     new C03PacketPlayer.C06PacketPlayerPosLook(
                        mc.thePlayer.posX,
                        mc.thePlayer.posY,
                        mc.thePlayer.posZ,
                        mc.thePlayer.rotationYaw,
                        mc.thePlayer.rotationPitch,
                        mc.thePlayer.onGround
                     )
                  );
            } else {
               mc.getNetHandler().addToSendQueue(new C03PacketPlayer(mc.thePlayer.onGround));
            }
         }

         mc.getNetHandler()
            .addToSendQueue(
               new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK, pos, EnumFacing.DOWN)
            );
         if (this.worldValue.getValue()) {
            mc.theWorld.setBlockToAir(pos);
         }

         return true;
      }

      return false;
   }
}
