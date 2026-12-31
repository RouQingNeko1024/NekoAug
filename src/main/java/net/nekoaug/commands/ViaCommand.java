package net.nekoaug.commands;

import java.util.Locale;
import java.util.StringJoiner;
import net.airplus.via.ViaDiagCommand;
import net.airplus.via.ViaHooks;
import net.airplus.via.ViaSettings;
import net.airplus.via.ViaUi;

/** Changes the next connection, never the running play session. */
public class ViaCommand extends Command {
    public ViaCommand(String name) { super(name); }

    @Override public void helpMessage() {
        sendChat(getCommand() + " auto | native | <版本> | list | override <地址> <版本|off> | clear <地址> | diag [地址] [端口] | debug on|off");
    }

    @Override public void commandAction(String[] unused, String message) {
        String[] args = message.trim().split("\\s+", 4);
        if (args.length == 1) {
            String status = ViaUi.status();
            String current = ViaHooks.debugLine();
            sendChat("全局版本：" + ViaUi.globalLabel() + (status == null ? "" : " · " + status));
            sendChat("当前连接：" + (current == null ? "1.8 原生" : current));
            helpMessage();
            return;
        }
        String address = null;
        String value = message.trim().split("\\s+", 2)[1];
        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "list":
                if (ViaUi.versionCount() == 0) { sendChat("暂无可选版本"); return; }
                ViaUi.versionGroups().forEach((group, entries) -> {
                    StringJoiner names = new StringJoiner(", ");
                    for (ViaUi.Choice entry : entries) names.add(entry.label);
                    sendChat(group + "：" + names);
                });
                return;
            case "diag":
                Integer port = null;
                if (args.length == 4) {
                    try {
                        port = Integer.valueOf(args[3]);
                        if (port < 1 || port > 65535) throw new NumberFormatException();
                    } catch (NumberFormatException badPort) { sendChat("端口范围为 1–65535"); return; }
                }
                ViaDiagCommand.run(args.length > 2 ? args[2] : null, port);
                return;
            case "debug":
                if (args.length != 3 || !args[2].matches("(?i)on|off")) { helpMessage(); return; }
                ViaDiagCommand.debug("on".equalsIgnoreCase(args[2]));
                return;
            case "clear": case "unset":
                if (args.length != 3) { helpMessage(); return; }
                address = args[2];
                value = "off";
                break;
            case "override":
                if (args.length != 4) { helpMessage(); return; }
                address = args[2];
                value = args[3];
                break;
        }
        String choice;
        if (address != null && value.matches("(?i)off|clear")) choice = null;
        else if (value.equalsIgnoreCase("auto")) choice = ViaSettings.AUTO;
        else if (value.equalsIgnoreCase("native") || value.equals("1.8") || value.equals("1.8.9")) choice = ViaSettings.NATIVE;
        else {
            choice = ViaUi.resolve(value);
            if (choice == null) { sendChat("未知版本，请用 " + getCommand() + " list 查看"); return; }
        }
        if (address == null) ViaUi.setGlobal(choice);
        else ViaUi.setOverride(address, choice);
        sendChat((address == null ? "全局：" + ViaUi.globalLabel() : address + "：" + ViaUi.serverLabel(address)) + "，下次连接生效");
    }
}
