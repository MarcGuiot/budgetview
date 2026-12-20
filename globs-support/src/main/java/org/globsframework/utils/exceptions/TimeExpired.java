package org.globsframework.utils.exceptions;

import org.globsframework.core.utils.exceptions.*;

public class TimeExpired extends GlobsException {

  public TimeExpired() {
    super((String)null); // GlobsException n'a pas de constructeur sans argument dans le Globs public
  }

  public TimeExpired(Exception e) {
    super(e);
  }

  public TimeExpired(String message) {
    super(message);
  }

  public TimeExpired(String message, Throwable cause) {
    super(message, cause);
  }
}
