package com.budgetview.triggers;

import org.globsframework.support.LinkMatchers;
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
      repository.delete(Transaction.TYPE, LinkMatchers.linkedTo(accountKey, Transaction.ACCOUNT_LINK));
      seriesToDelete.addAll(repository.getAll(Series.TYPE, or(LinkMatchers.linkedTo(accountKey, Series.TARGET_ACCOUNT_LINK),
                                                              LinkMatchers.linkedTo(accountKey, Series.FROM_ACCOUNT_LINK),
                                                              LinkMatchers.linkedTo(accountKey, Series.TO_ACCOUNT_LINK))));
      itemsToDelete.addAll(repository.findLinkedTo(accountKey, ProjectItem.ACCOUNT_LINK));
      for (Glob transfer : repository.getAll(ProjectTransfer.TYPE,
                                             or(LinkMatchers.linkedTo(accountKey, ProjectTransfer.FROM_ACCOUNT_LINK),
                                                LinkMatchers.linkedTo(accountKey, ProjectTransfer.TO_ACCOUNT_LINK)))) {
        itemsToDelete.add(repository.findLinkTarget(transfer, ProjectTransfer.PROJECT_ITEM_LINK));
      }
      repository.delete(AccountPositionError.TYPE, LinkMatchers.linkedTo(accountKey, AccountPositionError.ACCOUNT_LINK));
      repository.delete(AccountWeather.TYPE, LinkMatchers.linkedTo(accountKey, AccountWeather.ACCOUNT_LINK));
      repository.delete(AccountPositionError.TYPE, LinkMatchers.linkedTo(accountKey, AccountPositionError.ACCOUNT_LINK));
      repository.delete(AccountStat.TYPE, LinkMatchers.linkedTo(accountKey, AccountStat.ACCOUNT_LINK));
      System.out.println("AccountDeletionTrigger.processAccountDeletions");
      repository.delete(SeriesStat.TYPE, LinkMatchers.linkedTo(accountKey, SeriesStat.ACCOUNT_LINK));
      repository.delete(DeferredCardDate.TYPE, LinkMatchers.linkedTo(accountKey, DeferredCardDate.ACCOUNT_LINK));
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
