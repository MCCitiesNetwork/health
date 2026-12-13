package com.minecraftcitiesnetwork.health;

import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.PluginDescriptionFile;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Bukkit grants a permission's children along with it, whatever their own default says. An
 * {@code op} node listed under one that everybody holds is therefore held by everybody.
 */
class PluginPermissionsTest {

    private static Map<String, Permission> permissions;

    @BeforeAll
    static void loadDescriptor() throws IOException, InvalidDescriptionException {
        try (InputStream descriptor = PluginPermissionsTest.class.getResourceAsStream("/paper-plugin.yml")) {
            Assertions.assertNotNull(descriptor, "paper-plugin.yml is missing from the jar resources");
            permissions = new PluginDescriptionFile(descriptor).getPermissions().stream()
                    .collect(Collectors.toMap(Permission::getName, Function.identity()));
        }
    }

    @Test
    void nothingGrantedToEveryoneBringsAnOpPermissionWithIt() {
        TreeSet<String> leaked = new TreeSet<>();
        for (Permission parent : permissions.values()) {
            if (parent.getDefault() != PermissionDefault.TRUE) {
                continue;
            }
            for (String child : parent.getChildren().keySet()) {
                if (permissions.get(child).getDefault() != PermissionDefault.TRUE) {
                    leaked.add(child);
                }
            }
        }
        Assertions.assertTrue(leaked.isEmpty(), "every player holds these op permissions: " + leaked);
    }

    @Test
    void theAdminBundleGrantsAccessToOtherPlayersHealth() {
        for (String command : new String[]{"symptoms", "sideeffects", "temperature", "bloodtest", "vaccines"}) {
            Assertions.assertTrue(permissions.get("health.admin").getChildren()
                    .containsKey("health.user." + command + ".others"), command);
        }
        Assertions.assertTrue(permissions.get("health.admin").getChildren().containsKey("health.user.bloodtest"));
    }
}
