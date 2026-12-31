package net.nekoaug.vendor.launcher.net;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.nekoaug.vendor.launcher.ClientArchiveHolder;
import net.nekoaug.vendor.launcher.packet.LauncherPacket;

/**
 * Local replacement for the vendor launcher protocol handler.
 *
 * <p>The original class was the launcher-side half of a remote-control channel:
 * it uploaded a hardware fingerprint, requested encrypted classes from the
 * vendor server and installed the returned decryption key. That behaviour has
 * been removed; what remains is an inert handler that keeps the launcher UI
 * classes compiling and keeps the outbound queue drained locally. No packet is
 * ever written to a socket.
 */
public class LauncherClientHandler extends SimpleChannelInboundHandler<LauncherPacket> {

   private static volatile LauncherClientHandler instance;

   public static volatile ClientArchiveHolder archiveHolder;
   public static volatile boolean connected;

   /** Session token handed to the local launcher UI; never transmitted. */
   public volatile byte[] sessionToken = new byte[0];
   public volatile boolean handshakeCompleted;
   /** Kept for binary compatibility with the local launcher controller. */
   public volatile byte[] remoteClassResponseBytes;

   private volatile boolean autoRelease;
   private boolean added;
   private boolean nativesReady;
   private final ConcurrentLinkedQueue<LauncherPacket> outboundPacketQueue = new ConcurrentLinkedQueue<>();
   private final PacketCipherEncoder encoder;
   private final PacketCipherDecoder decoder;
   private final PipelineStageGuard pipelineStageGuard;

   public LauncherClientHandler(PacketCipherEncoder encoder, PacketCipherDecoder decoder, PipelineStageGuard guard) {
      this.encoder = encoder;
      this.decoder = decoder;
      this.pipelineStageGuard = guard;
      instance = this;
   }

   public static LauncherClientHandler getInstance() {
      LauncherClientHandler local = instance;
      if (local == null) {
         synchronized (LauncherClientHandler.class) {
            if (instance == null) {
               instance = new LauncherClientHandler(null, null, null);
            }

            local = instance;
         }
      }

      return local;
   }

   public boolean isAutoRelease() {
      return this.autoRelease;
   }

   public void setAutoRelease(boolean autoRelease) {
      this.autoRelease = autoRelease;
   }

   /** Queues locally only: the transport no longer exists. */
   public void sendPacket(LauncherPacket packet) {
      if (packet != null) {
         this.outboundPacketQueue.offer(packet);
      }
   }

   public void flushOutboundQueue() {
      this.outboundPacketQueue.clear();
   }

   public static void flushQueuedPacketsIfReady() {
      LauncherClientHandler local = instance;
      if (local != null) {
         local.flushOutboundQueue();
      }
   }

   public int getQueuedPacketCount() {
      return this.outboundPacketQueue.size();
   }

   public boolean isConnected() {
      return connected;
   }

   public boolean isHandshakeCompleted() {
      return this.handshakeCompleted;
   }

   public void handleIncomingPacket(long session, ChannelHandlerContext ctx, LauncherPacket packet) {
      // Inbound launcher packets are ignored: there is no remote controller anymore.
   }

   @Override
   protected void channelRead0(ChannelHandlerContext ctx, LauncherPacket packet) {
      this.handleIncomingPacket(0L, ctx, packet);
   }

   @Override
   public void channelInactive(ChannelHandlerContext ctx) {
      connected = false;
      ctx.close();
   }

   @Override
   public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
      ctx.close();
   }

   public static String formatDecimal(double value, int decimals) {
      return String.format(Locale.ROOT, "%." + decimals + "f", value);
   }
}
