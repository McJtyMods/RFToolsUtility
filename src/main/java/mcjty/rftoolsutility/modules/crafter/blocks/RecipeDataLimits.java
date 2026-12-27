package mcjty.rftoolsutility.modules.crafter.blocks;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class RecipeDataLimits {

    public static final int RECIPE_SLOTS = 1 + 3 * 3;

    // Leave room for the containing inventory, block entity and chunk when saved.
    private static final int MAX_DEPTH = 32;
    private static final int MAX_SIZE = 128 * 1024;

    private RecipeDataLimits() {
    }

    public static boolean accepts(List<ItemStack> stacks) {
        if (stacks.size() != RECIPE_SLOTS || stacks.stream().anyMatch(stack -> stack.getCount() > stack.getMaxStackSize())) {
            return false;
        }
        ListTag data = new ListTag();
        for (ItemStack stack : stacks) {
            CompoundTag tag = new CompoundTag();
            if (!stack.isEmpty()) {
                stack.save(tag);
            }
            data.add(tag);
        }
        return accepts(data);
    }

    private static boolean accepts(Tag data) {
        return withinDepth(data, MAX_DEPTH) && data.sizeInBytes() <= MAX_SIZE;
    }

    private static boolean withinDepth(Tag tag, int remaining) {
        if (remaining < 0) {
            return false;
        }
        if (tag instanceof CompoundTag compound) {
            for (String key : compound.getAllKeys()) {
                if (!withinDepth(compound.get(key), remaining - 1)) {
                    return false;
                }
            }
        } else if (tag instanceof ListTag list) {
            for (Tag child : list) {
                if (!withinDepth(child, remaining - 1)) {
                    return false;
                }
            }
        }
        return true;
    }
}
