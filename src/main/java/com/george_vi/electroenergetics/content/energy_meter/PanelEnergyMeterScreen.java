package com.george_vi.electroenergetics.content.energy_meter;

import net.minecraft.client.renderer.RenderPipelines;

import net.minecraft.client.input.MouseButtonEvent;

import com.george_vi.electroenergetics.CEEBlocks;
import com.george_vi.electroenergetics.CEEGuiTextures;
import com.george_vi.electroenergetics.CreateElectroEnergetics;
import com.george_vi.electroenergetics.content.electrical_panel.attachments.BaseEnergyMeterAttachment;
import com.zurrtum.create.client.foundation.gui.AllIcons;
import com.zurrtum.create.client.foundation.gui.widget.IconButton;
import com.zurrtum.create.client.catnip.gui.AbstractSimiScreen;
import com.zurrtum.create.client.catnip.gui.element.GuiGameElement;
import com.zurrtum.create.client.catnip.lang.Lang;
import com.george_vi.electroenergetics.foundation.net.CEENetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class PanelEnergyMeterScreen extends AbstractSimiScreen {

    IconButton confirmButton;
    int disconnectX;
    int disconnectY;
    int resetX;
    int resetY;


    BaseEnergyMeterAttachment be;
    public PanelEnergyMeterScreen(BaseEnergyMeterAttachment be) {
        super(Component.translatable("electroenergetics.gui.energy_meter"));
        this.be = be;
    }

    @Override
    protected void init() {
        setWindowSize(CEEGuiTextures.ENERGY_METER.getWidth(), CEEGuiTextures.ENERGY_METER.getHeight());
        setWindowOffset(-20, 0);

        super.init();

        confirmButton = new IconButton(guiLeft + CEEGuiTextures.ENERGY_METER.getWidth() - 33, guiTop + CEEGuiTextures.ENERGY_METER.getHeight() - 25, AllIcons.I_CONFIRM);
        confirmButton.withCallback(() -> onClose());
        addRenderableWidget(confirmButton);

        disconnectX = guiLeft + CEEGuiTextures.ENERGY_METER.getWidth() - 28;
        disconnectY = guiTop + 18;
        resetX = guiLeft + 6;
        resetY = guiTop + 18;
    }

    @Override
    protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        int x = guiLeft;
        int y = guiTop;

        CEEGuiTextures.ENERGY_METER.render(graphics, x, y);
        (be.disconnected ? CEEGuiTextures.ENERGY_METER_OPEN : CEEGuiTextures.ENERGY_METER_CLOSE).render(graphics, disconnectX, disconnectY);

        if (be.owner == null || (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getUUID().equals(be.owner)))
            CEEGuiTextures.ENERGY_METER_RESET.render(graphics, resetX, resetY);

        int stringWidth = font.width(title);
        graphics.text(font, title, x - stringWidth / 2 + windowWidth / 2, y + 4, 0xFFFFEE);

        double smoothTotalEnergy = be.smoothTotalEnergy.getValue(partialTicks);
        double totalEnergy = be.smoothTotalEnergy.getValue(partialTicks);


        totalEnergy = 10_000_000 + totalEnergy;

        float number0 = (float) (smoothTotalEnergy * 100 % 1);
        float number1 = (float) (smoothTotalEnergy * 10 % 1);
        float number2 = (float) (smoothTotalEnergy % 1);
        float number3 = (float) (totalEnergy / 10 % 1);
        float number4 = (float) (totalEnergy / 100 % 1);
        float number5 = (float) (totalEnergy / 1000 % 1);
        float number6 = (float) (totalEnergy / 10000 % 1);
        float number7 = (float) (totalEnergy / 100000 % 1);
        float number8 = (float) (totalEnergy / 1000000 % 1);
        float number9 = (float) (totalEnergy / 10000000 % 1);

//        number2 = Math.round(number2 * 10) / 10f;
//        number0 = Math.round(number0 * 10) / 10f;
//        number1 = Math.round(number1 * 10) / 10f;
        number3 = (float) (Math.floor(number3 * 10) / 10f);
        number4 = (float) (Math.floor(number4 * 10) / 10f);
        number5 = (float) (Math.floor(number5 * 10) / 10f);
        number6 = (float) (Math.floor(number6 * 10) / 10f);
        number7 = (float) (Math.floor(number7 * 10) / 10f);
        number8 = (float) (Math.floor(number8 * 10) / 10f);
        number9 = (float) (Math.floor(number9 * 10) / 10f);


        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 185, y + 27, (float) (243), (float) (210 - (number0 * 210) + 6), 13, 30, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 168, y + 27, (float) (243), (float) (210 - (number1 * 210) + 6), 13, 30, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 151, y + 27, (float) (243), (float) (210 - (number2 * 210) + 6), 13, 30, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 128, y + 27, (float) (243), (float) (210 - (number3 * 210) + 6), 13, 30, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 111, y + 27, (float) (243), (float) (210 - (number4 * 210) + 6), 13, 30, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 94, y + 27, (float) (243), (float) (210 - (number5 * 210) + 6), 13, 30, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 77, y + 27, (float) (243), (float) (210 - (number6 * 210) + 6), 13, 30, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 60, y + 27, (float) (243), (float) (210 - (number7 * 210) + 6), 13, 30, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 43, y + 27, (float) (243), (float) (210 - (number8 * 210) + 6), 13, 30, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateElectroEnergetics.rl("textures/gui/energy_meter.png"), x + 26, y + 27, (float) (243), (float) (210 - (number9 * 210) + 6), 13, 30, 256, 256);

        GuiGameElement.of(CEEBlocks.ENERGY_METER.asItem()).
                        <GuiGameElement.GuiRenderBuilder>at(guiLeft + CEEGuiTextures.ENERGY_METER.getWidth() + 6, guiTop + CEEGuiTextures.ENERGY_METER.getHeight() - 56, 100)
                .scale(5)
                .render(graphics);

        if ((be.owner == null || (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getUUID().equals(be.owner))) &&
            mouseX > resetX && mouseX <= resetX + 15 &&
            mouseY > resetY && mouseY <= resetY + 15) {
            graphics.setComponentTooltipForNextFrame(font,
                    List.of(
                            Lang.builder(CreateElectroEnergetics.ID).translate("gui.energy_meter.reset").component(),
                            Lang.builder(CreateElectroEnergetics.ID).translate("gui.energy_meter.reset_tip_1")
                                    .style(ChatFormatting.DARK_GRAY)
                                    .style(ChatFormatting.ITALIC).component()
                    ), mouseX, mouseY);
        }

        if (mouseX > disconnectX && mouseX <= disconnectX + 15 &&
            mouseY > disconnectY && mouseY <= disconnectY + 15) {
            if (be.owner == null || (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getUUID().equals(be.owner)))
                graphics.setComponentTooltipForNextFrame(font,
                        List.of(
                                Lang.builder(CreateElectroEnergetics.ID).translate(be.disconnected ? "gui.energy_meter.disconnected" : "gui.energy_meter.connected")
                                        .component(),
                                Lang.builder(CreateElectroEnergetics.ID).translate(be.disconnected ? "gui.energy_meter.connect" : "gui.energy_meter.disconnect")
                                        .style(ChatFormatting.GRAY).component(),
                                Lang.builder(CreateElectroEnergetics.ID).translate("gui.energy_meter.disconnect_tip_1")
                                        .style(ChatFormatting.DARK_GRAY)
                                        .style(ChatFormatting.ITALIC).component()
                        ), mouseX, mouseY);
            else
                graphics.setComponentTooltipForNextFrame(font,
                        List.of(
                                Lang.builder(CreateElectroEnergetics.ID).translate(be.disconnected ? "gui.energy_meter.disconnected" : "gui.energy_meter.connected")
                                        .component()
                        ), mouseX, mouseY);
        }

    }
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        boolean lmb = button == GLFW.GLFW_MOUSE_BUTTON_LEFT;

        // Disconnect / Connect
        if ((be.owner == null || (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getUUID().equals(be.owner))) &&
                lmb && mouseX > disconnectX && mouseX <= disconnectX + 15 &&
                mouseY > disconnectY && mouseY <= disconnectY + 15) {
            CEENetwork.sendToServer(new ChangeEnergyMeterStatePacket(false, !be.disconnected, be.pos));
        }

        // Reset
        if ((be.owner == null || (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getUUID().equals(be.owner))) &&
                lmb && mouseX > resetX && mouseX <= resetX + 15 &&
                mouseY > resetY && mouseY <= resetY + 15) {
            CEENetwork.sendToServer(new ChangeEnergyMeterStatePacket(true, be.disconnected, be.pos));
        }


        return super.mouseClicked(event, doubleClick);
    }
}
