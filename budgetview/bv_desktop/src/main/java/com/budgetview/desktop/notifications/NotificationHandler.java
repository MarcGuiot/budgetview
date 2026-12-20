package com.budgetview.desktop.notifications;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import java.util.List;

public interface NotificationHandler {

  GlobType getType();

  int getNotificationCount(GlobRepository repository);

  List<Notification> getNotifications(GlobRepository repository, Directory directory);
}
