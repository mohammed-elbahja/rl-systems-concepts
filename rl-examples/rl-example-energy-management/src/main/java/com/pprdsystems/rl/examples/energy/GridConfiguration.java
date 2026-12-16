package com.pprdsystems.rl.examples.energy;

/**
 *
 * @param maxImportPowerKw
 * @param maxExportPowerKw
 */
public record GridConfiguration(double maxImportPowerKw, double maxExportPowerKw) {

  /**
   *
   * @param maxImportPowerKw
   * @param maxExportPowerKw
   */
  public GridConfiguration {
    if (!Double.isFinite(maxImportPowerKw) || maxImportPowerKw < 0
        || !Double.isFinite(maxExportPowerKw) || maxExportPowerKw < 0) {
      throw new IllegalArgumentException("Grid power limits must be finite and nonnegative");
    }
  }
}
