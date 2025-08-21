package net.smelt.miron;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;



public class SmeltAllCommand {
    public static LiteralArgumentBuilder<ServerCommandSource> register() {
        return CommandManager.literal("smelt")
                .requires(source -> {
                        if (!(source.getEntity() instanceof ServerPlayerEntity player)) {
                            return false;
                        }
                        return PermissionUtils.hasPermission(player, "smeltmod.smeltall");
                    })
                            .executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    RecipeManager recipeManager = player.getServer().getRecipeManager();
                                for (int i = 0; i < player.getInventory().size(); i++) {
                                    int slot = i;
                                    ItemStack stack = player.getInventory().getStack(slot);
                                    if (stack.isEmpty()) continue;
                                    if (SmeltBlacklist.BLACKLISTED_ITEMS.contains(stack.getItem())) continue;
                                    SingleStackRecipeInput input = new SingleStackRecipeInput(stack);
                                    recipeManager.getFirstMatch(RecipeType.SMELTING, input, player.getWorld())
                                            .ifPresent(recipeEntry -> {
                                                ItemStack result = recipeEntry.value().getResult(null).copy();
                                                result.setCount(stack.getCount());
                                                player.getInventory().removeStack(slot);
                                                int remaining = result.getCount();
                                                int maxStackSize = result.getMaxCount();
                                                while (remaining > 0) {
                                                    int insertCount = Math.min(maxStackSize, remaining);
                                                    ItemStack splitStack = result.copy();
                                                    splitStack.setCount(insertCount);
                                                    if (!player.getInventory().insertStack(splitStack)) {
                                                        player.dropItem(splitStack, false);
                                                    }
                                                    remaining -= insertCount;
                                                }
                                            });
                                }
                                context.getSource().sendFeedback(() ->
                            Text.literal("All smeltable items in your inventory have been smelted!"), false);
                    return Command.SINGLE_SUCCESS;
                });
    }
    public static int run(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        RecipeManager recipeManager = player.getServer().getRecipeManager();
        for (int i = 0; i < player.getInventory().size(); i++) {
            int slot = i;
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isEmpty()) continue;
            if (SmeltBlacklist.BLACKLISTED_ITEMS.contains(stack.getItem())) continue;
            SingleStackRecipeInput input = new SingleStackRecipeInput(stack);
            recipeManager.getFirstMatch(RecipeType.SMELTING, input, player.getWorld())
                    .ifPresent(recipeEntry -> {
                        ItemStack result = recipeEntry.value().getResult(null).copy();
                        result.setCount(stack.getCount());
                        player.getInventory().setStack(slot, result);
                    });
        }
        source.sendFeedback(() ->
                Text.literal("All smeltable items in your inventory have been smelted!"), false);
        return Command.SINGLE_SUCCESS;
    }
}
