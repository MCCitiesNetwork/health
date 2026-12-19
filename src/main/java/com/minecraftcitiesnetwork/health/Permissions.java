package com.minecraftcitiesnetwork.health;

/** Every permission the plugin checks. Each one is declared in {@code paper-plugin.yml}. */
public final class Permissions {

    public static final String BYPASS_PERMISSION = "health.bypass";
    public static final String BYPASS_TREATMENT_REGION_PERMISSION = "health.bypass.treatment-regions";

    public static final String SYMPTOMS = "health.command.symptoms";
    public static final String SYMPTOMS_OTHERS = "health.command.symptoms.others";
    public static final String SIDE_EFFECTS = "health.command.sideeffects";
    public static final String SIDE_EFFECTS_OTHERS = "health.command.sideeffects.others";
    public static final String TEMPERATURE = "health.command.temperature";
    public static final String TEMPERATURE_OTHERS = "health.command.temperature.others";
    public static final String VACCINES = "health.command.vaccines";
    public static final String VACCINES_OTHERS = "health.command.vaccines.others";
    public static final String BLOOD_TEST = "health.command.bloodtest";
    public static final String BLOOD_TEST_OTHERS = "health.command.bloodtest.others";

    public static final String LIST = "health.command.list";
    public static final String LIST_DISEASES = "health.command.list.diseases";
    public static final String LIST_SYMPTOMS = "health.command.list.symptoms";
    public static final String LIST_TREATMENTS = "health.command.list.treatments";
    public static final String LIST_VACCINES = "health.command.list.vaccines";

    public static final String TREAT = "health.command.treat";
    public static final String TREAT_OTHERS = "health.command.treat.others";
    public static final String GIVE_DISEASE = "health.command.give.disease";
    public static final String GIVE_DISEASE_OTHERS = "health.command.give.disease.others";
    public static final String SET_BASIN = "health.command.setbasin";
    public static final String RELOAD = "health.command.reload";

    private Permissions() {
    }
}
