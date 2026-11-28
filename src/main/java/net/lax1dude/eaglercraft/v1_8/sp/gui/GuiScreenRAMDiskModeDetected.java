/*
 * Copyright (c) 2024 lax1dude. All Rights Reserved.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 * 
 */

package net.lax1dude.eaglercraft.v1_8.sp.gui;

import net.lax1dude.eaglercraft.v1_8.sp.SingleplayerServerController;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerScreen;
import net.minecraft.client.resources.language.I18n;

public class GuiScreenRAMDiskModeDetected extends EaglerScreen {

	private EaglerScreen cont;

	public GuiScreenRAMDiskModeDetected(EaglerScreen cont) {
		this.cont = cont;
	}

	public void initGui() {
		this.buttonList.clear();
		this.buttonList.add(new EaglerButton(0, this.width / 2 - 100, this.height / 6 + 106, I18n.get("singleplayer.ramdiskdetected.continue")));
		this.buttonList.add(new EaglerButton(1, this.width / 2 - 100, this.height / 6 + 136, I18n.get("singleplayer.ramdiskdetected.singleThreadCont")));
	}

	public void drawScreen(int par1, int par2, float par3) {
		this.drawDefaultBackground();
		this.drawCenteredString(fontRendererObj, I18n.get("singleplayer.ramdiskdetected.title"), this.width / 2, 70, 11184810);
		this.drawCenteredString(fontRendererObj, I18n.get("singleplayer.ramdiskdetected.text0"), this.width / 2, 90, 16777215);
		this.drawCenteredString(fontRendererObj, I18n.get("singleplayer.ramdiskdetected.text1"), this.width / 2, 105, 16777215);
		super.drawScreen(par1, par2, par3);
	}

	protected void actionPerformed(EaglerButton par1GuiButton) {
		if(par1GuiButton.id == 0) {
			this.mc.setScreen(cont);
		}else if(par1GuiButton.id == 1) {
			SingleplayerServerController.killWorker();
			mc.setScreen(new GuiScreenIntegratedServerStartup(new GuiMainMenu(), true));
		}
	}

}