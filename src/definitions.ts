export interface SMicWeightScalePlugin {
  echo(options: { value: string }): Promise<{ value: string }>;
}
