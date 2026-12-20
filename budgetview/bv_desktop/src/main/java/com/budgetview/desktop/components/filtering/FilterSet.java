package com.budgetview.desktop.components.filtering;


import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import java.util.Map;
import java.util.Set;

public class FilterSet {
  private Map<String, Predicate<Glob>> filters;

  public FilterSet(Map<String, Predicate<Glob>> filters) {
    this.filters = filters;
  }

  Set<Map.Entry<String, Predicate<Glob>>> getEntries() {
    return filters.entrySet();
  }
}
