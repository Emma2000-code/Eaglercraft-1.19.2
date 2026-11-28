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

package net.lax1dude.eaglercraft.v1_8.update;

import net.lax1dude.eaglercraft.v1_8.EaglercraftVersion;
import net.lax1dude.eaglercraft.v1_8.minecraft.GuiScreenGenericErrorMessage;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerButton;
import net.lax1dude.eaglercraft.v1_8.gui.EaglerScreen;
import net.minecraft.client.resources.language.I18n;

public class GuiUpdateInstallOptions extends EaglerScreen {

	protected final EaglerScreen parent;
	protected final EaglerScreen onDone;
	protected final UpdateDataObj updateData;
	protected boolean makeDefault;
	protected boolean enableCountdown;
	protected EaglerButton makeDefaultBtn;
	protected EaglerButton enableCountdownBtn;

	public GuiUpdateInstallOptions(EaglerScreen parent, EaglerScreen onDone, UpdateDataObj updateData) {
		this.parent = parent;
		this.onDone = onDone;
		this.updateData = updateData;
		makeDefault = updateData.clientSignature.bundleVersionInteger > EaglercraftVersion.updateBundlePackageVersionInt;
		enableCountdown = makeDefault;
	}

	public void initGui() {
		this.buttonList.clear();
		this.buttonList.add(makeDefaultBtn = new EaglerButton(0, this.width / 2 - 100, this.height / 6 + 46,
				I18n.get("updateInstall.setDefault") + ": " + I18n.get(makeDefault ? "gui.yes" : "gui.no")));
		this.buttonList.add(enableCountdownBtn = new EaglerButton(1, this.width / 2 - 100, this.height / 6 + 76,
				I18n.get("updateInstall.setCountdown") + ": "
						+ I18n.get(enableCountdown ? "gui.yes" : "gui.no")));
		this.buttonList.add(new EaglerButton(2, this.width / 2 - 100, this.height / 6 + 110, I18n.get("updateInstall.install")));
		this.buttonList.add(new EaglerButton(3, this.width / 2 - 100, this.height / 6 + 140, I18n.get("gui.cancel")));
		
	}

	public void actionPerformed(EaglerButton btn) {
		if(btn.id == 0) {
			makeDefault = !makeDefault;
			makeDefaultBtn.displayString = I18n.get("updateInstall.setDefault") + ": " + I18n.get(makeDefault ? "gui.yes" : "gui.no");
		}else if(btn.id == 1) {
			enableCountdown = !enableCountdown;
			enableCountdownBtn.displayString = I18n.get("updateInstall.setCountdown") + ": " + I18n.get(enableCountdown ? "gui.yes" : "gui.no");
		}else if(btn.id == 2) {
			mc.loadingScreen.eaglerShow(I18n.get("updateSuccess.installing"), null);
			try {
				UpdateService.installSignedClient(updateData.clientSignature, updateData.clientBundle, makeDefault, enableCountdown);
			}catch(Throwable t) {
				mc.setScreen(new GuiScreenGenericErrorMessage("installFailed.title", t.toString(), onDone));
				return;
			}
			mc.setScreen(onDone);
		}else if(btn.id == 3) {
			mc.setScreen(parent);
		}
	}

	public void drawScreen(int mx, int my, float partialTicks) {
		this.drawDefaultBackground();
		this.drawCenteredString(fontRendererObj, I18n.get("updateInstall.title"), this.width / 2, 40, 11184810);
		this.drawCenteredString(fontRendererObj,
				updateData.clientSignature.bundleDisplayName + " " + updateData.clientSignature.bundleDisplayVersion,
				this.width / 2, 60, 0xFFFFAA);
		super.drawScreen(mx, my, partialTicks);
	}

}