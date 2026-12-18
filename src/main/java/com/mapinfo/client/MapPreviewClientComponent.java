package com.mapinfo.client;

import com.mapinfo.MapPreviewData;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.ArrayList;
import java.util.List;

/**
 * Dibuja, dentro del tooltip: la imagen del mapa y debajo la información
 * (creador, coordenadas aproximadas o duplicador).
 */
@Environment(EnvType.CLIENT)
public class MapPreviewClientComponent implements ClientTooltipComponent {

    private static final ResourceLocation MAP_BACKGROUND =
            ResourceLocation.withDefaultNamespace("textures/map/map_background.png");

    private static final int FRAME = 66;
    private static final int LINE_HEIGHT = 10;

    private final MapPreviewData data;
    private final MapItemSavedData mapData; // null si el cliente no tiene los píxeles
    private final List<Component> lines;

    public MapPreviewClientComponent(MapPreviewData data) {
        this.data = data;

        MapItemSavedData saved = null;
        Minecraft mc = Minecraft.getInstance();
        if (data.mapId() != null && mc.level != null) {
            saved = mc.level.getMapData(new MapId(data.mapId()));
        }
        this.mapData = saved;
        this.lines = buildLines(data);
    }

    private static List<Component> buildLines(MapPreviewData d) {
        List<Component> out = new ArrayList<>();

        out.add(line("Creado por: ", d.creator() != null ? d.creator() : "desconocido"));

        if (d.duplicate()) {
            out.add(line("Duplicado por: ", d.duplicator() != null ? d.duplicator() : "(al sacarlo)"));
        } else if (d.x() != null && d.z() != null) {
            out.add(line("Coordenadas aprox.: ", "X " + d.x() + ", Z " + d.z()));
            if (d.dimension() != null) {
                out.add(line("Dimensión: ", prettyDimension(d.dimension())));
            }
        }
        return out;
    }

    private static MutableComponent line(String label, String value) {
        return Component.literal(label).withStyle(ChatFormatting.GRAY)
                .append(Component.literal(value).withStyle(ChatFormatting.GOLD));
    }

    private static String prettyDimension(String id) {
        return switch (id) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "End";
            default -> id;
        };
    }

    private int imageBlock() {
        return mapData != null ? FRAME : 0;
    }

    @Override
    public int getHeight(Font font) {
        return imageBlock() + lines.size() * LINE_HEIGHT + 2;
    }

    @Override
    public int getWidth(Font font) {
        int width = imageBlock();
        for (Component line : lines) {
            width = Math.max(width, font.width(line));
        }
        return width;
    }

    @Override
    public void renderImage(Font font, int x, int y, int width, int height, GuiGraphics graphics) {
        int textY = y;

        if (mapData != null) {
            int imgX = x + (getWidth(font) - FRAME) / 2;
            int imgY = y - 2;

            graphics.blit(RenderPipelines.GUI_TEXTURED, MAP_BACKGROUND,
                    imgX, imgY, 0f, 0f, FRAME, FRAME, FRAME, FRAME);

            MapRenderState state = new MapRenderState();
            Minecraft.getInstance().getMapRenderer()
                    .extractRenderState(new MapId(data.mapId()), mapData, state);

            graphics.pose().pushMatrix();
            graphics.pose().translate(imgX + 4, imgY + 4);
            graphics.pose().scale(0.45F, 0.45F);
            graphics.submitMapRenderState(state);
            graphics.pose().popMatrix();

            textY += FRAME;
        }

        for (Component line : lines) {
            graphics.drawString(font, line, x, textY, 0xFFFFFFFF);
            textY += LINE_HEIGHT;
        }
    }
}
