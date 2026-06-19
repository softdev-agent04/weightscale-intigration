import { registerPlugin } from '@capacitor/core';

import type { SMicWeightScalePlugin } from './definitions';

const SMicWeightScale = registerPlugin<SMicWeightScalePlugin>('SMicWeightScale', {
  web: () => import('./web').then((m) => new m.SMicWeightScaleWeb()),
});

export * from './definitions';
export { SMicWeightScale };
