package de.txmmy01.itemsize.gui;

import de.txmmy01.itemsize.config.ItemSizeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ItemHinzufuegenScreen extends Screen {
    private final ItemSizeConfigScreen parent;
    private EditBox search;
    private final List<Item> results = new ArrayList<>();
    private int scroll;

    public ItemHinzufuegenScreen(ItemSizeConfigScreen parent) {
        super(Component.literal("Item hinzufügen"));
        this.parent = parent;
    }

    @Override protected void init() {
        search = new EditBox(font, width/2-180, 34, 360, 22, Component.literal("Suche"));
        search.setHint(Component.literal("Item-Name oder ID..."));
        search.setResponder(value -> updateResults());
        addRenderableWidget(search);
        updateResults();
    }

    private void updateResults() {
        String query = search == null ? "" : search.getValue().toLowerCase(java.util.Locale.ROOT);
        results.clear();
        BuiltInRegistries.ITEM.forEach(item -> {
            String id=BuiltInRegistries.ITEM.getKey(item).toString();
            String name=item.getName().getString().toLowerCase(java.util.Locale.ROOT);
            if (query.isBlank() || id.contains(query) || name.contains(query)) results.add(item);
        });
        scroll=0;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        renderBackground(g,mx,my,delta);
        g.drawCenteredString(font,title,width/2,14,0xFFFFFF);
        super.render(g,mx,my,delta);
        g.drawString(font,"Item aus Haupthand übernehmen",width/2-178,65,0xFFFFFF);
        g.fill(width/2+125,61,width/2+180,82,0xFF444444);
        g.drawCenteredString(font,"Übernehmen",width/2+152,68,0xFFFFFF);
        int top=91, visible=Math.max(1,(height-top-12)/25);
        for(int i=scroll;i<Math.min(results.size(),scroll+visible);i++){
            Item item=results.get(i); int y=top+(i-scroll)*25;
            g.renderItem(new ItemStack(item),width/2-175,y+3);
            g.drawString(font,item.getName().getString()+" ("+BuiltInRegistries.ITEM.getKey(item)+")",
                    width/2-150,y+9,0xFFFFFF);
            g.drawString(font,"+ Hinzufügen",width/2+115,y+9,0x55FF55);
        }
    }

    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button==0 && my>=61 && my<=83 && mx>=width/2+125 && mx<=width/2+180){
            Minecraft mc=Minecraft.getInstance();
            if(mc.player!=null){
                ItemStack held=mc.player.getMainHandItem();
                if(!held.isEmpty()) ItemSizeConfig.put(ItemSizeConfig.idOf(held.getItem()),2.0f);
                mc.setScreen(parent);
            }
            return true;
        }
        if(button==0 && my>=91 && my<height-10){
            int index=scroll+(int)((my-91)/25);
            if(index>=0 && index<results.size()){
                ItemSizeConfig.put(BuiltInRegistries.ITEM.getKey(results.get(index)).toString(),2.0f);
                Minecraft.getInstance().setScreen(parent);
                return true;
            }
        }
        return super.mouseClicked(mx,my,button);
    }

    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        int visible=Math.max(1,(height-103)/25);
        scroll=Math.max(0,Math.min(Math.max(0,results.size()-visible),scroll-(int)Math.signum(vertical)));
        return true;
    }

    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(search.keyPressed(key,scan,modifiers)) return true;
        return super.keyPressed(key,scan,modifiers);
    }

    @Override public boolean charTyped(char character,int modifiers){
        if(search.charTyped(character,modifiers)) return true;
        return super.charTyped(character,modifiers);
    }
}
