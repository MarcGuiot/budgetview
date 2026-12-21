package com.budgetview.triggers;
import org.globsframework.ui.model.*;

import org.globsframework.support.FieldValuesChangeSetVisitor;
import org.globsframework.model.*;
import org.globsframework.utils.Dates;
import com.budgetview.model.*;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.ui.model.utils.DefaultChangeSetListener;
import org.globsframework.core.model.utils.GlobMatchers;

import java.util.Date;
import java.util.Set;

import static org.globsframework.core.model.FieldValue.value;

public class DeferredCardDayTrigger extends DefaultChangeSetListener {

  public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
    changeSet.safeAccept(Month.TYPE, new FieldValuesChangeSetVisitor() {
      public void visitCreation(Key key, FieldValues values) throws Exception {
        GlobList deferredAccount = GlobList.of(repository.getAll(Account.TYPE, GlobMatchers.fieldEquals(Account.CARD_TYPE, AccountCardType.DEFERRED.getId())));
        for (Glob account : deferredAccount) {
          updateDeferredCarDayOnAccountChange(repository, account);
        }
      }

      public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
      }

      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
        GlobList deferredAccount = GlobList.of(repository.getAll(Account.TYPE, GlobMatchers.fieldEquals(Account.CARD_TYPE, AccountCardType.DEFERRED.getId())));
        for (Glob account : deferredAccount) {
          updateDeferredCarDayOnAccountChange(repository, account);
        }
      }
    });

    changeSet.safeAccept(Account.TYPE, new FieldValuesChangeSetVisitor() {
      public void visitCreation(Key key, FieldValues values) throws Exception {
        if (values.get(Account.CARD_TYPE).equals(AccountCardType.DEFERRED.getId())) {
          updateDeferredCarDayOnAccountChange(repository, repository.find(key));
        }
      }

      public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
        if (values.contains(Account.CARD_TYPE)) {
          if (values.get(Account.CARD_TYPE).equals(AccountCardType.DEFERRED.getId())) {
            updateDeferredCarDayOnAccountChange(repository, repository.find(key));
          }
        }
      }

      public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
      }
    });
  }

  public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    if (changedTypes.contains(Account.TYPE)) {
      GlobList deferredAccount = GlobList.of(repository.getAll(Account.TYPE, GlobMatchers.fieldEquals(Account.CARD_TYPE, AccountCardType.DEFERRED.getId())));
      for (Glob account : deferredAccount) {
        updateDeferredCarDayOnAccountChange(repository, account);
      }
    }
  }

  private void updateDeferredCarDayOnAccountChange(GlobRepository repository, final Glob account) {

    Glob series = GlobList.of(repository.getAll(Series.TYPE, GlobMatchers.and(GlobMatchers.fieldEquals(Series.BUDGET_AREA, BudgetArea.OTHER.getId()),
                                                                  GlobMatchers.fieldEquals(Series.FROM_ACCOUNT, account.get(Account.ID)))))
      .getFirst();
    Integer accountId = account.get(Account.ID);

    ReadOnlyGlobRepository.MultiFieldIndexed indexOnDeferredCardDay =
      repository.findByIndex(DeferredCardDate.ACCOUNT_AND_DATE, DeferredCardDate.ACCOUNT, accountId);

    GlobList deferredCardDays = GlobList.of(indexOnDeferredCardDay.getGlobs());

    // on creer/detruit des DeferredCardDay suivant les changements sur les mois ou sur
    // l'overture/fermeture du compte
    GlobList months = GlobList.of(repository.getAll(Month.TYPE)).sort(Month.ID);

    int startMonth = months.getFirst().get(Month.ID);
    Date openDate = Dates.toDate(account.get(Account.OPEN_DATE));
    if (openDate != null) {
      startMonth = Math.max(Month.getMonthId(openDate), startMonth);
    }

    int endMonth = months.getLast().get(Month.ID);
    Date closedDate = Dates.toDate(account.get(Account.CLOSED_DATE));
    if (closedDate != null) {
      endMonth = Math.min(Month.getMonthId(closedDate), endMonth);
    }

    while (startMonth <= endMonth) {
      GlobList globs = GlobList.of(indexOnDeferredCardDay.findByIndex(DeferredCardDate.MONTH, startMonth).getGlobs());
      if (globs.isEmpty()) {
        repository.create(DeferredCardDate.TYPE,
                          value(DeferredCardDate.ACCOUNT, accountId),
                          value(DeferredCardDate.MONTH, startMonth),
                          value(DeferredCardDate.DAY, Month.getDay(account.get(Account.DEFERRED_DEBIT_DAY), startMonth)));
      }
      else {
        deferredCardDays.remove(globs.getFirst());
      }
      startMonth = Month.next(startMonth);
    }

    repository.deleteGlobs(deferredCardDays);

    GlobList newDeferredCardDays = GlobList.of(indexOnDeferredCardDay.getGlobs());

    // on met a jour le jour de chaque mois
    ReadOnlyGlobRepository.MultiFieldIndexed seriesIndex = null;
    if (series != null) {
      seriesIndex = repository.findByIndex(Transaction.SERIES_INDEX, Transaction.SERIES, series.get(Series.ID));
    }
    for (Glob deferredCardDay : newDeferredCardDays) {
      if (seriesIndex != null) {
        Glob transaction = GlobList.of(seriesIndex.findByIndex(Transaction.POSITION_MONTH,
                                                   deferredCardDay.get(DeferredCardDate.MONTH)).getGlobs()).getFirst();
        if (transaction != null) {
          repository.update(deferredCardDay.getKey(), DeferredCardDate.DAY, transaction.get(Transaction.BANK_DAY));
        }
        else {
          repository.update(deferredCardDay.getKey(), DeferredCardDate.DAY,
                            Month.getDay(account.get(Account.DEFERRED_DEBIT_DAY), deferredCardDay.get(DeferredCardDate.MONTH)));
        }
      }
      else {
        repository.update(deferredCardDay.getKey(), DeferredCardDate.DAY,
                          Month.getDay(account.get(Account.DEFERRED_DEBIT_DAY), deferredCardDay.get(DeferredCardDate.MONTH)));
      }
    }
  }
}
