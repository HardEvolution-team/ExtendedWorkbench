package com.electrifiedded.extendedworkbench.client;

import com.electrifiedded.extendedworkbench.EWContent;
import com.electrifiedded.extendedworkbench.ExtendedWorkbench;
import com.electrifiedded.extendedworkbench.item.ItemExtendedCompass;
import com.electrifiedded.extendedworkbench.net.MsgCompassUpdate;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** 1.7 GuiExtendedCompass + GuiExtendedCompassHelp in one screen (help = second page). */
public class GuiExtendedCompass extends GuiScreen {
    private static final ResourceLocation TEX = new ResourceLocation("extendedworkbench", "textures/gui/extendedCompass.png");
    private static final ResourceLocation SIGN = new ResourceLocation("textures/entity/sign.png");
    private final EntityPlayer player;
    private final EnumHand hand;
    private NBTTagCompound nbt;
    private boolean help;
    private int x, y;

    public GuiExtendedCompass(EntityPlayer player, EnumHand hand) {
        this.player = player;
        this.hand = hand;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void initGui() {
        ItemStack s = player.getHeldItem(hand);
        if (s.getItem() != EWContent.compass) {
            mc.displayGuiScreen(null);
            return;
        }
        ItemExtendedCompass.setupNBT(s);
        nbt = s.getTagCompound();
        x = width / 2 - 88;
        y = height / 2 - 83;
        buttonList.clear();
        if (help) {
            buttonList.add(new GuiButton(20, x + 30, y + 151, 50, 20, I18n.format("extendedworkbench.compass.back")));
            buttonList.add(new GuiButton(12, x + 96, y + 151, 50, 20, I18n.format("extendedworkbench.compass.close")));
            return;
        }
        String del = I18n.format("extendedworkbench.compass.delete"), show = I18n.format("extendedworkbench.compass.show"), hide = I18n.format("extendedworkbench.compass.hide");
        for (int k = 0; k < 4; k++) {
            boolean enabled = nbt.hasKey("needle" + k);
            boolean shown = enabled && nbt.getString("needle" + k).startsWith("1");
            GuiButton d = new GuiButton(k * 2, x + 85, y + 31 + k * 21, fontRenderer.getStringWidth(del) + 10, 20, del);
            GuiButton sh = new GuiButton(k * 2 + 1, x + 130, y + 31 + k * 21, fontRenderer.getStringWidth(show) + 10, 20, shown ? hide : show);
            d.enabled = sh.enabled = enabled;
            buttonList.add(d);
            buttonList.add(sh);
        }
        buttonList.add(new GuiButton(11, x + 130, y + 115, fontRenderer.getStringWidth(show) + 10, 20, nbt.getBoolean("drawSpawnNeedle") ? hide : show));
        buttonList.add(new GuiButton(12, x + 96, y + 140, 50, 20, I18n.format("extendedworkbench.compass.close")));
        buttonList.add(new GuiButton(13, x + 30, y + 140, 50, 20, I18n.format("extendedworkbench.compass.help")));
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        if (b.id == 12) {
            mc.displayGuiScreen(null);
            return;
        }
        if (b.id == 13 || b.id == 20) {
            help = b.id == 13;
            initGui();
            return;
        }
        if (b.id == 11) nbt.setBoolean("drawSpawnNeedle", !nbt.getBoolean("drawSpawnNeedle"));
        else {
            int k = b.id / 2;
            if (b.id % 2 == 0) {
                nbt.removeTag("needle" + k);
                ItemExtendedCompass.shiftNeedles(nbt);
            } else {
                String s = nbt.getString("needle" + k);
                if (!s.isEmpty()) nbt.setString("needle" + k, (s.charAt(0) == '0' ? "1" : "0") + s.substring(1));
            }
        }
        ExtendedWorkbench.NET.sendToServer(new MsgCompassUpdate(nbt));
        initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        if (help) drawHelp();
        else {
            mc.getTextureManager().bindTexture(TEX);
            drawTexturedModalRect(x, y, 0, 0, 176, 166);
            String title = I18n.format("extendedworkbench.compass.title");
            fontRenderer.drawString(title, width / 2 - fontRenderer.getStringWidth(title) / 2, y + 10, 4210752);
            for (int k = 0; k < 4; k++) {
                ItemExtendedCompass.Needle n = nbt.hasKey("needle" + k) ? ItemExtendedCompass.Needle.parse(nbt.getString("needle" + k)) : null;
                fontRenderer.drawString(n == null ? I18n.format("extendedworkbench.compass.unused") : n.name(), x + 7, y + 37 + k * 21, n == null ? 4210752 : n.color());
            }
            fontRenderer.drawString(I18n.format("extendedworkbench.compass.spawn"), x + 7, y + 121, 16716820);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawHelp() {
        float s = 1.2F;
        GlStateManager.pushMatrix();
        GlStateManager.scale(1.0F, s, 1.0F);
        mc.getTextureManager().bindTexture(TEX);
        drawTexturedModalRect(x, (int) (y * (1.0F / s) - 17.6F), 0, 0, 176, 166);
        GlStateManager.popMatrix();
        String title = I18n.format("extendedworkbench.compass.helptitle");
        fontRenderer.drawString(title, width / 2 - fontRenderer.getStringWidth(title) / 2, y - 10, 4210752);
        List<String> text = new ArrayList<>(fontRenderer.listFormattedStringToWidth(I18n.format("extendedworkbench.compass.helptext"), 160));
        text.add(0, "");
        text.add(I18n.format("extendedworkbench.compass.examples"));
        for (int t = 0; t < text.size(); t++)
            fontRenderer.drawString(text.get(t), x + 87 - fontRenderer.getStringWidth(text.get(t)) / 2, y + 4 + t * 8, 0);
        String[] signs = {"Beach", "yellow", "My House", "563af2"};
        float sc = 0.8F;
        mc.getTextureManager().bindTexture(SIGN);
        GlStateManager.pushMatrix();
        GlStateManager.scale(sc, sc / 2.0F, 1.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F);
        drawTexturedModalRect((int) ((x + 10) / sc), (int) ((y + 110) / sc * 2.0F), 8, 16, 96, 96);
        drawTexturedModalRect((int) ((x + 92) / sc), (int) ((y + 110) / sc * 2.0F), 8, 16, 96, 96);
        GlStateManager.popMatrix();
        for (int t = 0; t < 4; t++)
            fontRenderer.drawString(signs[t], x + 48 + t / 2 * 82 - fontRenderer.getStringWidth(signs[t]) / 2, y + 112 + t % 2 * 8, 0);
    }
}
