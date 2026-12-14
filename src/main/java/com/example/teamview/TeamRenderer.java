package com.example.teamview;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class TeamRenderer {
    private final Minecraft mc = Minecraft.getMinecraft();

    private static String healthColor(float hp, float max) {
        float r = hp / max;
        return r > 0.66f ? "\u00a7a" : r > 0.33f ? "\u00a7e" : "\u00a7c";
    }

    private static int healthRgb(float hp, float max) {
        float r = hp / max;
        return r > 0.66f ? 0xFF55FF55 : r > 0.33f ? 0xFFFFFF55 : 0xFFFF5555;
    }

    private List<EntityPlayer> teammates() {
        List<EntityPlayer> out = new ArrayList<EntityPlayer>();
        for (EntityPlayer p : mc.theWorld.playerEntities)
            if (!p.isInvisible() && TeamManager.isTeammate(mc.thePlayer, p)) out.add(p);
        return out;
    }

    private void triangle(float x1, float y1, float x2, float y2, float x3, float y3, int rgb, int alpha) {
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
        float a = alpha / 255f;
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        wr.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        wr.pos(x1, y1, 0).color(r, g, b, a).endVertex();
        wr.pos(x2, y2, 0).color(r, g, b, a).endVertex();
        wr.pos(x3, y3, 0).color(r, g, b, a).endVertex();
        t.draw();
    }

    /** Opens the OneConfig screen after the chat window has closed. */
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END && TeamCommand.openGuiNext) {
            TeamCommand.openGuiNext = false;
            if (TeamConfig.INSTANCE != null) TeamConfig.INSTANCE.openGui();
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent e) {
        if (!TeamConfig.arrowEnabled && !TeamConfig.showTags) return;
        if (mc.theWorld == null || mc.thePlayer == null) return;
        RenderManager rm = mc.getRenderManager();
        FontRenderer fr = mc.fontRendererObj;

        for (EntityPlayer p : teammates()) {
            double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * e.partialTicks - rm.viewerPosX;
            double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * e.partialTicks - rm.viewerPosY;
            double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * e.partialTicks - rm.viewerPosZ;
            double dist = Math.sqrt(x * x + y * y + z * z);

            float hp = p.getHealth(), max = p.getMaxHealth();

            StringBuilder sb = new StringBuilder();
            if (TeamConfig.showName) sb.append("\u00a7f").append(p.getName());
            if (TeamConfig.showHealth) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(healthColor(hp, max)).append((int) Math.ceil(hp));
            }
            if (TeamConfig.showDistance) {
                if (sb.length() > 0) sb.append(' ');
                sb.append("\u00a77[").append((int) dist).append("m]");
            }
            String line = sb.toString();
            boolean text = TeamConfig.showTags && line.length() > 0;
            boolean bar = TeamConfig.showTags && TeamConfig.showHealthBar;

            float scale = 0.016666668F * 1.6F * (float) Math.max(1.0, dist / 8.0);

            GlStateManager.pushMatrix();
            GlStateManager.translate((float) x, (float) (y + p.height + 0.75), (float) z);
            GlStateManager.rotate(-rm.playerViewY, 0f, 1f, 0f);
            GlStateManager.rotate(rm.playerViewX, 1f, 0f, 0f);
            GlStateManager.scale(-scale, -scale, scale);
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            GlStateManager.disableCull();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

            // y grows downward on screen in this space; the tag occupies y = -2 .. 10 (+ bar 12 .. 15)
            float top = 2;
            if (text) {
                int w = fr.getStringWidth(line) / 2;
                Gui.drawRect(-w - 2, -2, w + 2, 10, 0x80000000);
                fr.drawString(line, -w, 0, 0xFFFFFFFF);
                top = -2;
                if (bar) {
                    int barW = Math.max(w, 20);
                    float frac = Math.min(1f, Math.max(0f, hp / max));
                    Gui.drawRect(-barW, 12, barW, 15, 0xA0000000);
                    Gui.drawRect(-barW, 12, (int) (-barW + 2 * barW * frac), 15, healthRgb(hp, max));
                }
            } else if (bar) {
                int barW = 20;
                float frac = Math.min(1f, Math.max(0f, hp / max));
                Gui.drawRect(-barW, 12, barW, 15, 0xA0000000);
                Gui.drawRect(-barW, 12, (int) (-barW + 2 * barW * frac), 15, healthRgb(hp, max));
                top = 12;
            }

            // Simple solid arrow pointing down at the player, sitting just above the tag.
            if (TeamConfig.arrowEnabled) {
                float s = TeamConfig.arrowSize;
                float tip = top - 2f;
                float base = tip - 6f * s;
                float half = 4.5f * s;
                int rgb = TeamConfig.arrowRgb(TeamManager.rgb(p));
                GlStateManager.disableTexture2D();
                if (TeamConfig.arrowOutline) {
                    triangle(-half - 1.2f, base - 1.2f, half + 1.2f, base - 1.2f, 0, tip + 1.6f, 0x000000, 210);
                }
                triangle(-half, base, half, base, 0, tip, rgb, 255);
                GlStateManager.enableTexture2D();
            }

            GlStateManager.enableCull();
            GlStateManager.enableDepth();
            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.popMatrix();
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (!TeamConfig.showHud || mc.theWorld == null || mc.thePlayer == null) return;

        List<EntityPlayer> near = teammates();
        List<String> shown = new ArrayList<String>();
        for (EntityPlayer p : near) shown.add(p.getName().toLowerCase());
        List<String> far = new ArrayList<String>();
        for (String n : TeamManager.members()) if (!shown.contains(n)) far.add(n);
        if (near.isEmpty() && far.isEmpty()) return;

        FontRenderer fr = mc.fontRendererObj;
        int x = TeamConfig.hudX, y = TeamConfig.hudY;
        fr.drawStringWithShadow("\u00a7b\u00a7lTeam", x, y, 0xFFFFFF);
        y += 11;

        for (EntityPlayer p : near) {
            StringBuilder sb = new StringBuilder("\u00a7f").append(p.getName());
            if (TeamConfig.hudHealth) {
                float hp = p.getHealth(), max = p.getMaxHealth();
                sb.append(' ').append(healthColor(hp, max)).append((int) Math.ceil(hp)).append("\u00a7c\u2764");
            }
            if (TeamConfig.hudDistance)
                sb.append(" \u00a77").append((int) mc.thePlayer.getDistanceToEntity(p)).append("m");
            Gui.drawRect(x - 2, y + 1, x, y + 8, 0xFF000000 | TeamManager.rgb(p));
            fr.drawStringWithShadow(sb.toString(), x + 2, y, 0xFFFFFF);
            y += 10;
        }
        for (String n : far) {
            fr.drawStringWithShadow("\u00a77" + n + " \u00a78(out of range)", x + 2, y, 0xFFFFFF);
            y += 10;
        }
    }
}
