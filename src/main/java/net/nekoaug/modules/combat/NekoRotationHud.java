package net.nekoaug.modules.combat;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.nekoaug.settings.*;
import org.lwjgl.opengl.GL11;

/** Read-only scope for the rotation selected by the module. */
final class NekoRotationHud {
   private final BooleanValue enabled, metrics;
   private final DoubleValue x, y, history, span, width;
   private final ColorSetting color;
   private final Trace trace = new Trace();
   private Object target;
   private String angles = "", rates = "";

   NekoRotationHud(KillAura module, SettingGroup parent) {
      SettingGroup panel = new SettingGroup(module, "Rotation HUD", parent);
      enabled = new BooleanValue(module, "ShowRotationHUD", true, panel);
      metrics = new BooleanValue(module, "ShowMetrics", true, panel);
      x = new DoubleValue(module, "PanelX", 3, 0, 100, 0, panel);
      y = new DoubleValue(module, "PanelY", 38, 0, 100, 0, panel);
      history = new DoubleValue(module, "HistoryTicks", 40, 5, 100, 0, panel);
      span = new DoubleValue(module, "AngleSpan", 90, 10, 360, 0, panel);
      width = new DoubleValue(module, "TrailWidth", 2, 1, 4, 1, panel);
      color = new ColorSetting(module, "TrailColor", new Color(94, 231, 206), panel);
      for (Object setting : panel.getChildren()) ((Setting)setting).markVisualOnly();
   }

   void reset() {
      target = null;
      trace.count = 0;
   }

   void draw(Minecraft mc, ScaledResolution sr, Object next, float yaw, float pitch) {
      if (!enabled.getValue() || mc.gameSettings.hideGUI || !Float.isFinite(yaw) || !Float.isFinite(pitch)) {
         reset();
         return;
      }
      if (next != target) {
         reset();
         target = next;
      }
      if (target != null && trace.add(mc.thePlayer.ticksExisted, yaw, pitch)) {
         angles = "Yaw " + Math.round(yaw % 360) + "°   Pitch " + Math.round(pitch) + "°";
         rates = Math.round(trace.speed) + "°/s    " + Math.round(trace.acceleration) + "°/s²";
      }
      int w = 160, h = metrics.getValue() ? 104 : 80;
      int left = (int)(Math.max(0, sr.getScaledWidth() - w) * x.getValue() / 100);
      int top = (int)(Math.max(0, sr.getScaledHeight() - h) * y.getValue() / 100);
      int cx = left + w / 2, cy = top + 46;
      int rgb = color.getColorInt((byte)0);
      Gui.drawRect(left, top, left + w, top + h, 0xC0111724);
      Gui.drawRect(left, top, left + w, top + 1, rgb);
      Gui.drawRect(left + 6, cy, left + w - 6, cy + 1, 0x404D7590);
      Gui.drawRect(cx, top + 17, cx + 1, top + 76, 0x404D7590);
      mc.fontRendererObj.drawStringWithShadow("NekoSimulateHumans", left + 6, top + 5, rgb);
      if (target == null) {
         mc.fontRendererObj.drawStringWithShadow("IDLE", left + 130, top + 5, 0xFFABB8CC);
      } else {
         int n = Math.min(trace.count, (int)history.getValue());
         float scale = 146f / (float)span.getValue();
         GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LINE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
         try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glLineWidth((float)width.getValue());
            GL11.glBegin(GL11.GL_LINE_STRIP);
            for (int age = n - 1; age >= 0; age--) {
               int i = (trace.head - age + Trace.SIZE) % Trace.SIZE;
               float dx = (trace.horizontal[i] - trace.horizontal[trace.head]) * scale;
               float dy = (trace.vertical[i] - trace.vertical[trace.head]) * scale;
               GL11.glColor4ub((byte)(rgb >>> 16), (byte)(rgb >>> 8), (byte)rgb, (byte)((rgb >>> 24) * (n - age) / n));
               GL11.glVertex2f(cx + Math.max(-73, Math.min(73, dx)), cy + Math.max(-28, Math.min(28, dy)));
            }
            GL11.glEnd();
         } finally {
            GL11.glPopAttrib();
         }
         Gui.drawRect(cx - 2, cy - 2, cx + 3, cy + 3, 0xFFFFFFFF);
      }
      if (metrics.getValue()) {
         mc.fontRendererObj.drawStringWithShadow(target == null ? "Waiting for target" : angles, left + 6, top + 80, 0xFFF2F6FC);
         if (target != null) mc.fontRendererObj.drawStringWithShadow(rates, left + 6, top + 92, 0xFFB9C9DF);
      }
      GlStateManager.color(1, 1, 1, 1);
   }

   static final class Trace {
      static final int SIZE = 100;
      final float[] horizontal = new float[SIZE], vertical = new float[SIZE];
      int head, count, tick;
      float lastYaw, speed, acceleration;

      boolean add(int now, float yaw, float pitch) {
         int elapsed = now - tick;
         if (count > 0 && elapsed == 0) return false;
         if (elapsed < 0 || elapsed > 5) count = 0;
         int prev = head;
         head = (head + 1) % SIZE;
         if (count == 0) {
            horizontal[head] = speed = acceleration = 0;
         } else {
            float dx = (yaw - lastYaw) % 360f;
            if (dx >= 180) dx -= 360;
            if (dx < -180) dx += 360;
            horizontal[head] = horizontal[prev] + dx;
            float next = (float)Math.hypot(dx, pitch - vertical[prev]) * 20f / elapsed;
            acceleration = count > 1 ? (next - speed) * 20f / elapsed : 0;
            speed = next;
         }
         lastYaw = yaw;
         vertical[head] = pitch;
         tick = now;
         count = Math.min(SIZE, count + 1);
         return true;
      }
   }
}
