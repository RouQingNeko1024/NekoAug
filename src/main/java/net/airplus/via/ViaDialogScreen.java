package net.airplus.via;

import net.airplus.via.ViaDialogView.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.multiplayer.GuiConnecting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/** Server dialogs can arrive in configuration, before a world or player exists. */
final class ViaDialogScreen extends GuiScreen {
    static final Presenter PRESENTER = new Presenter() {
        public void show(ViaDialogView view) {
            Minecraft game = Minecraft.getMinecraft();
            game.addScheduledTask(() -> {
                if (!view.connected()) return;
                GuiScreen under = game.currentScreen;
                if (under instanceof ViaDialogScreen) under = ((ViaDialogScreen) under).parent;
                else if (!(under instanceof GuiConnecting) && game.theWorld == null) return;
                game.displayGuiScreen(new ViaDialogScreen(view, under));
            });
        }
        public void close(ViaDialogView view) {
            Minecraft game = Minecraft.getMinecraft();
            game.addScheduledTask(() -> {
                if (!(game.currentScreen instanceof ViaDialogScreen)) return;
                ViaDialogScreen screen = (ViaDialogScreen) game.currentScreen;
                if (screen.view == view) game.displayGuiScreen(screen.parent);
            });
        }
        public void openUrl(String url) {
            Minecraft game = Minecraft.getMinecraft();
            game.addScheduledTask(() -> {
                if (!(game.currentScreen instanceof ViaDialogScreen)) return;
                try {
                    URI target = new URI(url);
                    if (target.getHost() != null && target.getUserInfo() == null &&
                        ("https".equalsIgnoreCase(target.getScheme()) || "http".equalsIgnoreCase(target.getScheme())))
                        ((ViaDialogScreen) game.currentScreen).confirm = target;
                } catch (java.net.URISyntaxException ignored) { }
            });
        }
        public void copy(String text) { GuiScreen.setClipboardString(text); }
    };

    private final ViaDialogView view;
    private final GuiScreen parent;
    private final List<Row> rows = new ArrayList<>();
    private int left, span, scroll, limit;
    private URI confirm;
    private Range dragging;
    private static final class Row {
        final Item item;
        final String text;
        GuiTextField field;
        Row(Item item, String text) { this.item = item; this.text = text; }
    }
    ViaDialogScreen(ViaDialogView view, GuiScreen parent) { this.view = view; this.parent = parent; }
    public boolean doesGuiPauseGame() { return false; }
    public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }
    public void updateScreen() {
        if (parent instanceof GuiConnecting) parent.updateScreen();
        if (!view.connected()) PRESENTER.close(view);
        for (Row row : rows) if (row.field != null) row.field.updateCursorCounter();
    }
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        span = Math.max(80, Math.min(width - 32, 350));
        left = (width - span) / 2;
        rows.clear();
        for (Item item : view.items) {
            if (item instanceof Text || item instanceof Field)
                for (Object line : fontRendererObj.listFormattedStringToWidth(item.label, span - 10))
                    rows.add(new Row(null, line.toString()));
            if (item instanceof Text) continue;
            Row row = new Row(item, item.label);
            if (item instanceof Field) {
                Field field = (Field)item;
                row.field = new GuiTextField(rows.size(), fontRendererObj, left + 2, 0, span - 4, 18);
                row.field.setMaxStringLength(field.maxLength);
                row.field.setText(field.value());
            }
            rows.add(row);
        }
        for (Button button : view.footer) rows.add(new Row(button, button.label));
        limit = Math.max(0, rows.size() - Math.max(1, (height - 69) / 23));
        scroll = Math.min(limit, scroll);
    }
    private void label(String text, int y) {
        String line = fontRendererObj.trimStringToWidth(text, span - 8);
        fontRendererObj.drawStringWithShadow(line, (width - fontRendererObj.getStringWidth(line)) / 2, y, 0xffffffff);
    }
    public void drawScreen(int x, int y, float partial) {
        drawDefaultBackground();
        drawRect(left - 6, 5, left + span + 6, height - 5, 0xdb101621);
        label(view.title, 15);
        if (confirm != null) {
            label("打开外部链接？", 42);
            label(confirm.getHost(), 62);
            drawRect(left, 86, left + span, 106, 0xff364c66);
            label("打开浏览器", 92);
            label("取消 (Esc)", height - 23);
            return;
        }
        String tip = null;
        if (view.waiting) label("等待服务器响应…", height / 2);
        else {
            if (dragging != null) {
                if (Mouse.isButtonDown(0)) dragging.setFraction((x - left) / (float)span);
                else dragging = null;
            }
            for (int i = scroll; i < rows.size() - limit + scroll; i++) {
                Row row = rows.get(i);
                int top = 32 + (i - scroll) * 23;
                if (row.field != null) { row.field.yPosition = top + 1; row.field.drawTextBox(); continue; }
                boolean hover = x >= left && x < left + span && y >= top && y < top + 20;
                String text = row.text;
                if (row.item != null) drawRect(left, top, left + span, top + 20, hover ? 0xff405979 : 0xff263448);
                if (row.item instanceof Toggle) text = (((Toggle)row.item).value() ? "[x] " : "[ ] ") + text;
                if (row.item instanceof Choice) text += ": " + ((Choice)row.item).option();
                if (row.item instanceof Range) {
                    Range range = (Range)row.item;
                    drawRect(left, top + 18, left + (int)(span * range.fraction()), top + 20, 0xff76cdfa);
                    text = range.shown();
                }
                if (hover && row.item instanceof Button) tip = ((Button)row.item).tooltip;
                label(text, top + 6);
            }
            if (limit > 0) {
                int thumb = 32 + (height - 80) * scroll / limit;
                drawRect(left + span + 1, thumb, left + span + 4, thumb + 12, 0xff76cdfa);
            }
        }
        drawRect(left, height - 29, left + span, height - 9, 0xff54343f);
        label("断开连接", height - 23);
        if (tip != null && !tip.isEmpty()) drawHoveringText(fontRendererObj.listFormattedStringToWidth(tip, span), x, y);
    }
    public void mouseClicked(int x, int y, int button) {
        if (button != 0 || x < left || x >= left + span || !view.connected()) return;
        if (confirm != null) {
            if (y >= 86 && y < 106) openWebLink(confirm);
            confirm = null;
            return;
        }
        if (y >= height - 29 && y < height - 9) { view.disconnect(); return; }
        if (view.waiting || y < 32 || (y - 32) % 23 >= 20) return;
        int index = scroll + (y - 32) / 23;
        if (index >= rows.size() - limit + scroll) return;
        Row row = rows.get(index);
        for (Row r : rows) if (r.field != null) r.field.setFocused(false);
        if (row.field != null) row.field.mouseClicked(x, y, button);
        if (row.item instanceof Toggle) { Toggle toggle = (Toggle)row.item; toggle.set(!toggle.value()); }
        if (row.item instanceof Choice) ((Choice)row.item).next();
        if (row.item instanceof Range) { dragging = (Range)row.item; dragging.setFraction((x - left) / (float)span); }
        if (row.item instanceof Button) ((Button)row.item).click();
    }
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        if (confirm == null) scroll = Math.max(0, Math.min(limit, scroll - Integer.signum(Mouse.getEventDWheel())));
    }
    public void keyTyped(char c, int key) {
        if (confirm != null) { if (key == Keyboard.KEY_ESCAPE) confirm = null; return; }
        if (view.waiting || !view.connected()) return;
        if (key == Keyboard.KEY_ESCAPE) { view.escape(); return; }
        if (key == Keyboard.KEY_NEXT || key == Keyboard.KEY_PRIOR) {
            int step = Math.max(1, rows.size() - limit);
            scroll = Math.max(0, Math.min(limit, scroll + (key == Keyboard.KEY_NEXT ? step : -step)));
            return;
        }
        for (int i = scroll; i < rows.size() - limit + scroll; i++) {
            Row row = rows.get(i);
            if (row.field != null && row.field.textboxKeyTyped(c, key)) {
                ((Field)row.item).set(row.field.getText());
                return;
            }
        }
    }
}
