package com.budgetview.desktop.seriesgroups;

import java.util.function.Predicate;
import com.budgetview.model.Series;
import com.budgetview.model.SeriesGroup;
import com.budgetview.utils.Lang;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.directory.Directory;

import javax.swing.*;

import static org.globsframework.core.model.utils.GlobMatchers.and;
import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

public class SeriesGroupMenu {

  private JMenu menu = new JMenu(Lang.get("seriesGroup.menu"));
  private Key seriesKey;
  private GlobRepository repository;
  private Directory directory;
  private AddToNewSeriesGroupAction addToNewSeriesGroupAction;

  public SeriesGroupMenu(Key seriesKey, GlobRepository repository, Directory directory) {
    this.seriesKey = seriesKey;
    this.repository = repository;
    this.directory = directory;
    this.addToNewSeriesGroupAction = new AddToNewSeriesGroupAction(seriesKey, repository, directory);
  }

  public JMenu getMenu() {
    return menu;
  }

  public void update() {
    menu.removeAll();

    Glob series = repository.get(seriesKey);
    GlobList groups = GlobList.of(repository.getAll(SeriesGroup.TYPE,
                                        and(fieldEquals(SeriesGroup.BUDGET_AREA, series.get(Series.BUDGET_AREA)),
                                            new Predicate<Glob>() {
                                              public boolean test(Glob group) {
                                                return !SeriesGroup.isForProject(group, repository);
                                              }
                                            })))
      .sort(SeriesGroup.NAME);
    for (Glob group : groups) {
      menu.add(new JMenuItem(new AddToExistingSeriesGroupAction(seriesKey, group, repository)));
    }
    if (!groups.isEmpty()) {
      menu.addSeparator();
    }

    menu.add(addToNewSeriesGroupAction);
  }
}
