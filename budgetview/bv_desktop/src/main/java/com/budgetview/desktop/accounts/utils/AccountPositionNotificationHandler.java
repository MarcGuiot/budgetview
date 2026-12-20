package com.budgetview.desktop.accounts.utils;

import com.budgetview.desktop.description.Formatting;
import com.budgetview.desktop.notifications.Notification;
import com.budgetview.desktop.notifications.NotificationHandler;
import com.budgetview.model.AccountPositionError;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.utils.GlobFieldsComparator;
import org.globsframework.core.directory.Directory;

import java.util.ArrayList;
import java.util.List;

import static org.globsframework.core.model.utils.GlobMatchers.isFalse;

public class AccountPositionNotificationHandler implements NotificationHandler {

  public GlobType getType() {
    return AccountPositionError.TYPE;
  }

  public int getNotificationCount(GlobRepository repository) {
    return repository.getAll(AccountPositionError.TYPE, isFalse(AccountPositionError.CLEARED)).size();
  }

  public List<Notification> getNotifications(GlobRepository repository, Directory directory) {
    List<Notification> notifications = new ArrayList<Notification>();
    GlobList errors =
      GlobList.of(repository
        .getAll(AccountPositionError.TYPE, isFalse(AccountPositionError.CLEARED)))
        .sortSelf(new GlobFieldsComparator(AccountPositionError.UPDATE_DATE, false,
                                           AccountPositionError.ACCOUNT, true));
    for (Glob error : errors) {
      Integer fullDate = error.get(AccountPositionError.LAST_PREVIOUS_IMPORT_DATE);
      String date = fullDate != null ? Formatting.toString(fullDate) : null;
      Glob account = repository.findLinkTarget(error, AccountPositionError.ACCOUNT_LINK);
      notifications.add(new AccountPositionNotification(error, date, account, repository, directory));
    }
    return notifications;
  }

}
