/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.manager.impl;

import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.manager.IManager;
import tr.zeltuv.democracy.papi.DiseasePlaceholder;

public class PlaceholderManager
implements IManager {

    @Override
    public void load(DiseasePlugin plugin) {
        if (plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new DiseasePlaceholder().register();
        }
    }

    @Override
    public void unload() {
    }
}

