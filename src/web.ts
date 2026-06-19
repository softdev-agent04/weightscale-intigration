import { WebPlugin } from '@capacitor/core';

import type { SMicWeightScalePlugin } from './definitions';

export class SMicWeightScaleWeb extends WebPlugin implements SMicWeightScalePlugin {
  async echo(options: { value: string }): Promise<{ value: string }> {
    console.log('ECHO', options);
    return options;
  }
}
