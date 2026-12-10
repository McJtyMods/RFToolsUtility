package mcjty.rftoolsutility.compat.rrv;

import cc.cassian.rrv.api.ReliableRecipeViewerClientPlugin;
import mcjty.lib.compat.rrv.RrvCompatibility;
import mcjty.lib.compat.rrv.RrvCraftingTransfer;
import mcjty.rftoolsutility.compat.jei.PacketSendRecipe;
import mcjty.rftoolsutility.modules.crafter.blocks.CrafterContainer;
import mcjty.rftoolsutility.setup.RFToolsUtilityMessages;

public class RFToolsUtilityRrvPlugin implements ReliableRecipeViewerClientPlugin {

    @Override
    public void onIntegrationInitialize() {
        if (RrvCompatibility.isSupported()) {
            RrvCraftingTransfer.registerGhostTransfer(CrafterContainer.class, PacketSendRecipe.TYPE,
                    (menu, stacks) -> RFToolsUtilityMessages.sendToServer(PacketSendRecipe.create(stacks, menu.getPos())));
        }
    }
}
