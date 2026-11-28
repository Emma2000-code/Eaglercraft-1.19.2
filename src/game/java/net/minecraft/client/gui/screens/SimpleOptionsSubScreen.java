package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.NarratorStatus;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SimpleOptionsSubScreen extends OptionsSubScreen {
   protected final OptionInstance<?>[] smallOptions;
   private OptionsList list;

   public SimpleOptionsSubScreen(Screen lastScreen, Options options, Component title, OptionInstance<?>[] smallOptions) {
      super(lastScreen, options, title);
      this.smallOptions = smallOptions;
   }

   protected void init() {
      this.list = new OptionsList(this.minecraft, this.width, this.height, 32, this.height - 32, 25);
      this.list.addSmall(this.smallOptions);
      this.addWidget(this.list);
      this.createFooter();
   }

   protected void createFooter() {
      this.addRenderableWidget(new Button(this.width / 2 - 100, this.height - 27, 200, 20, CommonComponents.GUI_DONE, (button) -> {
         this.minecraft.setScreen(this.lastScreen);
      }));
   }

   public void updateNarratorButton() {
      if (this.list != null) {
         net.minecraft.client.gui.components.AbstractWidget widget = this.list.findOption(this.options.narrator());
         if (widget instanceof CycleButton<?>) {
            @SuppressWarnings("unchecked")
            CycleButton<NarratorStatus> narratorButton = (CycleButton<NarratorStatus>)widget;
            narratorButton.setValue(this.options.narrator().get());
         }
      }
   }

   public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(poseStack);
      if (this.list != null) {
         this.list.render(poseStack, mouseX, mouseY, partialTick);
      }
      drawCenteredString(poseStack, this.font, this.title, this.width / 2, 5, 16777215);
      super.render(poseStack, mouseX, mouseY, partialTick);
   }
}
