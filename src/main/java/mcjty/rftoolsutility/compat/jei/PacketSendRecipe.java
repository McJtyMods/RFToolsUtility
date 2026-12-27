package mcjty.rftoolsutility.compat.jei;

import mcjty.lib.network.CustomPacketPayload;
import mcjty.lib.network.PlayPayloadContext;
import mcjty.lib.varia.ItemStackList;
import mcjty.lib.varia.LevelTools;
import mcjty.rftoolsutility.RFToolsUtility;
import mcjty.rftoolsutility.modules.crafter.blocks.CrafterBaseTE;
import mcjty.rftoolsutility.modules.crafter.blocks.CrafterContainer;
import mcjty.rftoolsutility.modules.crafter.blocks.RecipeDataLimits;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record PacketSendRecipe(ItemStackList stacks, BlockPos pos) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(RFToolsUtility.MODID, "sendrecipe");

    public static PacketSendRecipe create(ItemStackList items, BlockPos pos) {
        return new PacketSendRecipe(items, pos);
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeInt(stacks.size());
        for (ItemStack stack : stacks) {
            buf.writeItem(stack);
        }
        if (pos != null) {
            buf.writeBoolean(true);
            buf.writeBlockPos(pos);
        } else {
            buf.writeBoolean(false);
        }
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static PacketSendRecipe create(FriendlyByteBuf buf) {
        if (buf.readInt() != RecipeDataLimits.RECIPE_SLOTS) {
            buf.skipBytes(buf.readableBytes());
            return new PacketSendRecipe(ItemStackList.EMPTY, null);
        }
        ItemStackList stacks = ItemStackList.create(RecipeDataLimits.RECIPE_SLOTS);
        for (int i = 0; i < RecipeDataLimits.RECIPE_SLOTS; i++) {
            stacks.set(i, buf.readItem());
        }
        return new PacketSendRecipe(stacks, buf.readBoolean() ? buf.readBlockPos() : null);
    }

    public void handle(PlayPayloadContext ctx) {
        ctx.workHandler().submitAsync(() -> ctx.player().ifPresent(player -> {
            if (player instanceof ServerPlayer && !player.isSpectator()
                    && player.containerMenu instanceof CrafterContainer menu && menu.getPos().equals(pos)
                    && menu.getTe() instanceof CrafterBaseTE crafter && menu.stillValid(player)
                    && crafter.getLevel() == player.level() && crafter.getBlockPos().equals(pos)
                    && LevelTools.isLoaded(player.level(), pos) && player.level().getBlockEntity(pos) == crafter) {
                crafter.setGridContents(stacks);
            }
        }));
    }
}
