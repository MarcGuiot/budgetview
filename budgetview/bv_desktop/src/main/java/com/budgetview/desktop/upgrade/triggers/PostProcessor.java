package com.budgetview.desktop.upgrade.triggers;

import org.globsframework.core.model.GlobRepository;

import java.util.ArrayList;
import java.util.List;

public class PostProcessor {

  public interface Functor {
    void apply(GlobRepository repository);
  }

  private List<Functor> functors = new ArrayList<Functor>();

  public void add(Functor functor) {
    functors.add(functor);
  }

  public void run(GlobRepository repository) {
    for (Functor functor : functors) {
      functor.apply(repository);
    }
    functors.clear();
  }
}
