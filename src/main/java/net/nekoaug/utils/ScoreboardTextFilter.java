package net.nekoaug.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.nekoaug.ClientManagers;
import net.nekoaug.modules.render.Scoreboard;

/**
 * 积分榜文本替换：FakeIP（伪造服务器地址/关键词）与 FakeTime（伪造日期）。
 * 设置项实时从 Scoreboard 模块读取，不缓存，避免配置改了不生效。
 */
public final class ScoreboardTextFilter {
   public static final Pattern SERVER_PATTERN = Pattern.compile(
      "\\b(?:[a-zA-Z0-9](?:[a-zA-Z0-9\\-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,63}\\b|欧|OMG|onmygod|@|工作室|KKC|Domcer|network|kkc|weipu|布吉岛|像素未来|国际版|庭",
      Pattern.CASE_INSENSITIVE);

   public static final Pattern DATE_PATTERN = Pattern.compile(
      "(?<![0-9])(?:\\d{4}[-/.年])?\\d{1,2}[-/.月]\\d{1,2}日?(?:[-/.年]\\d{2,4}年?)?(?![0-9])");

   private ScoreboardTextFilter() {
   }

   public static String filter(String text) {
      if (text == null) {
         return null;
      }
      return filterTime(filterIp(text));
   }

   public static String filterIp(String text) {
      if (text == null) {
         return null;
      }
      Scoreboard module = module();
      if (module == null || !module.fakeIp.getValue()) {
         return text;
      }
      String replacement = replacementFor(module.fakeIpMode.getSelectedValue(), module.fakeIpColor.getSelectedValue());
      try {
         return SERVER_PATTERN.matcher(text).replaceAll(Matcher.quoteReplacement(replacement));
      } catch (Throwable throwable) {
         return text;
      }
   }

   public static String filterTime(String text) {
      if (text == null) {
         return null;
      }
      Scoreboard module = module();
      if (module == null || !module.fakeTime.getValue()) {
         return text;
      }
      String formatted = formatDate(module);
      try {
         return DATE_PATTERN.matcher(text).replaceAll(Matcher.quoteReplacement(formatted));
      } catch (Throwable throwable) {
         return text;
      }
   }

   public static String formatDate(Scoreboard module) {
      int month = (int)module.fakeMonth.getValue();
      int day = (int)module.fakeDay.getValue();
      int year = (int)module.fakeYear.getValue();
      String format = module.fakeTimeFormat.getSelectedValue();
      if ("Y/M/D".equals(format)) {
         return year + "/" + month + "/" + day;
      }
      if ("M月D日".equals(format)) {
         return month + "月" + day + "日";
      }
      if ("D/M/Y".equals(format)) {
         return day + "/" + month + "/" + year;
      }
      if ("Y-M-D".equals(format)) {
         return year + "-" + month + "-" + day;
      }
      if ("M-D".equals(format)) {
         return month + "-" + day;
      }
      return month + "/" + day + "/" + year;
   }

   public static String replacementFor(String mode, String colorCode) {
      String color = colorCode == null ? "" : colorCode;
      if (mode == null || "none".equalsIgnoreCase(mode)) {
         return "";
      }
      if ("client".equalsIgnoreCase(mode)) {
         return color + "NekoAug";
      }
      if ("website".equalsIgnoreCase(mode)) {
         return color + "nekoaug.top";
      }
      if ("qwq".equalsIgnoreCase(mode)) {
         return color + "§b猫娘客户端";
      }
      if ("cat".equalsIgnoreCase(mode)) {
         return color + "§b柔情猫娘";
      }
      if ("styles".equalsIgnoreCase(mode)) {
         return color + "§bstyle.wtf";
      }
      if ("flux".equalsIgnoreCase(mode)) {
         return color + "§bflux.today";
      }
      if ("fdp".equalsIgnoreCase(mode)) {
         return color + "§7[§b§lFDPClient§r§7]";
      }
      if ("hyp".equalsIgnoreCase(mode)) {
         return "§ewww.hypixel.net";
      }
      if ("senrenbanka".equalsIgnoreCase(mode)) {
         return color + "§d§lSenrenbanka.wtf";
      }
      return "";
   }

   private static Scoreboard module() {
      try {
         if (ClientManagers.moduleManager == null) {
            return null;
         }
         return ClientManagers.moduleManager.scoreboard;
      } catch (Throwable throwable) {
         return null;
      }
   }
}
