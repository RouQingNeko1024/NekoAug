package net.nekoaug.utils.file;

import net.nekoaug.NekoAug;
import java.util.Locale;
import net.nekoaug.utils.interfaces.MC;

public class ClientPaths implements MC {
   public static final String CLIENT_DIR;

   static {
      CLIENT_DIR = ClientFileUtil.WORKING_DIR + NekoAug.getInstance().getName().toLowerCase(Locale.ROOT);
   }

   public static void init() {
   }
}
