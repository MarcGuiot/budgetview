package com.budgetview.desktop.notifications.standard;

import org.globsframework.utils.Dates;
import com.budgetview.desktop.notifications.Notification;
import com.budgetview.desktop.notifications.NotificationHandler;
import com.budgetview.desktop.time.TimeService;
import com.budgetview.model.StandardMessage;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.FieldValue;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.utils.GlobFieldsComparator;
import org.globsframework.core.directory.Directory;

import java.util.ArrayList;
import java.util.List;

import static org.globsframework.core.model.FieldValue.value;
import static org.globsframework.core.model.utils.GlobMatchers.isFalse;

public class StandardMessageNotificationHandler implements NotificationHandler {

  public GlobType getType() {
    return StandardMessage.TYPE;
  }

  public int getNotificationCount(GlobRepository repository) {
    return repository.getAll(StandardMessage.TYPE, isFalse(StandardMessage.CLEARED)).size();
  }

  public List<Notification> getNotifications(GlobRepository repository, Directory directory) {
    List<Notification> notifications = new ArrayList<Notification>();
    GlobList messages =
      GlobList.of(repository
        .getAll(StandardMessage.TYPE, isFalse(StandardMessage.CLEARED)))
        .sortSelf(new GlobFieldsComparator(StandardMessage.DATE, false,
                                           StandardMessage.MESSAGE, true));
    for (Glob message : messages) {
      notifications.add(new StandardMessageNotification(message, repository));
    }
    return notifications;
  }

  public static void notify(String message, GlobRepository repository) {
    repository.create(StandardMessage.TYPE,
                      value(StandardMessage.MESSAGE, message),
                      FieldValue.value(StandardMessage.DATE, Dates.toLocalDate(TimeService.getCurrentDate())));
  }
}
