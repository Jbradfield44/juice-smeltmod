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

public class SmeltHandCommand {
    public static LiteralArgumentBuilder<ServerCommandSource> register() {
        return CommandManager.literal("smelthand")
                .requires(source -> {
                    if (!(source.getEntity() instanceof ServerPlayerEntity player)) {
                        return false;
                    }
                    return PermissionUtils.hasPermission(player, "smeltmod.smeltall");
                })
                .executes(context -> {
                    ServerCommandSource source = context.getSource();
                    if (!(source.getEntity() instanceof ServerPlayerEntity player)) {
                        source.sendFeedback(() -> Text.literal("Only players can use this command."), false);
                        return Command.SINGLE_SUCCESS;
                    }
                    ItemStack handStack = player.getMainHandStack();
                    if (handStack.isEmpty()) {
                        source.sendFeedback(() -> Text.literal("You're not holding anything."), false);
                        return Command.SINGLE_SUCCESS;
                    }
                    if (SmeltBlacklist.BLACKLISTED_ITEMS.contains(handStack.getItem())) {
                        source.sendFeedback(() -> Text.literal("This item is blacklisted from smelting."), false);
                        return Command.SINGLE_SUCCESS;
                    }
                    RecipeManager recipeManager = player.getServer().getRecipeManager();
                    SingleStackRecipeInput input = new SingleStackRecipeInput(handStack);
                    recipeManager.getFirstMatch(RecipeType.SMELTING, input, player.getWorld()).ifPresentOrElse(recipeEntry -> {
                        ItemStack result = recipeEntry.value().getResult(null).copy();
                        result.setCount(handStack.getCount());
                        player.setStackInHand(player.getActiveHand(), ItemStack.EMPTY);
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
                        source.sendFeedback(() -> Text.literal("Smelted the item in your hand!"), false);
                    }, () -> {
                        source.sendFeedback(() -> Text.literal("The item in your hand cannot be smelted."), false);
                    });
                    return Command.SINGLE_SUCCESS;
                });
    }
}
