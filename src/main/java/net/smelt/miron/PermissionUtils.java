package net.smelt.miron;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.query.QueryOptions;
import net.luckperms.api.context.ContextManager;
import net.minecraft.server.network.ServerPlayerEntity;

public class PermissionUtils {

    public static boolean hasPermission(ServerPlayerEntity player, String node) {
        LuckPerms luckPerms = LuckPermsProvider.get();
        User user = luckPerms.getUserManager().getUser(player.getUuid());
        if (user == null) return false;
        ContextManager contextManager = luckPerms.getContextManager();
        QueryOptions options = contextManager.getStaticQueryOptions();
        return user.getCachedData().getPermissionData(options).checkPermission(node).asBoolean();
    }
}
