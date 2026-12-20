package com.budgetview.desktop.components.filtering;

import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.utils.GlobMatchers;

import java.util.HashMap;
import java.util.Map;

public class FilterSetBuilder {

  private Map<String, Predicate<Glob>> filters = new HashMap<String, Predicate<Glob>>();

  public static FilterSetBuilder init() {
    return new FilterSetBuilder();
  }

  public FilterSetBuilder set(String name, Predicate<Glob> matcher) {
    if (matcher == GlobMatchers.ALL) {
      matcher = null;
    }
    filters.put(name, matcher);
    return this;
  }

  public FilterSet get() {
    return new FilterSet(filters);
  }
}
