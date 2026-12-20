package com.budgetview.desktop.importer.utils;

import com.budgetview.model.Month;
import org.globsframework.gui.SelectionService;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.fieldIn;

public class ImportSelection {
  public static void selectLastMonth(Set<Integer> months, GlobRepository repository, Directory directory) {
    GlobList monthsToSelect =
      GlobList.of(repository.getAll(Month.TYPE, fieldIn(Month.ID, months))).sort(Month.ID);
    if (!monthsToSelect.isEmpty()) {
      SelectionService selectionService = directory.get(SelectionService.class);
      selectionService.select(monthsToSelect.getLast());
    }
  }
}
