package net.nekoaug.commands;

import net.nekoaug.NekoAug;
import net.nekoaug.commands.impl.AlertCommand;
import net.nekoaug.commands.impl.AquaCommand;
import net.nekoaug.commands.impl.ArrayListSuffixCommand;
import net.nekoaug.commands.impl.AutoRegisterCommand;
import net.nekoaug.commands.impl.BindCommand;
import net.nekoaug.commands.impl.BindsCommand;
import net.nekoaug.commands.impl.ClickerCommand;
import net.nekoaug.commands.impl.ClientSpooferCommand;
import net.nekoaug.commands.impl.CrashCommand;
import net.nekoaug.commands.impl.CustomNameCommand;
import net.nekoaug.commands.impl.DeathMessageCommand;
import net.nekoaug.commands.impl.FriendCommand;
import net.nekoaug.commands.impl.FuckerCommand;
import net.nekoaug.commands.impl.GcCommand;
import net.nekoaug.commands.impl.HClipCommand;
import net.nekoaug.commands.impl.HelpCommand;
import net.nekoaug.commands.impl.IgnCommand;
import net.nekoaug.commands.impl.IrcCommand;
import net.nekoaug.commands.impl.KillMessageCommand;
import net.nekoaug.commands.impl.MotionModifierCommand;
import net.nekoaug.commands.impl.MsgCommand;
import net.nekoaug.commands.impl.PanicCommand;
import net.nekoaug.commands.impl.PathFinderCommand;
import net.nekoaug.commands.impl.ReplyCommand;
import net.nekoaug.commands.impl.ResetBindsCommand;
import net.nekoaug.commands.impl.ServerIrcCommand;
import net.nekoaug.commands.impl.SpammerCommand;
import net.nekoaug.commands.impl.ToggleCommand;
import net.nekoaug.commands.impl.VClipCommand;
import net.nekoaug.config.ConfigManager;
import net.nekoaug.events.EventChat;
import net.nekoaug.events.EventManager;
import net.nekoaug.events.listeners.ChatListener;
import java.util.ArrayList;
import java.util.List;

public class CommandManager implements ChatListener {
   public final AlertCommand alertCommand;
   private List commands;
   public final AquaCommand aquaCommand;
   public final MsgCommand msgCommand;
   public final ReplyCommand replyCommand;
   public final IrcCommand ircCommand;

   public CommandManager() {
       super();
      this.commands = new ArrayList();
      EventManager.getEventBus().subscribe(5, this);
      this.commands.add(new BindCommand());
      this.commands.add(new BindsCommand());
      this.commands.add(new HelpCommand());
      this.commands.add(new ViaCommand("via"));
      this.commands.add(new ViaCommand("version"));
      this.commands.add(new ViaCommand("protocol"));
      this.commands.add(new IgnCommand());
      this.commands.add(new ToggleCommand());
      this.commands.add(new FuckerCommand());
      this.commands.add(new ClickerCommand());
      this.commands.add(new ArrayListSuffixCommand());
      this.commands.add(new KillMessageCommand());
      this.commands.add(new CustomNameCommand());
      this.commands.add(new FriendCommand());
      this.commands.add(new VClipCommand());
      this.commands.add(new HClipCommand());
      this.commands.add(new PathFinderCommand());
      this.commands.add(new ClientSpooferCommand());
      this.commands.add(new SpammerCommand());
      this.commands.add(new MotionModifierCommand());
      this.commands.add(new AutoRegisterCommand());
      this.commands.add(new GcCommand());
      this.commands.add(this.aquaCommand = new AquaCommand());
      this.commands.add(this.ircCommand = new IrcCommand());
      this.commands.add(this.msgCommand = new MsgCommand());
      this.commands.add(this.replyCommand = new ReplyCommand());
      this.commands.add(new CrashCommand());
      this.commands.add(new ServerIrcCommand());
      this.commands.add(new DeathMessageCommand());
      this.commands.add(this.alertCommand = new AlertCommand());
      this.commands.add(new PanicCommand());
      this.commands.add(new ResetBindsCommand());
      NekoAug.getInstance().getClass();
   }

   public void setCommands(List list) {
      this.commands = list;
   }

   public void onChat(EventChat event) {
      String message = event.getMessage();

      for (Command command : (Iterable<Command>)(this.getCommands())) {
         String[] strings = message.split(" ");
         if (strings.length > 0 && strings[0].equalsIgnoreCase(command.getCommand())) {
            command.commandAction(strings, message);
            event.cancel();
            NekoAug.getInstance().getConfigManager().snapshotAll();
         }
      }

      if (message.startsWith(NekoAug.getInstance().getModuleManager().NekoAugServer.commandPrefixes.getSelectedValue()) && message.length() > 1) {
         event.cancel();
      }
   }

   public List getCommands() {
      return this.commands;
   }
}
