/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.manager.impl;

import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.manager.IManager;

public class ConfigurationManager implements IManager {
    @Override
    public void load(DiseasePlugin plugin) {
        for (Configuration value : Configuration.values()) {
            value.initializeConfiguration(plugin);
        }
    }

    @Override
    public void unload() {
    }
}

