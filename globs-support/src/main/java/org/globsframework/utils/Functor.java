package org.globsframework.utils;

import org.globsframework.core.utils.*;

public interface Functor {
  void run() throws Exception;

  Functor NULL = new Functor() {
    public void run() throws Exception {
    }
  };
}
