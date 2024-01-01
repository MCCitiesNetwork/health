/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.database.mysql.objects;

import java.util.HashMap;
import java.util.Map;

public class EzqlRow {
    private Map<String, Object> results = new HashMap<String, Object>();

    public EzqlRow(Object ... objects) {
        if (objects.length % 2 != 0) {
            return;
        }
        for (int i = 0; i < objects.length; i += 2) {
            if (objects.length <= i + 1) continue;
            String key = (String)objects[i];
            Object value = objects[i + 1];
            this.addValue(key, value);
        }
    }

    public Map<String, Object> getValues() {
        return this.results;
    }

    public <T> T getValue(String id) {
        return (T)this.results.get(id);
    }

    public void addValue(String id, Object object) {
        this.results.put(id, object);
    }

    public void removeValue(String id) {
        this.results.remove(id);
    }

    public String toString() {
        return "EzqlResultRow{results=" + this.results + "}";
    }
}

