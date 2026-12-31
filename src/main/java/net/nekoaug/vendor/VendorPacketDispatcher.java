package net.nekoaug.vendor;

import net.nekoaug.utils.TuplePair;
import java.util.concurrent.ConcurrentHashMap;
import net.nekoaug.vendor.packet.PlayerPresenceClearPacket;
import net.nekoaug.vendor.packet.IrcChatTogglePacket;
import net.nekoaug.vendor.packet.PlayerPresenceUpdatePacket;
import net.nekoaug.vendor.packet.FriendRemoveC2SPacket;
import net.nekoaug.vendor.packet.FriendAcceptPacket;
import net.nekoaug.vendor.packet.IrcChatSendPacket;
import net.nekoaug.vendor.packet.IrcVisibilityUpdatePacket;
import net.nekoaug.vendor.packet.ServerCommandPacket;
import net.nekoaug.vendor.packet.FriendRequestPacket;
import net.nekoaug.vendor.packet.TelemetryLogPacket;

public class VendorPacketDispatcher {
   private static int nextAckId = 0;
   private static boolean dispatcherFlag = false;
   public static final ConcurrentHashMap pendingAckPackets = new ConcurrentHashMap();

   public static synchronized void sendFriendAccept(String str) {
      int n = 0;
      FriendAcceptPacket packet = null;
      byte b = 2;

      while (4 < b) {
         if (b >= 6) {
            if (b <= 6) {
               return;
            }

            if (b <= 7) {
               return;
            }

            NekoAugServerHandler.getActiveHandler().sendPacket(packet);
         } else if (VendorSessionTicker.sessionToken.length >= 32) {
            while (true) {
               while (b < 1) {
                  packet = new FriendAcceptPacket(VendorSessionTicker.sessionToken, str, n);
               }

               if (b <= 1) {
                  if (!NekoAugServerHandler.isConnectedAndReady()) {
                     ;
                  }
                  break;
               }

               if (b <= 2) {
                  n = nextAckId();
               } else {
                  pendingAckPackets.put(n, new TuplePair(System.currentTimeMillis(), packet));
               }
            }
         }
      }
   }

   public static void sendIrcMessage(String str) {
      byte b = 4;

      while (true) {
         while (2 >= b) {
            NekoAugServerHandler.getActiveHandler().sendPacket(new IrcChatSendPacket(VendorSessionTicker.sessionToken, str, ""));
         }

         if (3 < b) {
            return;
         }

         if (VendorSessionTicker.sessionToken.length < 32) {
            break;
         }

         if (!NekoAugServerHandler.isConnectedAndReady()) {
            break;
         }
      }
   }

   public static synchronized void sendPresenceClear() {
      int n = 0;
      PlayerPresenceClearPacket packet = null;
      byte b = 1;

      while (true) {
         if (1 <= b) {
            if (1 < b) {
               if (b <= 2) {
                  pendingAckPackets.put(n, new TuplePair(System.currentTimeMillis(), packet));
               } else {
                  packet = new PlayerPresenceClearPacket(VendorSessionTicker.sessionToken, n);
               }
               continue;
            }

            if (!NekoAugServerHandler.isConnectedAndReady()) {
               ;
            }
         } else if (VendorSessionTicker.sessionToken.length < 32) {
            ;
         }

         while (4 < b) {
            if (b < 6) {
               return;
            }

            if (6 < b) {
               if (b <= 7) {
                  return;
               }

               return;
            }

            NekoAugServerHandler.getActiveHandler().sendPacket(packet);
         }

         n = nextAckId();
      }
   }

   public static void sendIrcWhisper(String str, String str2) {
      byte b = 0;

      do {
         if (0 >= b) {
            if (!NekoAugServerHandler.isConnectedAndReady()) {
               ;
            }
            break;
         }
      } while (((byte[])VendorSessionTicker.sessionToken).length >= 32);

      while (2 >= b) {
         NekoAugServerHandler.getActiveHandler().sendPacket(new IrcChatSendPacket(VendorSessionTicker.sessionToken, str2, str));
      }

      if (b > 3) {
         ;
      }
   }

   public static synchronized void sendIrcVisibilityUpdate(boolean flag, int n) {
      int n2 = 0;
      IrcVisibilityUpdatePacket packet = null;
      byte b = 7;
      long l = 0L;
      l = 4173819457830755296L;

      while (true) {
         if (4 >= b) {
            if (VendorSessionTicker.sessionToken.length < 32) {
               l = (l ^ -6029582713415680444L) + 3023950089126803639L;
               break;
            }

            l = (l ^ -7885373173390083170L) - 5349307468624796334L;
         } else if (6 <= b) {
            if (b <= 6) {
               if (NekoAugServerHandler.isConnectedAndReady()) {
                  l = (l ^ -373216561181985510L) + -2596392656960736819L;
               } else {
                  l = l - -8299418197814342478L ^ -2684520239104215406L;
               }
               break;
            }

            if (b <= 7) {
               pendingAckPackets.put(n2, new TuplePair(System.currentTimeMillis(), packet));
               l = (l ^ -3144386594109497686L) - 7891668131580063748L;
            } else {
               n2 = nextAckId();
               l = (l ^ -3105124343337052923L) - -3259992693611806458L;
            }
         } else {
            packet = new IrcVisibilityUpdatePacket(VendorSessionTicker.sessionToken, flag, n, n2);
            l = l + -4985758251368503541L ^ 6220015269361315213L;
         }
      }

      while (1 <= b) {
         if (b <= 1) {
            return;
         }

         if (b > 2) {
            return;
         }

         NekoAugServerHandler.getActiveHandler().sendPacket(packet);
         l = l + -6049759494623358567L ^ -8533797956038573432L;
      }
   }

   public static void sendServerCommand(String str, String str2, String str3) {
   }

   public static synchronized void sendFriendRequest(String str) {
      int n = 0;
      FriendRequestPacket packet = null;
      byte b = 3;

      while (true) {
         if (4 >= b) {
            if (VendorSessionTicker.sessionToken.length >= 32) {
               continue;
            }
         } else {
            if (6 > b) {
               return;
            }

            if (6 >= b) {
               n = nextAckId();
               continue;
            }

            if (7 >= b) {
               packet = new FriendRequestPacket(VendorSessionTicker.sessionToken, str, n);
            } else if (NekoAugServerHandler.isConnectedAndReady()) {
            }
         }

         if (b < 1) {
            return;
         }

         if (1 >= b) {
            return;
         }

         if (b <= 2) {
            pendingAckPackets.put(n, new TuplePair(System.currentTimeMillis(), packet));
         } else {
            NekoAugServerHandler.getActiveHandler().sendPacket(packet);
         }
      }
   }

   public static synchronized void sendIrcEnable() {
      byte b = 1;

      outerLoop:
      while (true) {
         if (0 >= b) {
            if (VendorSessionTicker.sessionToken.length >= 32) {
               ;
            }
         } else {
            NekoAugServerHandler.getActiveHandler().sendPacket(new IrcChatTogglePacket(VendorSessionTicker.sessionToken, true));
         }

         while (2 < b) {
            if (b <= 3) {
               return;
            }

            if (NekoAugServerHandler.isConnectedAndReady()) {
               continue outerLoop;
            }
         }

         return;
      }
   }

   public static synchronized void sendFriendRemove(String str) {
      int n = 0;
      Object obj = null;
      byte b = 1;
      long l = 0L;
      l = 298039362505713086L;

      while (true) {
         while (4 < b) {
            if (b < 6) {
               return;
            }

            if (b > 6) {
               if (b <= 7) {
                  return;
               }

               return;
            }

            obj = new FriendRemoveC2SPacket(VendorSessionTicker.sessionToken, str, n);
            l = (l ^ -4987978970986876230L) - 4153348299538267298L;
            pendingAckPackets.put(n, new TuplePair(System.currentTimeMillis(), (FriendRemoveC2SPacket)obj));
            l = (l ^ 5233668941387324278L) + 1412335866377477451L;
            if (NekoAugServerHandler.isConnectedAndReady()) {
               l = l + -33699786205082705L ^ 2273859395011844257L;
               NekoAugServerHandler.getActiveHandler().sendPacket((FriendRemoveC2SPacket)obj);
               l = l + 40913739074716577L ^ -7280564067895542136L;
            } else {
               l = (l ^ -1498820367456127309L) + -2476515143691231501L;
            }
         }

         if (VendorSessionTicker.sessionToken.length >= 32) {
            l = (l ^ -6804283934864063892L) + 3794228376433918381L;
            n = nextAckId();
            l = l - 6678292230394626022L ^ 6373587695906873340L;
         } else {
            l = (l ^ -8486347268308172312L) + 8143311822621017571L;
         }
      }
   }

   public static synchronized void sendIrcDisable() {
      byte b = 3;

      while (true) {
         if (2 >= b) {
            return;
         }

         if (3 >= b) {
            if (!NekoAugServerHandler.isConnectedAndReady()) {
               break;
            }

            NekoAugServerHandler.getActiveHandler().sendPacket(new IrcChatTogglePacket(VendorSessionTicker.sessionToken, false));
         } else if (VendorSessionTicker.sessionToken.length < 32) {
            break;
         }
      }
   }

   public static synchronized boolean sendTelemetryLog(String str, int n) {
      return true;
   }

   private static synchronized int nextAckId() {
      return nextAckId++;
   }

   public static synchronized void sendPresenceUpdate(String str, String str2, String str3, int n, boolean flag) {
   }

}
