import type { PluginListenerHandle } from "@capacitor/core";

export interface ScaleDevice {
  name: string;
  identifier: string;
  interface: string;
  scaleType: string;
}

export interface DebugEvent {
  message: string;
  error?: string;
}

export interface DiscoveryResult {
  message: string;
}

export interface StopDiscoveryResult {
  devices: ScaleDevice[];
  count: number;
}

export interface SMicWeightScalePlugin {
  /**
   * Start discovering nearby Star Micronics scales.
   */
  discover(): Promise<DiscoveryResult>;

  /**
   * Stop discovery and return all discovered devices.
   */
  stopDiscovery(): Promise<StopDiscoveryResult>;

  /**
   * Fired whenever a new scale is discovered.
   */
  addListener(
    eventName: "deviceFound",
    listenerFunc: (device: ScaleDevice) => void
  ): Promise<PluginListenerHandle>;

  /**
   * Plugin debug logs.
   */
  addListener(
    eventName: "debug",
    listenerFunc: (event: DebugEvent) => void
  ): Promise<PluginListenerHandle>;

  /**
   * Remove all listeners.
   */
  removeAllListeners(): Promise<void>;
}