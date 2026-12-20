package com.budgetview.desktop.notifications.standard;

import com.budgetview.desktop.notifications.GlobNotification;
import com.budgetview.model.StandardMessage;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

import javax.swing.*;

public class StandardMessageNotification extends GlobNotification {
  public StandardMessageNotification(Glob glob, GlobRepository repository) {
    super(glob, glob.get(StandardMessage.MESSAGE), StandardMessage.DATE, StandardMessage.CLEARED, repository);
  }

  public Action getAction() {
    return null;
  }
}
