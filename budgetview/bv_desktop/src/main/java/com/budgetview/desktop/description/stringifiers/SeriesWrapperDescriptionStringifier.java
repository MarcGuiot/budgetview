package com.budgetview.desktop.description.stringifiers;

import com.budgetview.desktop.series.view.SeriesWrapper;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.utils.AbstractGlobStringifier;
import org.globsframework.core.utils.Strings;

public class SeriesWrapperDescriptionStringifier extends AbstractGlobStringifier {
  public String toString(Glob wrapper, GlobRepository repository) {
    String description = SeriesWrapper.getDescription(wrapper, repository);
    return Strings.toSplittedHtml(description, 50);
  }
}
