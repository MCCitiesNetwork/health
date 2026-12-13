// Every permission the specs name, so a rename is made in one place.
export const TREAT = 'health.command.treat';
export const TREAT_OTHERS = 'health.command.treat.others';
export const GIVE = 'health.command.give.disease';
export const GIVE_OTHERS = 'health.command.give.disease.others';
export const SET_BASIN = 'health.command.setbasin';
export const RELOAD = 'health.command.reload';
export const BLOOD_TEST = 'health.command.bloodtest';
export const view = (command: string) => `health.command.${command}`;
export const viewOthers = (command: string) => `health.command.${command}.others`;
export const ADMIN = 'health.admin';
export const BYPASS = 'health.bypass';
export const BYPASS_REGIONS = 'health.bypass.treatment-regions';
