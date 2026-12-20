package com.budgetview.utils;

import org.globsframework.support.GlobConstants;
import com.budgetview.model.*;
import com.budgetview.shared.model.BudgetArea;
import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.model.DummyChangeSetListener;
import org.globsframework.model.GlobChecker;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.GlobRepositoryBuilder;
import org.globsframework.utils.ServicesTestCase;

import java.util.Locale;

public abstract class PicsouTestCase extends ServicesTestCase {
  protected GlobRepository repository;
  protected GlobChecker checker;
  protected GlobModel model;
  protected DummyChangeSetListener listener = new DummyChangeSetListener();

  protected void setUp() throws Exception {
    super.setUp();
    Locale.setDefault(Lang.ROOT);
    model = getModel();
    this.directory.add(GlobModel.class, model);
    this.checker = new GlobChecker(model);
    this.repository =
      GlobRepositoryBuilder.init()
        .add(GlobConstants.globs(TransactionType.values()))
        .add(GlobConstants.globs(BudgetArea.values()))
        .add(GlobConstants.globs(ProfileType.values()))
        .add(GlobConstants.globs(AccountCardType.values()))
        .get();

    Account.createSummary(repository);
    repository.addChangeListener(listener);
  }

  protected void tearDown() throws Exception {
    super.tearDown();
    repository = null;
    directory = null;
    model = null;
    listener = null;
  }

  protected GlobModel getModel() {
    return PicsouModel.get();
  }
}
