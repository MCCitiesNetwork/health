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
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Set;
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
        Map<String, Boolean> admin = permissions.get("health.admin").getChildren();
        for (String command : new String[]{"symptoms", "sideeffects", "temperature", "bloodtest", "vaccines"}) {
            Assertions.assertTrue(admin.containsKey("health.command." + command + ".others"), command);
        }
        Assertions.assertTrue(admin.containsKey("health.command.bloodtest"));
    }

    @Test
    void everyPermissionTheCodeUsesIsDeclaredAndTheReverse() throws IllegalAccessException {
        Set<String> used = new TreeSet<>(Set.of("health.user", "health.admin"));
        for (Field field : Permissions.class.getDeclaredFields()) {
            if (Modifier.isPublic(field.getModifiers())) {
                used.add((String) field.get(null));
            }
        }

        Assertions.assertEquals(used, new TreeSet<>(permissions.keySet()));
    }

    @Test
    void everyCommandPermissionIsInExactlyOneBundle() {
        Set<String> bundled = new TreeSet<>();
        for (String bundle : new String[]{"health.user", "health.admin"}) {
            for (String child : permissions.get(bundle).getChildren().keySet()) {
                Assertions.assertTrue(bundled.add(child), child + " is in both bundles");
            }
        }
        bundled.addAll(permissions.get("health.command.list").getChildren().keySet());

        Assertions.assertEquals(permissions.keySet().stream().filter(name -> name.startsWith("health.command."))
                .collect(Collectors.toCollection(TreeSet::new)), bundled);
    }
}
