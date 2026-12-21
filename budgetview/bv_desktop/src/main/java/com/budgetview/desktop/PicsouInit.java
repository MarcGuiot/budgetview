package com.budgetview.desktop;
import org.globsframework.ui.model.*;

import org.globsframework.ui.model.utils.GlobRepositoryMatchers;
import org.globsframework.support.GlobRepositories;
import org.globsframework.support.GlobConstants;
import org.globsframework.model.*;
import com.budgetview.client.DataAccess;
import com.budgetview.desktop.utils.FirstResetExceptionHandler;
import com.budgetview.desktop.accounts.utils.MonthDay;
import com.budgetview.desktop.backup.BackupService;
import com.budgetview.desktop.browsing.BrowsingService;
import com.budgetview.desktop.model.DesktopModel;
import com.budgetview.desktop.preferences.components.ColorThemeUpdater;
import com.budgetview.desktop.series.view.SeriesWrapperUpdateTrigger;
import com.budgetview.desktop.time.TimeService;
import com.budgetview.desktop.upgrade.triggers.ConfigUpgradeTrigger;
import com.budgetview.desktop.upgrade.triggers.UpgradeTrigger;
import com.budgetview.desktop.utils.AwtExceptionHandler;
import com.budgetview.desktop.utils.datacheck.DataCheckingService;
import com.budgetview.io.importer.ImportService;
import com.budgetview.io.importer.analyzer.TransactionAnalyzerFactory;
import com.budgetview.model.*;
import com.budgetview.model.initial.DefaultSeriesFactory;
import com.budgetview.shared.model.AccountType;
import com.budgetview.triggers.*;
import com.budgetview.triggers.cloud.CloudAccountTrigger;
import com.budgetview.triggers.projects.*;
import com.budgetview.triggers.savings.SavingsUpdateSeriesMirrorTrigger;
import com.budgetview.utils.Lang;
import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.*;
import org.globsframework.ui.model.delta.DefaultChangeSet;
import org.globsframework.ui.model.delta.MutableChangeSet;
import org.globsframework.ui.model.repository.DefaultGlobIdGenerator;
import org.globsframework.ui.model.utils.DefaultChangeSetListener;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.utils.Log;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.exceptions.ExceptionHandler;
import org.globsframework.core.utils.exceptions.InvalidData;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.globsframework.core.model.FieldValue.value;

public class PicsouInit {

  private GlobRepository repository;
  private DataAccess dataAccess;
  private Directory directory;
  private DefaultGlobIdGenerator idGenerator;
  private UpgradeTrigger upgradeTrigger;
  private ServerChangeSetListener changeSetListenerToDb;
  private ExceptionHandler exceptionHandler;

  public static PicsouInit init(DataAccess dataAccess, Directory directory) {
    return new PicsouInit(dataAccess, directory);
  }

  private PicsouInit(DataAccess dataAccess, final Directory directory) {
    this.dataAccess = dataAccess;
    this.directory = directory;

    this.idGenerator = new DefaultGlobIdGenerator();
    this.exceptionHandler = directory.get(ExceptionHandler.class);
    this.repository =
      GlobRepositoryBuilder.init(idGenerator, exceptionHandler)
        .add(GlobConstants.get(directory.get(GlobModel.class)))
        .get();

    // Les champs de licence de User (IS_REGISTERED_USER, LICENSE_ACTIVATION_STATE…) restent dans le modèle pour
    // relire les données de la 5.01, mais plus rien ne les lit ni ne les écrit depuis la 6.0.1.
    repository.findOrCreate(User.KEY);
    repository.findOrCreate(AppVersionInformation.KEY,
                            value(AppVersionInformation.LATEST_AVALAIBLE_JAR_VERSION, Application.JAR_VERSION),
                            value(AppVersionInformation.LATEST_BANK_CONFIG_SOFTWARE_VERSION, Application.BANK_CONFIG_VERSION),
                            value(AppVersionInformation.LATEST_AVALAIBLE_SOFTWARE_VERSION, Application.APPLICATION_VERSION));

    AwtExceptionHandler.setRepository(repository, directory);

    changeSetListenerToDb = new ServerChangeSetListener(dataAccess);
    this.repository.addChangeListener(changeSetListenerToDb);

    upgradeTrigger = new UpgradeTrigger(directory);
    initTriggers(dataAccess, directory, this.repository);
    repository.addTrigger(new SeriesWrapperUpdateTrigger());

    initDirectory(this.repository);

    directory.get(BackupService.class).addPostRestoreTrigger(new BackupService.Trigger() {
      public void process(GlobRepository repository) {
        SignpostStatus.setAllCompleted(repository);
        CloudDesktopUser.unregister(repository);
      }
    });

    initBank(directory);

    ColorThemeUpdater.register(repository, directory);
  }

  private void initBank(Directory directory) {
    directory.get(TransactionAnalyzerFactory.class)
      .load(this.getClass().getClassLoader(), Application.BANK_CONFIG_VERSION, repository, directory);
  }

  public static void initTriggers(DataAccess dataAccess, Directory directory, final GlobRepository repository) {
    repository.addTrigger(new CurrentMonthTrigger());
    repository.addTrigger(new MonthTrigger());
    repository.addTrigger(new AccountInitialPositionTrigger());
    repository.addTrigger(new DeleteInitialSeriesTrigger());
    repository.addTrigger(new DeleteUnusedSeriesGroupTrigger());
    repository.addTrigger(new ProjectTransferAccountChangeTrigger());
    repository.addTrigger(new ProjectToItemTrigger());
    repository.addTrigger(new ProjectItemToAmountGlobalTrigger());
    repository.addTrigger(new ProjectItemToSeriesTrigger());
    repository.addTrigger(new ProjectTransferToSeriesTrigger());
    repository.addTrigger(new ProjectTransferDeletionTrigger());
    repository.addTrigger(new ProjectToSeriesGroupTrigger());
    repository.addTrigger(new ProjectToStatTrigger());
    repository.addTrigger(new ProjectItemToStatTrigger());
    repository.addTrigger(new ProjectItemToSeriesBudgetTrigger());
    repository.addTrigger(new ProjectItemToProjectStatTrigger());
    repository.addTrigger(new SavingsUpdateSeriesMirrorTrigger());
    repository.addTrigger(new SavingsDateActiveBudgetTrigger());
    repository.addTrigger(new UpdateActiveBudgetTrigger());
    repository.addTrigger(new ConfigUpgradeTrigger(directory));
    repository.addTrigger(new SeriesRenameTrigger());
    repository.addTrigger(new AccountGraphTrigger());
    repository.addTrigger(new AccountDeletionTrigger());
    repository.addTrigger(new RealAccountTrigger());
    repository.addTrigger(new AccountSequenceTrigger());
    repository.addTrigger(new SeriesDeletionTrigger());
    repository.addTrigger(new SubSeriesDeletionTrigger());
    repository.addTrigger(new AddOnTrigger());
    repository.addTrigger(new DayTrigger());
    repository.addTrigger(new DeferredAccountTrigger());
    repository.addTrigger(new DeferredCardDayTrigger());
    repository.addTrigger(new DeferredOperationTrigger());
    repository.addTrigger(new DeferredDayChangeTrigger());
    repository.addTrigger(new MonthsToSeriesBudgetTrigger(directory));
    repository.addTrigger(new IrregularSeriesBudgetCreationTrigger());
    repository.addTrigger(new ActualSeriesStatTrigger());
    repository.addTrigger(new PastTransactionUpdateSeriesBudgetTrigger());
    repository.addTrigger(new SeriesShapeTrigger());
    repository.addTrigger(new PlannedTransactionCreationTrigger());
    repository.addTrigger(new UpdateAccountOnTransactionDelete());
    repository.addTrigger(new PositionTrigger());
    repository.addTrigger(new PlannedSeriesStatTrigger());
    repository.addTrigger(new SeriesStatSummaryTrigger());
    repository.addTrigger(new BudgetStatTrigger());
    repository.addTrigger(new AccountWeatherTrigger());
    repository.addTrigger(new SavingsBudgetStatTrigger());
    repository.addTrigger(new SubSeriesStatTrigger());
    repository.addTrigger(new SeriesStatToProjectStatTrigger());
    repository.addTrigger(new SeriesStatToProjectItemStatTrigger());
    repository.addTrigger(new ProjectCategorizationWarningTrigger());
    repository.addTrigger(new SeriesStatForGroupsTrigger());
    repository.addTrigger(new DateFormatTrigger(directory));
    repository.addTrigger(new ProjectPicturesDelectionTrigger());
    repository.addTrigger(new ProjectAccountGraphTrigger());
    repository.addTrigger(new CloudAccountTrigger());
  }

  public PreLoadData loadUserData(String user, boolean useDemoAccount, boolean autoLogin) {
    return new PreLoadData(user, useDemoAccount, autoLogin);
  }

  public void partialReset() {
    GlobList additionalGlobToInsert = additionalGlobToAdd(PicsouInit.this.repository);
    GlobRepositories.reset(repository, GlobList.EMPTY, DesktopModel.getUserSpecificTypes());
    Set<GlobType> types = additionalGlobToInsert.getTypes();
    GlobRepositories.reset(repository, additionalGlobToInsert, types.toArray(new GlobType[types.size()]));
  }

  class PreLoadData {
    MutableChangeSet changeSet;
    GlobList userData;
    private String user;
    private boolean useDemoAccount;
    private GlobType[] typesToReplace;
    boolean autoLogin;

    PreLoadData(String user, boolean useDemoAccount, boolean autoLogin) {
      this.user = user;
      this.useDemoAccount = useDemoAccount;
      this.autoLogin = autoLogin;
      changeSet = new DefaultChangeSet();
      typesToReplace = DesktopModel.getUserSpecificTypes();
      idGenerator.reset(Arrays.asList(typesToReplace));

      userData = dataAccess.getUserData(changeSet, new DataAccess.IdUpdater() {
        public void update(IntegerField field, Integer lastAllocatedId) {
          idGenerator.update(field, lastAllocatedId);
        }
      });
    }

    public void load() {
      GlobList additionalGlobToInsert = additionalGlobToAdd(PicsouInit.this.repository);

      GlobRepositories.reset(repository, GlobList.EMPTY, typesToReplace);
      repository.addTriggerAtFirst(upgradeTrigger);

      try {
        repository.startChangeSet();
        repository.update(User.KEY,
                          value(User.NAME, user),
                          value(User.AUTO_LOGIN, autoLogin),
                          value(User.IS_DEMO_USER, useDemoAccount));
        if (userData.isEmpty()) {
          createTransientDataForNewUser(repository);
          createPersistentDataForNewUser(repository, directory);
          repository.completeChangeSet();
          Set<GlobType> types = additionalGlobToInsert.getTypes();
          GlobRepositories.reset(repository, additionalGlobToInsert, types.toArray(new GlobType[types.size()]));
        }
        else {
          repository.completeChangeSet();
          setFirstReset(true);
          userData.addAll(additionalGlobToInsert);
          try {
            GlobRepositories.reset(repository, userData, typesToReplace);
          }
          catch (Exception e) {
            e.printStackTrace();
            GlobRepository repository =
              GlobRepositoryBuilder.init(idGenerator)
                .add(GlobConstants.get(directory.get(GlobModel.class)))
                .get();
            repository.addChangeListener(changeSetListenerToDb);
            // reload data to lauch the check on saved data
            userData = dataAccess.getUserData(changeSet, new DataAccess.IdUpdater() {
              public void update(IntegerField field, Integer lastAllocatedId) {
                idGenerator.update(field, lastAllocatedId);
              }
            });
            userData.addAll(additionalGlobToInsert);
            GlobRepositories.reset(repository, userData, typesToReplace);
            DataCheckingService dataChecker = new DataCheckingService(repository, directory);
            dataChecker.check(e);

            userData = dataAccess.getUserData(changeSet, new DataAccess.IdUpdater() {
              public void update(IntegerField field, Integer lastAllocatedId) {
                idGenerator.update(field, lastAllocatedId);
              }
            });
            GlobRepositories.reset(PicsouInit.this.repository, GlobList.EMPTY, typesToReplace);
            GlobRepositories.reset(PicsouInit.this.repository, userData, typesToReplace);
          }
        }

        UserPreferences.initMobilePassword(repository, false);

        dataAccess.applyChanges(changeSet, repository);
      }
      catch (Exception e) {
        Log.write("[Init] Error loading errors", e);
        throw new InvalidData(Lang.get("login.data.load.fail"), e);
      }
      finally {
        setFirstReset(false);
        repository.removeTrigger(upgradeTrigger);
        repository.startChangeSet();
        try {
          upgradeTrigger.postProcessing(repository);
        }
        finally {
          repository.completeChangeSet();
        }
      }
      repository.update(AddOns.KEY,
              value(AddOns.ANALYSIS, true),
              value(AddOns.PROJECTS, true),
              value(AddOns.GROUPS, true),
              value(AddOns.EXTRA_RANGE, true)
              );
      repository.update(CurrentMonth.KEY,
                        value(CurrentMonth.CURRENT_MONTH, TimeService.getCurrentMonth()),
                        value(CurrentMonth.CURRENT_DAY, TimeService.getCurrentDay()));
    }
  }

  public static GlobList additionalGlobToAdd(final GlobRepository globRepository) {
    GlobList additionalGlobToInsert = new GlobList();
    for (Glob glob : globRepository.getAll(Bank.TYPE, GlobMatchers.isFalse(Bank.USER_CREATED))) {
      additionalGlobToInsert.add(glob);
    }
    for (Glob glob : globRepository.getAll(BankEntity.TYPE,
                                           GlobRepositoryMatchers.linkTargetFieldEquals(BankEntity.BANK_LINK, Bank.USER_CREATED, Boolean.FALSE, globRepository))) {
      additionalGlobToInsert.add(glob);
    }
    return additionalGlobToInsert;
  }

  private void initDirectory(GlobRepository repository) {
    directory.add(ExecutorService.class, Executors.newCachedThreadPool());
    directory.add(BrowsingService.class, BrowsingService.createService());
    directory.add(TransactionAnalyzerFactory.class, new TransactionAnalyzerFactory(DesktopModel.get()));
    directory.add(ImportService.class, new ImportService());
    directory.add(DataAccess.class, dataAccess);
    directory.add(new BackupService(dataAccess, directory, repository, idGenerator, upgradeTrigger));
  }

  public static void createTransientDataForNewUser(GlobRepository repository) {
    repository.startChangeSet();
    try {
      for (int i = 1; i < 32; i++) {
        repository.findOrCreate(KeyBuilder.create(MonthDay.TYPE, i));
      }
    }
    finally {
      repository.completeChangeSet();
    }

  }

  private void createPersistentDataForNewUser(GlobRepository repository, Directory directory) {

    repository.startChangeSet();
    try {
      repository.findOrCreate(Notes.KEY, value(Notes.TEXT, Lang.get("notes.initial")));
      repository.findOrCreate(UserVersionInformation.KEY,
                              value(UserVersionInformation.CURRENT_JAR_VERSION, Application.JAR_VERSION),
                              value(UserVersionInformation.CURRENT_BANK_CONFIG_VERSION, Application.BANK_CONFIG_VERSION),
                              value(UserVersionInformation.CURRENT_SOFTWARE_VERSION, Application.APPLICATION_VERSION));

      repository.findOrCreate(CurrentMonth.KEY,
                              value(CurrentMonth.LAST_TRANSACTION_DAY, 0),
                              value(CurrentMonth.LAST_TRANSACTION_MONTH, 0),
                              value(CurrentMonth.CURRENT_MONTH, TimeService.getCurrentMonth()),
                              value(CurrentMonth.CURRENT_DAY, TimeService.getCurrentDay()));

      repository.findOrCreate(AddOns.KEY, FieldValue.value(AddOns.EXTRA_RANGE, true),
              FieldValue.value(AddOns.GROUPS, true),
              FieldValue.value(AddOns.PROJECTS, true),
              FieldValue.value(AddOns.ANALYSIS, true));

      repository.findOrCreate(Account.MAIN_SUMMARY_KEY,
                              value(Account.ACCOUNT_TYPE, AccountType.MAIN.getId()),
                              value(Account.IS_IMPORTED_ACCOUNT, true));
      repository.findOrCreate(Account.EXTERNAL_KEY,
                              value(Account.IS_IMPORTED_ACCOUNT, false));
      repository.findOrCreate(Account.SAVINGS_SUMMARY_KEY,
                              value(Account.ACCOUNT_TYPE, AccountType.SAVINGS.getId()));
      repository.findOrCreate(Account.ALL_SUMMARY_KEY,
                              value(Account.ACCOUNT_TYPE, AccountType.MAIN.getId()));

      DefaultSeriesFactory.run(repository, directory);
    }
    finally {
      repository.completeChangeSet();
    }
  }

  private static class ServerChangeSetListener extends DefaultChangeSetListener {
    private DataAccess dataAccess;

    public ServerChangeSetListener(DataAccess dataAccess) {
      this.dataAccess = dataAccess;
    }

    public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
      dataAccess.applyChanges(changeSet, repository);
    }
  }

  public Directory getDirectory() {
    return directory;
  }

  public GlobRepository getRepository() {
    return repository;
  }


  // setFirstReset n'est plus dans l'ExceptionHandler du Globs public
  private void setFirstReset(boolean firstReset) {
    if (exceptionHandler instanceof FirstResetExceptionHandler) {
      ((FirstResetExceptionHandler)exceptionHandler).setFirstReset(firstReset);
    }
  }
}
