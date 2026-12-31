package net.nekoaug.modules.fun;

import java.awt.Color;
import java.util.HashMap;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.EventPacket;
import net.nekoaug.settings.RandomizedRangeSettings;
import net.nekoaug.settings.TextInputSetting;
import net.nekoaug.settings.DynamicSettingList;
import net.nekoaug.NekoAug;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;

public class KillMessage extends Module implements PacketListener, TickListener {
   private final StringValue sequence;
   private final StringValue killMessageMode;
   private final RandomizedRangeSettings delay;
   private final BooleanValue inInv;
   public final DynamicSettingList customKillmessages;
   private int randomMessageIndex;
   private final HashMap pendingKillMessages;
   private final TimeHelper timeHelper;

   public KillMessage() {
       super("KillMessage", "Tötungsnachricht", new Color(46, 77, 66), Categorys.FUN);
      this.sequence = new StringValue(this, "Sequence", "YourFirst", new String[]{"Irrelevant", "YourFirst", "OpponentFirst"});
      this.killMessageMode = new StringValue(
         this, "KillMessageMode", "nekoaug", new String[]{"nekoaug", "L", "GG", "GG AC", "Hahaha", "Spectate", "Random", "Custom"}
      );
      this.delay = (new RandomizedRangeSettings(this, "Delay", 500.0, 2000.0, 0.0, 4000.0, 0)).withoutNotInARow();
      this.inInv = new BooleanValue(this, "InInv", false);
      DynamicSettingList dynamicSettingList2 = new DynamicSettingList(this, "CustomKillmessages", n -> this.createCustomMessageSetting(n), 1, 50).withInitialCount((byte)1);
      SettingVisibilityCondition condition = () -> {
         return this.killMessageMode.getSelectedValue().equals("Custom");
      };
      this.customKillmessages = (DynamicSettingList)dynamicSettingList2.withVisibility(condition);
      this.randomMessageIndex = 1;
      this.pendingKillMessages = new HashMap();
      this.timeHelper = new TimeHelper();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.pendingKillMessages.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)40);
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S02PacketChat && mc.thePlayer != null && mc.theWorld != null) {
         String unformattedText = ((S02PacketChat)packet).getChatComponent().getUnformattedText();
         String name2 = mc.thePlayer.getName();
         if (unformattedText.contains(name2)) {
            String[] strings = unformattedText.split(" ");

            for (Entity entity : (Iterable<Entity>)(mc.theWorld.loadedEntityList)) {
               String name3 = entity.getName();
               if (!(entity instanceof EntityPlayerSP) && unformattedText.contains(name3)) {
                  for (String str : strings) {
                     if (this.sequence.getSelectedValue().equals("YourFirst")) {
                        if (str.contains(name2)) {
                           break;
                        }

                        if (str.contains(name3)) {
                           return;
                        }
                     } else {
                        if (str.contains(name2)) {
                           return;
                        }

                        if (str.contains(name3)) {
                           break;
                        }
                     }
                  }

                  this.pendingKillMessages.put(name3, (long)((double)System.currentTimeMillis() + this.delay.nextValue()));
               }
            }
         }
      }
   }

   @Override
   public void onTick() {
      if (!this.inInv.getValue() || mc.currentScreen == null) {
         for (String str : (Iterable<String>)(this.pendingKillMessages.keySet())) {
            if ((Long)this.pendingKillMessages.get(str) > System.currentTimeMillis()) {
               if (this.timeHelper.reached2((long)this.delay.getLastIntValue())) {
                  this.sendKillMessage(str);
                  this.timeHelper.reset();
                  break;
               }
            }
         }
      }
   }

   private void sendKillMessage(String str) {
      switch (this.killMessageMode.getSelectedValue()) {
         case "nekoaug":
            mc.thePlayer.sendChatMessage(str + " killed by " + NekoAug.getInstance().getName() + "! Learn to cheat Autoclicker User");
            break;
         case "L":
            mc.thePlayer.sendChatMessage("L " + str);
            break;
         case "GG":
            mc.thePlayer.sendChatMessage("gg " + str);
            break;
         case "GG AC":
            mc.thePlayer.sendChatMessage("gg ac user " + str);
            break;
         case "Hahaha":
            mc.thePlayer.sendChatMessage("hahahahahaha " + str);
            break;
         case "Spectate":
            mc.thePlayer.sendChatMessage("Wie ist es so zu spectaten " + str + "?");
            break;
         case "Random":
            switch (this.randomMessageIndex) {
               case 1:
                  mc.thePlayer.sendChatMessage("L " + str);
                  this.randomMessageIndex++;
                  return;
               case 2:
                  mc.thePlayer.sendChatMessage("gg " + str);
                  this.randomMessageIndex++;
                  return;
               case 3:
                  mc.thePlayer.sendChatMessage("gg ac user " + str);
                  this.randomMessageIndex++;
                  return;
               case 4:
                  mc.thePlayer.sendChatMessage("HAHAHAHAHHAHA " + str);
                  this.randomMessageIndex = 1;
                  return;
               default:
                  return;
            }
         case "Custom":
            TextInputSetting textInputSetting = (TextInputSetting)this.customKillmessages.nextEntry();
            if (textInputSetting != null) {
               mc.thePlayer.sendChatMessage(textInputSetting.getValue() + " " + str);
            }
      }
   }

   private TextInputSetting createCustomMessageSetting(int n) {
      return new TextInputSetting(this, "Message_" + n, "killed by nekoaug" + NekoAug.getInstance().getVersion() + "!");
   }

}
