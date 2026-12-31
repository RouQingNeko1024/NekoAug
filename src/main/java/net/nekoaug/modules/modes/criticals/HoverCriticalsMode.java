package net.nekoaug.modules.modes.criticals;

import net.nekoaug.ClientManagers;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.StringValue;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;

public class HoverCriticalsMode extends CriticalsMode implements PacketListener {
   private final StringValue hoverMode;
   private final BooleanValue hoverNoFall;
   private final BooleanValue hoverOnlyCombat;
   private int jState;
   private boolean aacLastState;

   public HoverCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "Hover");
      this.hoverMode = (StringValue)new StringValue(this.parentModule, "HoverMode", "AAC4",
         new String[]{"AAC4", "AAC4Other", "OldRedesky", "Normal1", "Normal2", "Minis", "Minis2", "TPCollide", "2b2t"},
         this.modeSetting).withDisplayName("HoverMode");
      this.hoverNoFall = (BooleanValue)new BooleanValue(this.parentModule, "Hover-NoFall", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.hoverOnlyCombat = (BooleanValue)new BooleanValue(this.parentModule, "Hover-OnlyCombat", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.jState = 0;
      this.aacLastState = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new HoverCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.jState = 0;
   }

   @Override
   public void onDisable() {
      this.jState = 0;
      this.aacLastState = false;
   }

   private boolean inCombat() {
      return mc.thePlayer != null && (mc.thePlayer.hurtTime > 0
         || (ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null));
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S08PacketPlayerPosLook) {
         this.jState = 0;
      }
   }

   @Override
   public void onPacket2(EventPacket event) {
      Packet packet = event.getPacket();
      if (!(packet instanceof C03PacketPlayer)) {
         return;
      }
      if (mc.thePlayer == null) {
         return;
      }
      if (this.hoverOnlyCombat.getValue() && !this.inCombat()) {
         return;
      }
      C03PacketPlayer player = (C03PacketPlayer)packet;
      player.setMoving(true);
      String mode = this.hoverMode.getSelectedValue().toLowerCase();
      switch (mode) {
         case "2b2t":
            if (mc.thePlayer.onGround) {
               player.setOnGround(false);
               this.jState++;
               if (this.jState == 2) {
                  player.setPositionY(player.getPositionY() + 0.02);
               } else if (this.jState == 3) {
                  player.setPositionY(player.getPositionY() + 0.01);
               } else if (this.jState == 4) {
                  if (this.hoverNoFall.getValue()) {
                     player.setOnGround(true);
                  }
                  this.jState = 1;
               } else {
                  this.jState = 1;
               }
            } else {
               this.jState = 0;
            }
            break;
         case "minis2":
            if (mc.thePlayer.onGround && !this.aacLastState) {
               player.setOnGround(mc.thePlayer.onGround);
               this.aacLastState = mc.thePlayer.onGround;
               return;
            }
            this.aacLastState = mc.thePlayer.onGround;
            if (mc.thePlayer.onGround) {
               player.setOnGround(false);
               this.jState++;
               if (this.jState % 2 == 0) {
                  player.setPositionY(player.getPositionY() + 0.015625);
               } else if (this.jState > 100) {
                  if (this.hoverNoFall.getValue()) {
                     player.setOnGround(true);
                  }
                  this.jState = 1;
               }
            } else {
               this.jState = 0;
            }
            break;
         case "tpcollide":
            if (mc.thePlayer.onGround) {
               player.setOnGround(false);
               this.jState++;
               if (this.jState == 2) {
                  player.setPositionY(player.getPositionY() + 0.20000004768372);
               } else if (this.jState == 3) {
                  player.setPositionY(player.getPositionY() + 0.12160004615784);
               } else if (this.jState == 4) {
                  if (this.hoverNoFall.getValue()) {
                     player.setOnGround(true);
                  }
                  this.jState = 1;
               } else {
                  this.jState = 1;
               }
            } else {
               this.jState = 0;
            }
            break;
         case "minis":
            if (mc.thePlayer.onGround && !this.aacLastState) {
               player.setOnGround(mc.thePlayer.onGround);
               this.aacLastState = mc.thePlayer.onGround;
               return;
            }
            this.aacLastState = mc.thePlayer.onGround;
            if (mc.thePlayer.onGround) {
               player.setOnGround(false);
               this.jState++;
               if (this.jState % 2 == 0) {
                  player.setPositionY(player.getPositionY() + 0.0625);
               } else if (this.jState > 50) {
                  if (this.hoverNoFall.getValue()) {
                     player.setOnGround(true);
                  }
                  this.jState = 1;
               }
            } else {
               this.jState = 0;
            }
            break;
         case "normal1":
            if (mc.thePlayer.onGround) {
               if (!(this.hoverNoFall.getValue() && this.jState == 0)) {
                  player.setOnGround(false);
               }
               this.jState++;
               if (this.jState == 2) {
                  player.setPositionY(player.getPositionY() + 0.001335979112147);
               } else if (this.jState == 3) {
                  player.setPositionY(player.getPositionY() + 0.0000000131132);
               } else if (this.jState == 4) {
                  player.setPositionY(player.getPositionY() + 0.0000000194788);
               } else if (this.jState == 5) {
                  player.setPositionY(player.getPositionY() + 0.00000000001304);
               } else if (this.jState == 6) {
                  if (this.hoverNoFall.getValue()) {
                     player.setOnGround(true);
                  }
                  this.jState = 1;
               } else {
                  this.jState = 1;
               }
            } else {
               this.jState = 0;
            }
            break;
         case "aac4other":
            if (mc.thePlayer.onGround && !this.aacLastState && this.hoverNoFall.getValue()) {
               player.setOnGround(mc.thePlayer.onGround);
               this.aacLastState = mc.thePlayer.onGround;
               player.setPositionY(player.getPositionY() + 0.00101);
               return;
            }
            this.aacLastState = mc.thePlayer.onGround;
            player.setPositionY(player.getPositionY() + 0.001);
            if (mc.thePlayer.onGround || !this.hoverNoFall.getValue()) {
               player.setOnGround(false);
            }
            break;
         case "aac4":
            if (mc.thePlayer.onGround && !this.aacLastState && this.hoverNoFall.getValue()) {
               player.setOnGround(mc.thePlayer.onGround);
               this.aacLastState = mc.thePlayer.onGround;
               player.setPositionY(player.getPositionY() + 0.000000000000136);
               return;
            }
            this.aacLastState = mc.thePlayer.onGround;
            player.setPositionY(player.getPositionY() + 0.000000000000036);
            if (mc.thePlayer.onGround || !this.hoverNoFall.getValue()) {
               player.setOnGround(false);
            }
            break;
         case "normal2":
            if (mc.thePlayer.onGround) {
               if (!(this.hoverNoFall.getValue() && this.jState == 0)) {
                  player.setOnGround(false);
               }
               this.jState++;
               if (this.jState == 2) {
                  player.setPositionY(player.getPositionY() + 0.00000000000667547);
               } else if (this.jState == 3) {
                  player.setPositionY(player.getPositionY() + 0.00000000000045413);
               } else if (this.jState == 4) {
                  player.setPositionY(player.getPositionY() + 0.000000000000036);
               } else if (this.jState == 5) {
                  if (this.hoverNoFall.getValue()) {
                     player.setOnGround(true);
                  }
                  this.jState = 1;
               } else {
                  this.jState = 1;
               }
            } else {
               this.jState = 0;
            }
            break;
         case "oldredesky":
            if (this.hoverNoFall.getValue() && mc.thePlayer.fallDistance > 0.0F) {
               player.setOnGround(true);
               return;
            }
            if (mc.thePlayer.onGround) {
               player.setOnGround(false);
            }
            break;
         default:
            break;
      }
   }
}