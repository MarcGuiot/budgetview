package com.budgetview.triggers;

import com.budgetview.desktop.model.AccountStat;
import com.budgetview.desktop.model.AccountWeather;
import com.budgetview.desktop.model.SeriesStat;
import com.budgetview.model.*;
import org.globsframework.core.model.ChangeSet;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.model.utils.DefaultChangeSetListener;

import java.util.HashSet;
import java.util.Set;

import static org.globsframework.core.model.FieldValue.value;
import static org.globsframework.core.model.utils.GlobMatchers.*;

public class AccountDeletionTrigger extends DefaultChangeSetListener {
  public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
    if (changeSet.containsCreations(Account.TYPE)) {
      for (Key accountKey : changeSet.getCreated(Account.TYPE)) {
        repository.update(accountKey, Account.IS_VALIDATED, Boolean.TRUE);
      }
    }
    if (changeSet.containsDeletions(Account.TYPE)) {
      processAccountDeletions(changeSet.getDeleted(Account.TYPE), repository);
    }
  }

  public void processAccountDeletions(Set<Key> deletedKeys, GlobRepository repository) {

    Set<Glob> seriesToDelete = new HashSet<Glob>();
    Set<Glob> itemsToDelete = new HashSet<Glob>();
    for (Key accountKey : deletedKeys) {
      repository.delete(Transaction.TYPE, linkedTo(accountKey, Transaction.ACCOUNT));
      seriesToDelete.addAll(repository.getAll(Series.TYPE, or(linkedTo(accountKey, Series.TARGET_ACCOUNT),
                                                              linkedTo(accountKey, Series.FROM_ACCOUNT),
                                                              linkedTo(accountKey, Series.TO_ACCOUNT))));
      itemsToDelete.addAll(repository.findLinkedTo(accountKey, ProjectItem.ACCOUNT));
      for (Glob transfer : repository.getAll(ProjectTransfer.TYPE,
                                             or(linkedTo(accountKey, ProjectTransfer.FROM_ACCOUNT),
                                                linkedTo(accountKey, ProjectTransfer.TO_ACCOUNT)))) {
        itemsToDelete.add(repository.findLinkTarget(transfer, ProjectTransfer.PROJECT_ITEM));
      }
      repository.delete(AccountPositionError.TYPE, linkedTo(accountKey, AccountPositionError.ACCOUNT));
      repository.delete(AccountWeather.TYPE, linkedTo(accountKey, AccountWeather.ACCOUNT));
      repository.delete(AccountPositionError.TYPE, linkedTo(accountKey, AccountPositionError.ACCOUNT));
      repository.delete(AccountStat.TYPE, linkedTo(accountKey, AccountStat.ACCOUNT));
      System.out.println("AccountDeletionTrigger.processAccountDeletions");
      repository.delete(SeriesStat.TYPE, linkedTo(accountKey, SeriesStat.ACCOUNT));
      repository.delete(DeferredCardDate.TYPE, linkedTo(accountKey, DeferredCardDate.ACCOUNT));
    }

    Set<Integer> projectIds = new HashSet<Integer>();
    for (Glob item : itemsToDelete) {
      projectIds.add(item.get(ProjectItem.PROJECT));
    }

    for (Glob item : itemsToDelete) {
      ProjectItem.deleteAll(item, repository);
    }

    for (Glob series : seriesToDelete) {
      if (repository.contains(series.getKey())) {
        Series.delete(series, repository);
      }
    }

    for (Integer projectId : projectIds) {
      if (!repository.contains(ProjectItem.TYPE, fieldEquals(ProjectItem.PROJECT, projectId))) {
        Project.deleteAll(KeyBuilder.create(Project.TYPE, projectId), repository);
      }
    }
  }
}
