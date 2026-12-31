package net.minecraft.network.play.client;

import net.airplus.via.*;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C01PacketChatMessage implements Packet {
   private String message;

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }

   @Override
   public void readPacketData(PacketBuffer buf) throws IOException {
      this.message = buf.readUtf8String(ViaHooks.chatLimit(100));
   }

   public C01PacketChatMessage() {
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processChatMessage(this);
   }

   public C01PacketChatMessage(String str) {
      int limit = ViaHooks.chatLimit(100);
      if (str.length() > limit) {
         str = str.substring(0, limit);
      }

      this.message = str;
   }

   @Override
   public void writePacketData(PacketBuffer buf) throws IOException {
      buf.writeString(this.message);
   }

   public String getMessage() {
      return this.message;
   }
}
