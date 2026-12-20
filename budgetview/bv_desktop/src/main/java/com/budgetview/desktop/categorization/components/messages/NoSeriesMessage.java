package com.budgetview.desktop.categorization.components.messages;

import com.budgetview.model.Series;
import com.budgetview.shared.model.BudgetArea;
import com.budgetview.utils.Lang;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.ChangeSet;
import org.globsframework.core.model.ChangeSetListener;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.core.directory.Directory;

import java.util.Set;

public class NoSeriesMessage extends DynamicMessage {

  private BudgetArea budgetArea;

  public NoSeriesMessage(BudgetArea budgetArea, GlobRepository repository, Directory directory) {
    super(repository, directory);
    this.budgetArea = budgetArea;

    setDefaultText();

    registerUpdateListener(repository);
    updateVisibility();
  }

  protected void setDefaultText() {
    setText(Lang.get("categorization.noseries." + budgetArea.getName()));
  }

  private void registerUpdateListener(GlobRepository repository) {
    repository.addChangeListener(new ChangeSetListener() {
      public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
        if (changeSet.containsCreationsOrDeletions(Series.TYPE) ||
            changeSet.containsUpdates(Series.BUDGET_AREA)) {
          updateVisibility();
        }
      }

      public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
        if (changedTypes.contains(Series.TYPE)) {
          updateVisibility();
        }
      }
    });
  }

  protected boolean isVisible() {
    return !repository.contains(Series.TYPE, GlobMatchers.fieldEquals(Series.BUDGET_AREA, budgetArea.getId()));
  }
}
