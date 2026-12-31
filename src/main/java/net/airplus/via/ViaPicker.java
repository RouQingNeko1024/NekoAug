package net.airplus.via;

import java.util.*;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

/** Keep version names intact: legacy and special versions can share numeric IDs. */
final class ViaPicker extends GuiScreen {
    private final GuiScreen parent;
    private final String address;
    private final List<String> choices = new ArrayList<>();
    private int page, size, pages;
    private String status;

    ViaPicker(GuiScreen parent, String address) {
        this.parent = parent;
        this.address = address;
    }

    @Override public void initGui() {
        status = ViaUi.status();
        choices.clear();
        buttonList.clear();
        if (address != null) choices.add(null);
        choices.add(ViaSettings.AUTO);
        choices.add(ViaSettings.NATIVE);
        if (status == null) for (List<ViaUi.Choice> group : ViaUi.versionGroups().values()) {
            for (ViaUi.Choice option : group) if (!choices.contains(option.choice)) choices.add(option.choice);
        }
        int cols = Math.max(1, Math.min(4, (width - 10) / 146));
        size = cols * Math.max(1, (height - 82) / 22);
        pages = (choices.size() + size - 1) / size;
        page = Math.min(page, pages - 1);
        String selected = address == null ? ViaSettings.global() : ViaSettings.override(address);
        for (int i = 0; i < size && page * size + i < choices.size(); i++) {
            String choice = choices.get(page * size + i);
            GuiButton b = new GuiButton(i, (width - cols * 146) / 2 + i % cols * 146, 42 + i / cols * 22, 143, 20,
                fontRendererObj.trimStringToWidth(ViaUi.label(choice), 135));
            b.enabled = !Objects.equals(selected, choice);
            buttonList.add(b);
        }
        buttonList.add(new GuiButton(-1, width / 2 - 115, height - 28, 48, 20, "<"));
        buttonList.add(new GuiButton(-2, width / 2 + 67, height - 28, 48, 20, ">"));
        buttonList.add(new GuiButton(-3, width / 2 - 63, height - 28, 126, 20, "返回  " + (page+1) + "/" + pages));
    }
    @Override public void updateScreen() {
        if (!Objects.equals(status, ViaUi.status())) initGui();
    }
    @Override public void drawScreen(int x, int y, float ticks) {
        drawDefaultBackground();
        String title = address == null ? "全局版本" : address;
        String label = address == null ? ViaUi.globalLabel() : ViaUi.serverLabel(address);
        drawCenteredString(fontRendererObj, fontRendererObj.trimStringToWidth(title, width - 10), width/2, 9, 0xFFFFFF);
        drawCenteredString(fontRendererObj, status == null ? label : status, width/2, 24, 0x99CCFF);
        super.drawScreen(x, y, ticks);
    }
    @Override public void keyTyped(char c, int key) {
        if (key == 1) mc.displayGuiScreen(parent);
        else if (key == 203 || key == 205) turn(key == 203 ? -1 : 1);
    }
    private void turn(int step) {
        page = (page + pages + step) % pages;
        initGui();
    }
    @Override public void actionPerformed(GuiButton button) {
        if (button.id == -1 || button.id == -2) { turn(button.id == -1 ? -1 : 1); return; }
        if (button.id >= 0) {
            String choice = choices.get(page * size + button.id);
            if (address == null) ViaUi.setGlobal(choice);
            else ViaUi.setOverride(address, choice);
        }
        mc.displayGuiScreen(parent);
    }
}
