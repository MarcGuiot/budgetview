package com.budgetview.desktop.time.selectable;

import org.globsframework.core.model.Glob;

import java.util.Collection;

public interface Selectable extends ChainedSelectableElement {
  Selectable getSelectable(int x, int y);

  enum Visibility {
    PARTIALLY,
    FULLY,
    NOT_VISIBLE
  }

  void select();

  void unSelect();

  void inverseSelect();

  void getSelectedGlobs(Collection<Glob> selected);

  Visibility getVisibility();
}
