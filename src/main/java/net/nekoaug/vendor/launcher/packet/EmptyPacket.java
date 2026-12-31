package net.nekoaug.vendor.launcher.packet;


import net.nekoaug.vendor.launcher.NettyPacketBuf;
public class EmptyPacket implements LauncherPacket {
   @Override
   public void read(NettyPacketBuf nettyPacketBuf) throws Exception {
   }

   @Override
   public void write(NettyPacketBuf nettyPacketBuf) throws Exception {
   }
}
