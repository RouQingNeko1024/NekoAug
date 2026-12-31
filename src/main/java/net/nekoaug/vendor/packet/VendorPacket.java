package net.nekoaug.vendor.packet;

import net.nekoaug.vendor.network.VendorPacketBuffer;

public interface VendorPacket {
   void writePacketData(VendorPacketBuffer buf) throws Exception;

   void readPacketData(VendorPacketBuffer buf) throws Exception;
}
