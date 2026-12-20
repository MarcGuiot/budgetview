package com.budgetview.desktop.components.charts.histo.utils;

import com.budgetview.desktop.analysis.histobuilders.range.HistoChartAdjustableRange;
import com.budgetview.desktop.analysis.histobuilders.range.HistoChartRange;
import com.budgetview.desktop.analysis.histobuilders.range.ScrollableHistoChartRange;
import org.globsframework.core.model.GlobRepository;

import javax.swing.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class AutoRangeUpdater {
  public static void install(JPanel panel, HistoChartRange initialRange, GlobRepository repository, HistoChartAdjustableRange... ranges) {
    new AutoRangeUpdater(panel, initialRange, repository, ranges);
  }

  private HistoChartRange currentRange;

  private AutoRangeUpdater(final JPanel panel, HistoChartRange initialRange, final GlobRepository repository, final HistoChartAdjustableRange[] ranges) {
    this.currentRange = initialRange;
    panel.addComponentListener(new ComponentAdapter() {
      public void componentResized(ComponentEvent componentEvent) {
        Config config = getConfig(panel.getWidth());
        currentRange = new ScrollableHistoChartRange(config.monthsBack, config.monthsForward, false, repository);
        for (HistoChartAdjustableRange adjustableRange : ranges) {
          adjustableRange.setRange(currentRange);
        }
      }
    });
  }

  public static Config getConfig(int width) {
    int cols = Math.max(4, (width - 70) / 45);
    int back = (int) Math.min(cols * 0.3, 3);
    return new Config(back, cols - back);
  }

  public static class Config {
    public final int monthsBack;
    public final int monthsForward;

    public Config(int monthsBack, int monthsForward) {
      this.monthsBack = monthsBack;
      this.monthsForward = monthsForward;
    }
  }
}
