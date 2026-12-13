package de.txmmy01.itemsize.gui;

import de.txmmy01.itemsize.config.ItemSizeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ItemSizeConfigScreen extends Screen {
    private final Screen parent;
    private final List<String> ids = new ArrayList<>();
    private int scroll;

    public ItemSizeConfigScreen(Screen parent) {
        super(Component.literal("ItemSize - Item Größen"));
        this.parent = parent;
    }

    @Override protected void init() { refresh(); }

    private void refresh() {
        ids.clear();
        ids.addAll(ItemSizeConfig.entries().keySet());
        int visible = Math.max(1, (height - 116) / 34);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, ids.size() - visible)));
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 14, 0xFFFFFF);
        button(g, width/2-190, 36, 112, 22, "+ Item hinzufügen");
        button(g, width/2-72, 36, 100, 22, "Zurücksetzen");
        button(g, width/2+34, 36, 156, 22, "Fertig / Speichern");
        g.drawString(font, "Mod: " + (ItemSizeConfig.isEnabled() ? "Aktiviert" : "Deaktiviert")
                + " (G)", width/2-190, 66, 0xCCCCCC);
        int top = 84, bottom = height - 14;
        g.fill(width/2-194, top, width/2+194, bottom, 0x99000000);
        int visible = Math.max(1, (bottom-top)/34);
        Map<String, ItemSizeConfig.Entry> entries = ItemSizeConfig.entries();
        for (int i=scroll; i<Math.min(ids.size(), scroll+visible); i++) {
            String id = ids.get(i);
            ItemSizeConfig.Entry entry = entries.get(id);
            int y = top + (i-scroll)*34;
            ItemStack stack = ItemSizeConfig.icon(id);
            g.renderItem(stack, width/2-185, y+7);
            g.drawString(font, id, width/2-160, y+12, 0xFFFFFF);
            int sliderX = width/2+25;
            g.fill(sliderX, y+14, sliderX+90, y+18, 0xFF777777);
            int knob = sliderX + Math.round((entry.groesse-0.5f)/4.5f*90);
            g.fill(knob-2, y+9, knob+3, y+23, 0xFFFFFFFF);
            g.drawString(font, String.format(java.util.Locale.ROOT, "%.1f", entry.groesse),
                    width/2+120, y+12, 0xFFFFFF);
            button(g, width/2+151, y+6, 32, 22, entry.aktiviert ? "An" : "Aus");
            button(g, width/2+186, y+6, 20, 22, "X");
        }
        if (ids.isEmpty()) g.drawCenteredString(font, "Keine Items eingetragen.", width/2, top+12, 0xAAAAAA);
        super.render(g, mouseX, mouseY, delta);
    }

    private void button(GuiGraphics g, int x, int y, int w, int h, String text) {
        g.fill(x, y, x+w, y+h, 0xFF555555);
        g.fill(x+1, y+1, x+w-1, y+h-1, 0xFF222222);
        g.drawCenteredString(font, text, x+w/2, y+(h-font.lineHeight)/2, 0xFFFFFF);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        int center = width/2;
        if (my >= 36 && my <= 58) {
            if (mx >= center-190 && mx <= center-78) {
                Minecraft.getInstance().setScreen(new ItemHinzufuegenScreen(this));
                return true;
            }
            if (mx >= center-72 && mx <= center+28) {
                ItemSizeConfig.resetDefaults(true); refresh(); return true;
            }
            if (mx >= center+34 && mx <= center+190) {
                ItemSizeConfig.save(); onClose(); return true;
            }
        }
        int top=84, visible=Math.max(1,(height-98)/34);
        int index=scroll+(int)((my-top)/34);
        if (my>=top && my<height-14 && index>=scroll && index<Math.min(ids.size(),scroll+visible)) {
            String id=ids.get(index);
            int y=top+(index-scroll)*34;
            if (mx>=center+151 && mx<center+183) {
                ItemSizeConfig.setItemEnabled(id, !ItemSizeConfig.entries().get(id).aktiviert);
                return true;
            }
            if (mx>=center+186 && mx<center+208) {
                ItemSizeConfig.remove(id); refresh(); return true;
            }
            if (mx>=center+25 && mx<=center+115) {
                float value=0.5f+4.5f*(float)((mx-(center+25))/90.0);
                ItemSizeConfig.setScale(id, value); return true;
            }
        }
        return super.mouseClicked(mx,my,button);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        int visible=Math.max(1,(height-98)/34);
        scroll=Math.max(0,Math.min(Math.max(0,ids.size()-visible),scroll-(int)Math.signum(vertical)));
        return true;
    }

    @Override public void onClose() { Minecraft.getInstance().setScreen(parent); }
}
