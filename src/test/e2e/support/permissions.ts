// Every permission the specs name, so a rename is made in one place.
export const TREAT = 'health.admin.treat';
export const TREAT_OTHERS = 'health.admin.treat.others';
export const GIVE = 'health.admin.givedisease';
export const GIVE_OTHERS = 'health.admin.givedisease.others';
export const SET_BASIN = 'health.admin.setbasin';
export const RELOAD = 'health.admin.reload';
export const BLOOD_TEST = 'health.user.bloodtest';
export const view = (command: string) => `health.user.${command}`;
export const viewOthers = (command: string) => `health.user.${command}.others`;
export const BYPASS = 'health.bypass';
export const BYPASS_REGIONS = 'health.bypass.treatment-regions';
