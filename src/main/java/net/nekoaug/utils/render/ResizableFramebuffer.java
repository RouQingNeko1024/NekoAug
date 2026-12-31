package net.nekoaug.utils.render;

import net.nekoaug.events.EventManager;
import net.nekoaug.events.listeners.WindowResizeListener;
import net.minecraft.client.shader.Framebuffer;

public class ResizableFramebuffer extends Framebuffer implements WindowResizeListener {
   private final int divisor;
   private int persistentFilter;

   @Override
   public void onWindowResize2(int n, int n2) {
      this.resizeFramebuffer(Math.max(1, n / this.divisor), Math.max(1, n2 / this.divisor));
   }

   @Override
   public void createFramebuffer(int n, int n2) {
      super.createFramebuffer(n, n2);
      if (this.persistentFilter > 0) {
         this.setFramebufferFilter(this.persistentFilter);
      }
   }

   public void setFilterPersistent(int n) {
      this.persistentFilter = n;
      this.setFramebufferFilter(n);
   }

   public ResizableFramebuffer(int n, int n2, boolean flag) {
      this(n, n2, flag, 1);
   }

   public ResizableFramebuffer(int n, int n2, boolean flag, int divisor) {
      super(Math.max(1, n / divisor), Math.max(1, n2 / divisor), flag);
      this.divisor = divisor;
      EventManager.getEventBus().subscribe(47, (WindowResizeListener)this::onWindowResize2);
   }
}
