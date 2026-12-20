package com.budgetview.desktop.components.filtering;

import java.util.function.Predicate;
import org.globsframework.core.model.Glob;


public interface Filterable {
  void setFilter(Predicate<Glob> matcher);

  public static Filterable NO_OP = new Filterable() {
    public void setFilter(Predicate<Glob> matcher) {

    }
  };
}
