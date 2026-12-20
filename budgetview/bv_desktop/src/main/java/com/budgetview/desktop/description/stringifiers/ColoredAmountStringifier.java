package com.budgetview.desktop.description.stringifiers;

import com.budgetview.desktop.description.Formatting;
import com.budgetview.desktop.utils.AmountColors;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.GlobListStringifier;
import org.globsframework.core.directory.Directory;

public class ColoredAmountStringifier implements GlobListStringifier {

  private DoubleField field;
  private AmountColors colors;
  private boolean forcePlus;

  public ColoredAmountStringifier(DoubleField field, boolean forcePlus, Directory directory) {
    this.field = field;
    this.forcePlus = forcePlus;
    this.colors = new AmountColors(directory);
  }

  public String toString(GlobList globs, GlobRepository repository) {
    if (globs.isEmpty()) {
      return "0";
    }
    double total = 0;
    for (Glob glob : globs) {
      total += glob.get(field);
    }

    StringBuilder builder = new StringBuilder();
    builder
      .append("<font color='")
      .append(colors.getIndicatorColor(total))
      .append("'>");

    if (total == 0) {
      builder.append("0");
    }
    else if (forcePlus && (total > 0)) {
      builder.append("+").append(Formatting.DECIMAL_FORMAT.format(total));
    }
    else {
      builder.append(Formatting.DECIMAL_FORMAT.format(total));
    }

    builder.append("</font>");

    return builder.toString();

  }
}
