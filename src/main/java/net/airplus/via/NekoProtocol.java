package net.airplus.via;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C16PacketClientStatus;

/** Compatibility surface for the native client settings. Pipeline state lives in ViaSession. */
public final class NekoProtocol {
   private static boolean started;
   public static volatile ProtocolVersion targetProtocolVersion = ProtocolVersion.v1_8;
   public static synchronized void initialize() {
      if (started) return;
      started = true;
       java.io.File folder = new java.io.File(Minecraft.getMinecraft().mcDataDir, "nekoaug/via");
       ViaSettings.configure(folder);
       ViaHooks.start(folder, "1.30");
   }
    public static void loggedIn(io.netty.channel.Channel channel) {
       ViaSession session = ViaSession.of(channel);
       ProtocolVersion target = session == null ? LegacyVia.currentTarget() : session.target;
       targetProtocolVersion = target == null ? ProtocolVersion.v1_8 : target;
    }
   public static void select(ProtocolVersion target) {
      targetProtocolVersion = target;
      String setting = target.equals(ProtocolVersion.v1_8) ? ViaSettings.NATIVE : target.getName();
      if (!setting.equals(ViaSettings.global())) ViaSettings.setGlobal(setting);
   }
   public static void sendOpenInventoryPacketIfLegacy() {
      if (targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_11_1)) {
         Minecraft.getMinecraft().getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.OPEN_INVENTORY_ACHIEVEMENT));
      }
   }
   public static double getMotionZeroThreshold() { return targetProtocolVersion.newerThan(ProtocolVersion.v1_9) ? 0.003 : 0.005; }
}
