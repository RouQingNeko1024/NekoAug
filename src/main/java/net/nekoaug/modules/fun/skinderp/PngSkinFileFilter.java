package net.nekoaug.modules.fun.skinderp;

import java.io.File;
import javax.swing.filechooser.FileFilter;
import net.nekoaug.modules.fun.SkinDerp;
import net.nekoaug.modules.fun.Spammer;

public class PngSkinFileFilter extends FileFilter {
   public final SkinDerp skinDerp;

   public PngSkinFileFilter(SkinDerp skinDerp2) {
      this.skinDerp = skinDerp2;
   }

   @Override
   public boolean accept(File file) {
      return file.isDirectory() || file.getName().toLowerCase().endsWith(".png");
   }

   @Override
   public String getDescription() {
      return "PNG Skin Files (*.png)";
   }
}
