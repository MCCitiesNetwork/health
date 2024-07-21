package tr.zeltuv.democracy.manager;

import tr.zeltuv.democracy.DiseasePlugin;

public interface IManager {
    void load(DiseasePlugin plugin);

    void unload();
}

