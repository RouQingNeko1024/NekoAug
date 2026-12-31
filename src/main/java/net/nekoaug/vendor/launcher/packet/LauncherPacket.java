package net.nekoaug.vendor.launcher.packet;


import net.nekoaug.vendor.launcher.NettyPacketBuf;
public interface LauncherPacket {
   void write(NettyPacketBuf nettyPacketBuf) throws Exception;

   void read(NettyPacketBuf nettyPacketBuf) throws Exception;
}
