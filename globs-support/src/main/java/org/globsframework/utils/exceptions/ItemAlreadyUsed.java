package org.globsframework.utils.exceptions;

import org.globsframework.core.utils.exceptions.*;

public class ItemAlreadyUsed extends GlobsException {

  public ItemAlreadyUsed() {
    super((String)null); // GlobsException n'a pas de constructeur sans argument dans le Globs public
  }

  public ItemAlreadyUsed(Exception e) {
    super(e);
  }

  public ItemAlreadyUsed(String message) {
    super(message);
  }

  public ItemAlreadyUsed(String message, Throwable cause) {
    super(message, cause);
  }
}
