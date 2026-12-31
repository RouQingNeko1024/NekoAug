package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.RenderListener;
import net.nekoaug.settings.BlurShadowSettings;
import net.nekoaug.ClientManagers;
import net.nekoaug.render.RenderUtil;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.StringValue;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;

public class Scoreboard extends Module implements RenderListener {
   public final BooleanValue remove;
   public final BooleanValue stick;
   public final BooleanValue transparent;
   public final BooleanValue fontShadow;
   public final BooleanValue rounded;
   public final DoubleValue roundFactor;
   public final DoubleValue positionX;
   public final DoubleValue positionY;
   public final DoubleValue scale;
   public final BlurShadowSettings blurShadowSettings;
   public final BooleanValue fakeIp;
   public final StringValue fakeIpMode;
   public final StringValue fakeIpColor;
   public final BooleanValue fakeTime;
   public final DoubleValue fakeMonth;
   public final DoubleValue fakeDay;
   public final DoubleValue fakeYear;
   public final StringValue fakeTimeFormat;

   public Scoreboard() {
       super("Scoreboard", "Spielstandanzeige", new Color(34, 162, 162), Categorys.RENDER);
      this.remove = new BooleanValue(this, "Remove", false);
      this.stick = (BooleanValue)new BooleanValue(this, "Stick", false).withVisibility(() -> this.isStickVisible());
      this.transparent = (BooleanValue)new BooleanValue(this, "Transparent", false).withVisibility(() -> this.isTransparentVisible());
      this.fontShadow = (BooleanValue)new BooleanValue(this, "FontShadow", false).withVisibility(() -> this.isFontShadowVisible());
      this.rounded = (BooleanValue)new BooleanValue(this, "Rounded", false).withVisibility(() -> this.isRoundedVisible());
      this.roundFactor = new DoubleValue(this, "RoundFactor", 3.0, 0.0, 8.0, 1).visibleWhen(() -> this.isRoundFactorVisible());
      this.positionX = new DoubleValue(this, "PositionX", 100.0, 0.0, 100.0, 1).visibleWhen(() -> this.isPositionXVisible());
      DoubleValue stringValue3 = new DoubleValue(this, "PositionY", 60.0, 0.0, 100.0, 1);
      SettingVisibilityCondition condition7 = () -> {
         return !this.remove.getValue() && !this.stick.getValue();
      };
      this.positionY = stringValue3.visibleWhen(condition7);
      this.scale = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 2).visibleWhen(() -> this.isScaleVisible());
      this.blurShadowSettings = (BlurShadowSettings)new BlurShadowSettings(this).withCustomShadowColor(Color.black).withVisibility(() -> this.isBlurShadowVisible());
      this.fakeIp = new BooleanValue(this, "FakeIP", false);
      this.fakeIpMode = (StringValue)new StringValue(this, "FakeIPMode", "client", new String[]{"none", "client", "website", "qwq", "cat", "styles", "flux", "fdp", "hyp", "senrenbanka"}).withVisibility(() -> this.fakeIp.getValue());
      this.fakeIpColor = (StringValue)new StringValue(this, "FakeIPColor", "§b", new String[]{"§b", "§a", "§e", "§d", "§c", "§f", "§7"}).withVisibility(() -> this.fakeIp.getValue());
      this.fakeTime = new BooleanValue(this, "FakeTime", false);
      this.fakeMonth = new DoubleValue(this, "FakeMonth", 7.0, 1.0, 12.0, 0).visibleWhen(() -> this.fakeTime.getValue());
      this.fakeDay = new DoubleValue(this, "FakeDay", 1.0, 1.0, 31.0, 0).visibleWhen(() -> this.fakeTime.getValue());
      this.fakeYear = new DoubleValue(this, "FakeYear", 2026.0, 1970.0, 2100.0, 0).visibleWhen(() -> this.fakeTime.getValue());
      this.fakeTimeFormat = (StringValue)new StringValue(this, "FakeTimeFormat", "M/D/Y", new String[]{"M/D/Y", "Y/M/D", "M月D日", "D/M/Y", "Y-M-D", "M-D"}).withVisibility(() -> this.fakeTime.getValue());
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)32);
   }

   @Override
   public void onRender(float f, ScaledResolution sr) {
      this.debugScoreboardInjection();
      if (!this.remove.getValue() && !ClientManagers.moduleManager.antiStrike.shouldHideScoreboard()) {
         GlStateManager.pushMatrix();
         ScaledResolution sr2 = new ScaledResolution(mc);
         GlStateManager.scale(1.0F / (float)sr2.getScaleFactor(), 1.0F / (float)sr2.getScaleFactor(), 1.0F);
         GlStateManager.scale(this.scale.getValue(), this.scale.getValue(), 1.0);
         GlStateManager.enableAlpha();
         GlStateManager.alphaFunc(516, 0.0F);
         ScaledResolution sr3 = new ScaledResolution(
            (double)mc.displayWidth * (1.0 / this.scale.getValue()), (double)mc.displayHeight * (1.0 / this.scale.getValue()), (int)this.scale.getValue()
         );
         net.minecraft.scoreboard.Scoreboard scoreboard = mc.theWorld.getScoreboard();
         if (scoreboard != null) {
            ScoreObjective scoreObjective = null;
            ScorePlayerTeam playersTeam = scoreboard.getPlayersTeam(mc.thePlayer.getName());
            if (playersTeam != null) {
               int colorIndex = playersTeam.getChatFormat().getColorIndex();
               if (colorIndex >= 0) {
                  scoreObjective = scoreboard.getObjectiveInDisplaySlot(3 + colorIndex);
               }
            }

            ScoreObjective scoreObjective2 = scoreObjective != null ? scoreObjective : scoreboard.getObjectiveInDisplaySlot(1);
            if (scoreObjective2 != null) {
               mc.ingameGUI.renderScoreboard(scoreObjective2, sr3, this.transparent.getValue(), this.fontShadow.getValue());
            }
         }

         GlStateManager.popMatrix();
         RenderUtil.resetGlColorState();
      }
   }

   private boolean debugScoreboardInjected = false;

   private void debugScoreboardInjection() {
      if (this.debugScoreboardInjected || !Boolean.getBoolean("nekoaug.debug.scoreboard")) {
         return;
      }
      if (mc == null || mc.theWorld == null) {
         return;
      }
      try {
         this.fakeIp.setValue(true);
         this.fakeTime.setValue(true);
         net.minecraft.scoreboard.Scoreboard scoreboard = mc.theWorld.getScoreboard();
         net.minecraft.scoreboard.ScoreObjective objective = scoreboard.getObjective("nekoaug_test");
         if (objective == null) {
            objective = scoreboard.addScoreObjective("nekoaug_test",
               net.minecraft.scoreboard.IScoreObjectiveCriteria.DUMMY);
         }
         objective.setDisplayName("\u00a7bwww.example-server.com \u00a7f\u6b27");
         scoreboard.setObjectiveInDisplaySlot(1, objective);

         String[] names = new String[]{"5\u670817\u65e5", "2023.05.17", "\u666e\u901a\u884c"};
         String[] owners = new String[]{"line_a", "line_b", "line_c"};
         for (int i = 0; i < names.length; i++) {
            net.minecraft.scoreboard.Score score =
               scoreboard.getValueFromObjective(owners[i], objective);
            score.setScorePoints(30 - i * 10);
            net.minecraft.scoreboard.ScorePlayerTeam team = scoreboard.getTeam("nkb" + i);
            if (team == null) {
               team = scoreboard.createTeam("nkb" + i);
            }
            team.setTeamName("nkb" + i);
            scoreboard.addPlayerToTeam(owners[i], "nkb" + i);
            team.setNamePrefix(names[i] + " ");
         }
         this.debugScoreboardInjected = true;
         System.out.println("[Scoreboard] debug board injected: " + names[0] + " / " + names[1]);
      } catch (Throwable throwable) {
         this.debugScoreboardInjected = true;
         System.out.println("[Scoreboard] debug board failed: " + throwable);
      }
   }

   private boolean isBlurShadowVisible() {
      return !this.remove.getValue();
   }

   private boolean isScaleVisible() {
      return !this.remove.getValue();
   }

   private boolean isPositionXVisible() {
      return !this.remove.getValue();
   }

   private boolean isRoundFactorVisible() {
      return !this.remove.getValue() && this.rounded.getValue();
   }

   private boolean isRoundedVisible() {
      return !this.remove.getValue();
   }

   private boolean isFontShadowVisible() {
      return !this.remove.getValue();
   }

   private boolean isTransparentVisible() {
      return !this.remove.getValue();
   }

   private boolean isStickVisible() {
      return !this.remove.getValue();
   }

}
