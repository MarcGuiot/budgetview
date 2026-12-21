package com.budgetview.desktop.series;
import org.globsframework.ui.model.*;
import org.globsframework.ui.model.utils.*;

import org.globsframework.support.GlobRepositories;
import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;
import org.globsframework.support.FieldValuesChangeSetVisitor;
import org.globsframework.model.*;
import org.globsframework.model.utils.*;
import java.util.function.Predicate;
import com.budgetview.desktop.accounts.actions.CreateAccountAction;
import com.budgetview.desktop.accounts.utils.AccountMatchers;
import com.budgetview.desktop.actions.SelectCardAction;
import com.budgetview.desktop.components.MonthRangeBound;
import com.budgetview.desktop.components.dialogs.PicsouDialog;
import com.budgetview.desktop.components.tips.ErrorTip;
import com.budgetview.desktop.series.edition.MonthCheckBoxUpdater;
import com.budgetview.desktop.series.edition.SelectStartEndDateAction;
import com.budgetview.desktop.series.edition.SeriesForecastPanel;
import com.budgetview.desktop.series.subseries.SubSeriesEditionPanel;
import com.budgetview.desktop.series.utils.SeriesDeletionHandler;
import com.budgetview.model.*;
import com.budgetview.model.util.AmountMap;
import com.budgetview.shared.model.AccountType;
import com.budgetview.shared.model.BudgetArea;
import com.budgetview.triggers.AutomaticSeriesBudgetTrigger;
import com.budgetview.triggers.SeriesBudgetTrigger;
import com.budgetview.utils.Lang;
import org.globsframework.gui.GlobSelection;
import org.globsframework.gui.GlobSelectionListener;
import org.globsframework.gui.GlobsPanelBuilder;
import org.globsframework.gui.SelectionService;
import org.globsframework.gui.editors.GlobLinkComboEditor;
import org.globsframework.gui.editors.GlobMultiLineTextEditor;
import org.globsframework.gui.editors.GlobTextEditor;
import org.globsframework.gui.splits.PanelBuilder;
import org.globsframework.gui.splits.layout.CardHandler;
import org.globsframework.gui.splits.repeat.RepeatComponentFactory;
import org.globsframework.gui.splits.utils.GuiUtils;
import org.globsframework.gui.views.GlobLabelView;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.*;
import org.globsframework.ui.model.repository.LocalGlobRepository;
import org.globsframework.ui.model.repository.LocalGlobRepositoryBuilder;
import org.globsframework.core.model.utils.*;
import org.globsframework.core.utils.Ref;
import org.globsframework.core.utils.Strings;
import org.globsframework.core.directory.DefaultDirectory;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;

import static org.globsframework.core.model.FieldValue.value;
import static org.globsframework.core.model.utils.GlobMatchers.*;

public class SeriesEditionDialog {
  private BudgetArea budgetArea;
  private LocalGlobRepository localRepository;
  private Directory localDirectory;
  private SelectionService selectionService;
  private GlobRepository repository;
  private Directory directory;
  private PicsouDialog dialog;

  private Glob currentSeries;
  private Integer lastSelectedSubSeriesId;
  private Set<Integer> currentMonthIds = Collections.emptySet();

  private JLabel titleLabel;
  private SeriesEditionDialog.ValidateAction okAction = new ValidateAction();
  private SelectStartEndDateAction startDateAction;
  private JLabel endDateLabel = new JLabel();
  private SelectStartEndDateAction endDateAction;
  private SelectStartEndDateAction singleMonthChooserAction;
  private GlobTextEditor nameEditor;
  private JPanel monthSelectionPanel;
  private Key createdSeries;
  private SeriesAmountEditionPanel amountEditionPanel;
  private GlobList selectedTransactions = new EmptyGlobList();
  private GlobLinkComboEditor fromAccountsCombo;
  private GlobLinkComboEditor toAccountCombo;
  private GlobLinkComboEditor targetAccountCombo;
  private JLabel targetAccountLabel;
  private Boolean isAutomatic = false;
  private JComboBox dayChooser;
  private CardHandler monthSelectionCards;
  private JLabel savingsMessage;
  private SubSeriesEditionPanel subSeriesEditionPanel;
  private SeriesForecastPanel forecastPanel;
  private Predicate<Glob> accountFilter;
  private GlobLinkComboEditor budgetAreaCombo;
  private CardHandler cards;

  private static Set<Integer> CHANGEABLE_BUDGET_AREAS =
    new HashSet<Integer>(Arrays.asList(BudgetArea.VARIABLE.getId(), BudgetArea.RECURRING.getId(), BudgetArea.EXTRAS.getId()));

  public SeriesEditionDialog(final GlobRepository repository, Directory directory) {
    this(directory.get(JFrame.class), repository, directory);
  }

  public SeriesEditionDialog(Window parent, final GlobRepository repository, Directory directory) {
    this.repository = repository;
    this.directory = directory;

    localRepository = LocalGlobRepositoryBuilder.init(repository)
      .copy(BudgetArea.TYPE, Month.TYPE, CurrentMonth.TYPE,
            ProfileType.TYPE, Account.TYPE, SubSeries.TYPE,
            Bank.TYPE, BankEntity.TYPE, AccountUpdateMode.TYPE, DayOfMonth.TYPE)
      .get();

    localRepository.addTrigger(new SingleMonthProfileTypeUpdater());
    localRepository.addTrigger(new ResetAllBudgetIfInAutomaticAndNoneAccountAreImported());
    addSeriesCreationTriggers(localRepository, new ProfileTypeSeriesTrigger.UserMonth() {
      public Set<Integer> getMonthWithTransaction() {
        return selectedTransactions.getSortedSet(Transaction.BUDGET_MONTH);
      }
    }, repository);
    localRepository.addChangeListener(new ProfileTypeChangeListener());

    localRepository.addChangeListener(new ChangeSetListener() {
      public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
        if (currentSeries == null) {
          return;
        }
        if (changeSet.containsChanges(currentSeries.getKey())) {
          FieldValues previousValue = changeSet.getPreviousValues(currentSeries.getKey());
          if (previousValue.contains(Series.IS_AUTOMATIC)) {
            isAutomatic = currentSeries.get(Series.IS_AUTOMATIC);
          }
          if (previousValue.contains(Series.PROFILE_TYPE)) {
            if (previousValue.get(Series.PROFILE_TYPE).equals(ProfileType.IRREGULAR.getId())) {
              repository.update(currentSeries.getKey(), Series.IS_AUTOMATIC, isAutomatic);
            }
            else if (currentSeries.get(Series.PROFILE_TYPE).equals(ProfileType.IRREGULAR.getId())) {
              repository.update(currentSeries.getKey(), Series.IS_AUTOMATIC, false);
            }
          }
        }
      }

      public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
        currentSeries = null;
        selectionService.clear(Series.TYPE);
      }
    });

    selectionService = new SelectionService();
    selectionService.track(localRepository);
    localDirectory = new DefaultDirectory(directory);
    localDirectory.add(selectionService);

    dialog = PicsouDialog.create(this, parent, directory);

    GlobsPanelBuilder builder = new GlobsPanelBuilder(SeriesEditionDialog.class,
                                                      "/layout/series/seriesEditionDialog.splits",
                                                      localRepository, localDirectory);

    cards = builder.addCardHandler("cards");
    titleLabel = builder.add("title", new JLabel("SeriesEditionDialog")).getComponent();

    nameEditor = builder.addEditor("nameField", Series.NAME).setNotifyOnKeyPressed(true);
    nameEditor.getComponent().addActionListener(okAction);

    final GlobMultiLineTextEditor descriptionField = builder.addMultiLineEditor("descriptionField", Series.DESCRIPTION);
    descriptionField.setNotifyOnKeyPressed(true);

    accountFilter = createAccountFilter();

    targetAccountCombo = GlobLinkComboEditor.init(Series.TARGET_ACCOUNT_LINK, localRepository, localDirectory)
      .setFilter(AccountMatchers.userOrSummaryMainAccounts())
      .setShowEmptyOption(false);
    builder.add("targetAccountCombo", targetAccountCombo);
    targetAccountCombo.setVisible(false);

    targetAccountLabel = GlobLabelView.init(Series.TARGET_ACCOUNT_LINK, localRepository, localDirectory)
      .getComponent();
    builder.add("targetAccountLabel", targetAccountLabel);
    targetAccountLabel.setVisible(false);

    fromAccountsCombo = GlobLinkComboEditor.init(Series.FROM_ACCOUNT_LINK, localRepository, localDirectory)
      .setShowEmptyOption(false)
      .setFilter(accountFilter);
    builder.add("fromAccount", fromAccountsCombo);

    toAccountCombo = GlobLinkComboEditor.init(Series.TO_ACCOUNT_LINK, localRepository, localDirectory)
      .setShowEmptyOption(false)
      .setFilter(accountFilter);
    builder.add("toAccount", toAccountCombo);

    CreateAccountAction action = new CreateAccountAction(AccountType.MAIN, localRepository, directory, dialog);
    builder.add("createAccount", action);

    savingsMessage = new JLabel(Lang.get("seriesEdition.savingsMessagesError"));
    builder.add("savingsMessage", savingsMessage);

    Integer[] days = new Integer[31];
    for (int i = 0; i < days.length; i++) {
      days[i] = i + 1;
    }
    dayChooser = new JComboBox(days);
    dayChooser.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (currentSeries != null) {
          localRepository.update(currentSeries.getKey(), Series.DAY, dayChooser.getSelectedItem());
        }
      }
    });
    builder.add("dayChooser", dayChooser);

    GlobLinkComboEditor profileTypeCombo =
      GlobLinkComboEditor.init(Series.PROFILE_TYPE_LINK, localRepository, localDirectory)
        .setShowEmptyOption(false)
        .setComparator(new Comparator<Glob>() {
          public int compare(Glob o1, Glob o2) {
            return ProfileType.get(o1.get(ProfileType.ID)).getOrder()
              .compareTo(ProfileType.get(o2.get(ProfileType.ID)).getOrder());
          }
        });
    builder.add("profileCombo", profileTypeCombo);

    monthSelectionPanel = new JPanel();
    builder.add("monthSelectionPanel", monthSelectionPanel);

    monthSelectionCards = builder.addCardHandler("monthSelection");
    registerDateRangeComponents(builder);
    registerSingleMonthComponents(builder);

    amountEditionPanel = new SeriesAmountEditionPanel(localRepository, localDirectory);
    amountEditionPanel.setOkAction(okAction);
    JPanel seriesBudgetPanel = amountEditionPanel.getPanel();
    builder.add("seriesAmountEditionPanel", seriesBudgetPanel);

    selectionService.addListener(new GlobSelectionListener() {
      public void selectionUpdated(GlobSelection selection) {
        setCurrentSeries(selectionService.getSelection(Series.TYPE).getFirst());
        if (currentSeries != null) {
          boolean isSavingsSeries = currentSeries.get(Series.BUDGET_AREA).equals(BudgetArea.TRANSFER.getId());
          fromAccountsCombo.setVisible(isSavingsSeries);
          toAccountCombo.setVisible(isSavingsSeries);
          dayChooser.setSelectedItem(currentSeries.get(Series.DAY));
          Glob fromAccount = repository.findLinkTarget(currentSeries, Series.FROM_ACCOUNT_LINK);
          Glob toAccount = repository.findLinkTarget(currentSeries, Series.TO_ACCOUNT_LINK);
          boolean noneImported = Account.areNoneImported(fromAccount, toAccount);
          dayChooser.setVisible(noneImported);
          savingsMessage.setVisible(!Series.isValid(currentSeries));
          okAction.setEnabled(Series.isValid(currentSeries));
        }
        updateTargetAccount();
        updateDateSelectors();
        updateMonthChooser();
        updateMonthSelectionCard();
        updateBudgetAreaCombo();
      }
    }, Series.TYPE);

    localRepository.addChangeListener(new DefaultChangeSetListener() {
      public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
        updateDateSelectors();
        updateMonthChooser();
        updateTargetAccount();
      }
    });

    builder.addRepeat("monthRepeat", Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12),
                      new RepeatComponentFactory<Integer>() {
                        public void registerComponents(PanelBuilder cellBuilder, final Integer monthIndex) {
                          cellBuilder.add("monthLabel", new JLabel(Month.getShortMonthLabel(monthIndex)));
                          MonthCheckBoxUpdater updater = new MonthCheckBoxUpdater(monthIndex, localRepository, selectionService);
                          cellBuilder.add("monthSelector", updater.getCheckBox());
                          localRepository.addChangeListener(updater);
                        }
                      });

    budgetAreaCombo = builder.addComboEditor("budgetAreaChooser", Series.BUDGET_AREA_LINK)
      .setShowEmptyOption(false)
      .setFilter(GlobMatchers.contained(BudgetArea.ID, CHANGEABLE_BUDGET_AREAS))
      .setComparator(new GlobFieldComparator(BudgetArea.ID));

    subSeriesEditionPanel = new SubSeriesEditionPanel(localRepository, localDirectory, dialog);
    builder.add("subSeriesEditionPanel", subSeriesEditionPanel.getPanel());

    forecastPanel = new SeriesForecastPanel(localRepository, localDirectory);
    builder.add("forecastPanel", forecastPanel.getPanel());

    builder.add("backToMain", new SelectCardAction(Lang.get("seriesEdition.backToMain"), cards, "main"));
    builder.add("showDescription", new SelectCardAction(Lang.get("seriesEdition.showDescription"), cards, "description") {
      protected void postSelect() {
        descriptionField.getComponent().requestFocus();
      }
    });
    builder.add("showSubSeries", new SelectCardAction(Lang.get("seriesEdition.showSubSeries"), cards, "subseries") {
      protected void postSelect() {
        subSeriesEditionPanel.select();
      }
    });
    builder.add("delete", new DeleteAction());

    localRepository.addChangeListener(new OkButtonUpdater());

    JPanel panel = builder.load();
    dialog.addPanelWithButtons(panel, okAction, new CancelAction());
  }

  public static Predicate<Glob> createAccountFilter() {
    return or(fieldEquals(Account.ID, Account.EXTERNAL_ACCOUNT_ID),
              not(contained(Account.ID, Account.SUMMARY_ACCOUNT_IDS)));
  }

  private void updateBudgetAreaCombo() {
    budgetAreaCombo.setVisible((budgetArea != null) && CHANGEABLE_BUDGET_AREAS.contains(budgetArea.getId()));
  }

  public static void addSeriesCreationTriggers(GlobRepository repository,
                                               final ProfileTypeSeriesTrigger.UserMonth userMonth,
                                               GlobRepository parentRepository) {
    repository.addTrigger(new ProfileTypeSeriesTrigger(userMonth));
    repository.addTrigger(new AutomaticSeriesBudgetTrigger());
    repository.addTrigger(new SeriesBudgetTrigger(parentRepository));
  }

  private void updateMonthChooser() {
    if (currentSeries != null) {
      ProfileType profileType = ProfileType.get(currentSeries.get(Series.PROFILE_TYPE));
      monthSelectionPanel.setVisible(profileType.getMonthStep() != -1);
    }
    else {
      monthSelectionPanel.setVisible(false);
    }
  }

  private void updateTargetAccount() {
    if (currentSeries == null) {
      return;
    }
    if (budgetArea == BudgetArea.TRANSFER) {
      targetAccountCombo.setVisible(false);
      targetAccountLabel.setVisible(false);
    }
    else {
      Set<Integer> accountIds = Series.getRealTransactions(currentSeries.get(Series.ID), selectedTransactions, repository).getValueSet(Transaction.ACCOUNT);
      Account.filterOutDeferred(accountIds, localRepository);
      if (accountIds.size() > 1) {
        targetAccountCombo.setVisible(false);
        targetAccountLabel.setVisible(true);
      }
      else if ((accountIds.size() == 1)) {
        Integer accountId = getTargetAccountForCreation(accountIds);
        if (Account.isSavings(accountId, localRepository)) {
          targetAccountCombo.setFilter(GlobMatchers.fieldEquals(Account.ID, accountId));
          targetAccountCombo.setVisible(false);
          targetAccountLabel.setVisible(true);
        }
        else {
          targetAccountCombo.setFilter(AccountMatchers.userOrSummaryMainAccounts(accountIds.iterator().next()));
          targetAccountCombo.setVisible(true);
          targetAccountLabel.setVisible(false);
        }
      }
      else {
        targetAccountCombo.setFilter(AccountMatchers.userOrSummaryMainAccounts());
        targetAccountCombo.setVisible(true);
        targetAccountLabel.setVisible(false);
      }
    }
    GuiUtils.revalidate(targetAccountCombo.getComponent());
  }

  private void registerDateRangeComponents(GlobsPanelBuilder builder) {

    startDateAction = new SelectStartEndDateAction(Series.FIRST_MONTH, MonthRangeBound.LOWER,
                                                   dialog, localRepository, localDirectory) {
      protected Integer getMonthLimit() {
        GlobList transactions =
          GlobList.of(localRepository.findByIndex(Transaction.SERIES_INDEX, Transaction.SERIES, currentSeries.get(Series.ID))
            .getGlobs())
            .filterSelf(isFalse(Transaction.PLANNED), localRepository)
            .sort(Transaction.BUDGET_MONTH);
        Glob firstMonth = transactions.getFirst();
        if (firstMonth == null) {
          return currentSeries.get(Series.LAST_MONTH);
        }
        if (currentSeries.get(Series.LAST_MONTH) != null) {
          return Math.min(firstMonth.get(Transaction.BUDGET_MONTH), currentSeries.get(Series.LAST_MONTH));
        }
        return firstMonth.get(Transaction.BUDGET_MONTH);
      }

      protected void processValue(Integer monthId) {
        if (monthId == null) {
          putValue(Action.NAME, Lang.get("seriesEdition.begin.none"));
          return;
        }
        putValue(Action.NAME, Month.getFullMonthLabelWith4DigitYear(monthId, false).toLowerCase());
      }
    };
    builder.add("seriesStartDateChooser", startDateAction);

    builder.add("seriesEndDateLabel", endDateLabel);
    endDateAction = new SelectStartEndDateAction(Series.LAST_MONTH, MonthRangeBound.UPPER,
                                                 dialog, localRepository, localDirectory) {
      protected Integer getMonthLimit() {
        GlobList transactions =
          GlobList.of(localRepository.findByIndex(Transaction.SERIES_INDEX, Transaction.SERIES, currentSeries.get(Series.ID))
            .getGlobs())
            .sort(Transaction.BUDGET_MONTH);
        Glob lastMonth = transactions.getLast();
        if (lastMonth == null) {
          return currentSeries.get(Series.FIRST_MONTH);
        }
        if (currentSeries.get(Series.FIRST_MONTH) != null) {
          return Math.max(lastMonth.get(Transaction.BUDGET_MONTH), currentSeries.get(Series.FIRST_MONTH));
        }
        return lastMonth.get(Transaction.BUDGET_MONTH);
      }

      protected void processValue(Integer monthId) {
        if (monthId == null) {
          putValue(Action.NAME, Lang.get("seriesEdition.end.none"));
          endDateLabel.setText(Lang.get("seriesEdition.end.label.none"));
          return;
        }
        putValue(Action.NAME, Month.getFullMonthLabelWith4DigitYear(monthId, false).toLowerCase());
        endDateLabel.setText(Lang.get("seriesEdition.end.label.selected"));
      }
    };
    builder.add("seriesEndDateChooser", endDateAction);
  }

  private void registerSingleMonthComponents(GlobsPanelBuilder builder) {

    singleMonthChooserAction = new SelectStartEndDateAction(Series.FIRST_MONTH, MonthRangeBound.NONE,
                                                            dialog, localRepository, localDirectory) {
      protected Integer getMonthLimit() {
        return null;
      }

      protected void processValue(Integer monthId) {
        if (monthId == null) {
          putValue(Action.NAME, Lang.get("seriesEdition.singleMonth.none"));
          return;
        }
        putValue(Action.NAME, Month.getFullMonthLabelWith4DigitYear(monthId, false).toLowerCase());
      }
    };
    builder.add("singleMonthChooser", singleMonthChooserAction);
  }

  private void updateDateSelectors() {
    startDateAction.setCurrentSeries(currentSeries);
    endDateAction.setCurrentSeries(currentSeries);
    singleMonthChooserAction.setCurrentSeries(currentSeries);
  }

  private void resetSeries() {
    amountEditionPanel.clear();
  }

  public void show(Glob series, Set<Integer> monthIds) {
    resetSeries();
    retrieveAssociatedTransactions(series);
    try {
      localRepository.startChangeSet();
      localRepository.rollback();
      initBudgetAreaSeries(BudgetArea.get(series.get(Series.BUDGET_AREA)), new Ref<Integer>(), new Ref<Integer>(), Collections.<Integer>emptySet());
    }
    finally {
      localRepository.completeChangeSet();
    }
    doShow(monthIds, localRepository.get(series.getKey()), false, false);
  }

  public Key showNewSeries(GlobList transactions, GlobList selectedMonths, BudgetArea budgetArea, FieldValue... forcedValues) {
    resetSeries();
    selectedTransactions = transactions;
    Set<Integer> accounts = transactions.getValueSet(Transaction.ACCOUNT);
    Glob newSeries;
    try {
      localRepository.startChangeSet();
      localRepository.rollback();

      this.budgetArea = budgetArea;
      Ref<Integer> fromAccount = new Ref<Integer>();
      Ref<Integer> toAccount = new Ref<Integer>();
      initBudgetAreaSeries(budgetArea, fromAccount, toAccount, accounts);

      String label;
      if (!transactions.isEmpty() && budgetArea == BudgetArea.RECURRING
          && !transactions.get(0).get(Transaction.TRANSACTION_TYPE).equals(TransactionType.CHECK.getId())) {
        Glob firstTransaction = transactions.get(0);
        label = Transaction.anonymise(firstTransaction.get(Transaction.LABEL));
      }
      else {
        label = Lang.get("seriesEdition.newSeries");
      }

      SortedSet<Integer> days = transactions.getSortedSet(Transaction.DAY);
      Integer day = days.isEmpty() ? 1 : days.last();
      newSeries = createSeries(label, day, fromAccount.get(), toAccount.get(), accounts, forcedValues);
    }
    finally {
      localRepository.completeChangeSet();
    }
    if (budgetArea == BudgetArea.EXTRAS) {
      initExtraBudgetAmounts(newSeries, transactions);
    }
    this.createdSeries = null;
    doShow(selectedMonths.getValueSet(Month.ID), newSeries, true, true);
    return this.createdSeries;
  }

  private void retrieveAssociatedTransactions(Glob series) {
    selectedTransactions = GlobList.of(repository.findByIndex(Transaction.SERIES_INDEX, Transaction.SERIES, series.get(Series.ID)).getGlobs());
    Integer mirrorId = series.get(Series.MIRROR_SERIES);
    if (mirrorId != null) {
      selectedTransactions.addAll(repository.findByIndex(Transaction.SERIES_INDEX, Transaction.SERIES, mirrorId).getGlobs());
    }
    selectedTransactions.removeAll(or(isTrue(Transaction.PLANNED)), repository);
  }

  private void initExtraBudgetAmounts(Glob createdSeries, GlobList transactions) {
    AmountMap amounts = new AmountMap();
    for (Glob transaction : transactions) {
      amounts.add(transaction.get(Transaction.MONTH),
                  transaction.get(Transaction.AMOUNT));
    }

    Integer seriesId = createdSeries.get(Series.ID);
    localRepository.startChangeSet();
    try {
      for (Map.Entry<Integer, Double> entry : amounts.entrySet()) {
        Glob budget = SeriesBudget.findOrCreate(seriesId, entry.getKey(), localRepository);
        localRepository.update(budget.getKey(),
                               value(SeriesBudget.ACTIVE, true),
                               value(SeriesBudget.ACTUAL_AMOUNT, entry.getValue()),
                               value(SeriesBudget.PLANNED_AMOUNT, entry.getValue()));
      }
    }
    finally {
      localRepository.completeChangeSet();
    }
  }

  private Glob createSeries(String label, Integer day, Integer fromAccountId, Integer toAccountId, Set<Integer> accounts, FieldValue... forcedValues) {
    FieldValuesBuilder values =
      FieldValuesBuilder.init(value(Series.BUDGET_AREA, budgetArea.getId()),
                              value(Series.INITIAL_AMOUNT, null),
                              value(Series.NAME, label),
                              value(Series.DAY, day),
                              value(Series.IS_AUTOMATIC, budgetArea.isAutomatic()),
                              value(Series.JANUARY, true),
                              value(Series.FEBRUARY, true),
                              value(Series.MARCH, true),
                              value(Series.APRIL, true),
                              value(Series.MAY, true),
                              value(Series.JUNE, true),
                              value(Series.JULY, true),
                              value(Series.AUGUST, true),
                              value(Series.SEPTEMBER, true),
                              value(Series.OCTOBER, true),
                              value(Series.NOVEMBER, true),
                              value(Series.DECEMBER, true));
    if (fromAccountId != null) {
      values.set(value(Series.FROM_ACCOUNT, fromAccountId));
      if (budgetArea != BudgetArea.TRANSFER) {
        values.set(value(Series.TARGET_ACCOUNT, Account.MAIN_SUMMARY_ACCOUNT_ID));
      }
      else {
        values.set(value(Series.TARGET_ACCOUNT, fromAccountId));
      }
    }
    else if (budgetArea != BudgetArea.TRANSFER) {
      values.set(value(Series.TARGET_ACCOUNT, getTargetAccountForCreation(accounts)));
    }
    if (toAccountId != null) {
      values.set(value(Series.TO_ACCOUNT, toAccountId));
    }
    if (budgetArea == BudgetArea.EXTRAS) {
      values.set(Series.IS_AUTOMATIC, false);
      values.set(Series.PROFILE_TYPE, ProfileType.IRREGULAR.getId());
    }

    values.set(forcedValues);

    return localRepository.create(Series.TYPE, values.toArray());
  }

  private Integer getTargetAccountForCreation(Set<Integer> accounts) {
    for (Integer accountId : accounts) {
      if (Account.isSavings(accountId, localRepository)) {
        return accountId;
      }
    }
    return Account.MAIN_SUMMARY_ACCOUNT_ID;
  }

  private void initBudgetAreaSeries(BudgetArea budgetArea, Ref<Integer> fromAccount, Ref<Integer> toAccount, Set<Integer> accounts) {
    this.budgetArea = budgetArea;

    loadSeries(localRepository, repository);

    if (budgetArea != BudgetArea.TRANSFER) {
      return;
    }

    Set<Integer> positiveAccounts = new HashSet<Integer>();
    Set<Integer> negativeAccounts = new HashSet<Integer>();
    for (Glob transaction : selectedTransactions) {
      Integer accountId = transaction.get(Transaction.ACCOUNT);
      if (transaction.get(Transaction.AMOUNT) >= 0) {
        positiveAccounts.add(accountId);
      }
      else {
        negativeAccounts.add(accountId);
      }
    }
    if (positiveAccounts.size() == 1) {
      toAccountCombo
        .setFilter(fieldEquals(Account.ID, positiveAccounts.iterator().next()));
      toAccount.set(positiveAccounts.iterator().next());
    }
    else {
      if (negativeAccounts.size() == 1) {
        toAccountCombo.setFilter(
          and(accountFilter,
              not(fieldEquals(Account.ID, negativeAccounts.iterator().next()))));
      }
      else {
        toAccountCombo.setFilter(accountFilter);
      }
    }
    if (negativeAccounts.size() == 1) {
      fromAccountsCombo
        .setFilter(fieldEquals(Account.ID, negativeAccounts.iterator().next()));
      fromAccount.set(negativeAccounts.iterator().next());
    }
    else {
      if (positiveAccounts.size() == 1) {
        fromAccountsCombo.setFilter(
          and(accountFilter,
              not(fieldEquals(Account.ID, positiveAccounts.iterator().next()))));
      }
      else {
        fromAccountsCombo.setFilter(accountFilter);
      }
    }
  }

  public static void loadSeries(LocalGlobRepository localRepository, GlobRepository repository) {
    GlobList seriesList =
      GlobList.of(repository.getAll(Series.TYPE, not(fieldEquals(Series.BUDGET_AREA, BudgetArea.UNCATEGORIZED.getId()))));

    GlobList globsToLoad = new GlobList();
    for (Glob series : seriesList) {
      globsToLoad.add(series);
      globsToLoad.addAll(repository.findByIndex(SeriesBudget.SERIES_INDEX, SeriesBudget.SERIES,
                                                series.get(Series.ID)).getGlobs());
      ReadOnlyGlobRepository.MultiFieldIndexed index =
        repository.findByIndex(Transaction.SERIES_INDEX, Transaction.SERIES, series.get(Series.ID));
      globsToLoad.addAll(GlobList.of(index.getGlobs()).filterSelf(isFalse(Transaction.PLANNED), repository));
    }
    GlobRepositories.reset(localRepository, globsToLoad, SeriesBudget.TYPE, Series.TYPE, Transaction.TYPE);
  }

  private void doShow(Set<Integer> monthIds, Glob series, boolean creation, final Boolean selectName) {
    setCurrentSeries(series);
    this.currentMonthIds = new TreeSet<Integer>(monthIds);
    this.lastSelectedSubSeriesId = null;
    amountEditionPanel.selectMonths(monthIds);
    amountEditionPanel.setCurrentSeries(currentSeries.getKey(), creation);
    selectionService.select(currentSeries);
    updateMonthSelectionCard();

    cards.show("main");

    titleLabel.setText(Lang.get("seriesEdition.title." + (creation ? "creation" : "edition")));

    dialog.pack();

    SwingUtilities.invokeLater(new Runnable() {
      public void run() {
        if (selectName != null) {
          if (selectName) {
            GuiUtils.selectAndRequestFocus(nameEditor.getComponent());
          }
          else {
            amountEditionPanel.selectAmountEditor();
          }
        }
      }
    });

    GuiUtils.showCentered(dialog);
  }

  private void updateMonthSelectionCard() {
    if (currentSeries != null) {
      if (ProfileType.SINGLE_MONTH.getId().equals(currentSeries.get(Series.PROFILE_TYPE))) {
        monthSelectionCards.show("singleMonthSelection");
      }
      else {
        monthSelectionCards.show("monthRangeSelection");
      }
    }
  }

  public void setCurrentSeries(Glob currentSeries) {
    this.currentSeries = currentSeries;
    this.subSeriesEditionPanel.setCurrentSeries(currentSeries);
    this.forecastPanel.setCurrentSeries(currentSeries);
    if (currentSeries != null) {
      isAutomatic = currentSeries.get(Series.IS_AUTOMATIC);
    }
  }

  private Integer getCurrentSubSeriesId() {
    GlobList subSeriesList = selectionService.getSelection(SubSeries.TYPE);
    if (subSeriesList.size() != 1) {
      return null;
    }
    return subSeriesList.getFirst().get(SubSeries.ID);
  }

  public Integer getLastSelectedSubSeriesId() {
    return lastSelectedSubSeriesId;
  }

  private class ValidateAction extends AbstractAction {

    public ValidateAction() {
      super(Lang.get("ok"));
    }

    public void actionPerformed(ActionEvent e) {
      trimNames();
      if (currentSeries != null) {
        createdSeries = currentSeries.getKey();
        lastSelectedSubSeriesId = SeriesEditionDialog.this.getCurrentSubSeriesId();
        if (Strings.isNullOrEmpty(currentSeries.get(Series.NAME))) {
          JTextField component = nameEditor.getComponent();
          ErrorTip.showLeft(component,
                            Lang.get("seriesEdition.emptyNameError"),
                            directory);
          return;
        }
      }
      amountEditionPanel.completeBeforeCommit();
      localRepository.commitChanges(false);
        try {
            localRepository.rollback();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
        dialog.setVisible(false);
    }

    private void trimNames() {
      for (Glob series : localRepository.getAll(Series.TYPE)) {
        String name = series.get(Series.NAME);
        if (name == null) {
          name = "";
        }
        localRepository.update(series.getKey(), Series.NAME, name.trim());
      }
    }
  }

  private class CancelAction extends AbstractAction {
    public CancelAction() {
      super(Lang.get("cancel"));
    }

    public void actionPerformed(ActionEvent e) {
      localRepository.rollback();
      dialog.setVisible(false);
    }
  }

  private class DeleteAction extends AbstractAction {

    public DeleteAction() {
      super(Lang.get("seriesEdition.deleteCurrent"));
    }

    public void actionPerformed(ActionEvent e) {
      SeriesDeletionHandler handler = new SeriesDeletionHandler(dialog,
                                                                localRepository, repository,
                                                                directory, localDirectory, selectionService);
      handler.delete(currentSeries, true, false);
    }
  }

  private class OkButtonUpdater extends DefaultChangeSetListener {
    public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
      if (changeSet.containsChanges(Series.TYPE)) {
        update(repository);
      }
    }

    public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
      update(repository);
    }

    private void update(GlobRepository repository) {
      GlobList allSeries = GlobList.of(repository.getAll(Series.TYPE));
      for (Glob series : allSeries) {
        if (!Series.isValid(series)) {
          okAction.setEnabled(false);
          return;
        }
      }
      okAction.setEnabled(true);
    }
  }

  private class ProfileTypeChangeListener extends DefaultChangeSetListener {
    public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
      changeSet.safeAccept(Series.TYPE, new DefaultFieldValuesChangeSetVisitor() {
        public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
          Glob series = repository.get(key);
          if (!values.contains(Series.PROFILE_TYPE)) {
            return;
          }

          if (values.get(Series.PROFILE_TYPE).equals(ProfileType.IRREGULAR.getId())
              && (values.contains(Series.IS_AUTOMATIC) || series.isTrue(Series.IS_AUTOMATIC))) {
            // le trigger de passage en automatique peut ne pas etre encore appelle
            GlobList seriesBudgets =
              GlobList.of(repository.getAll(SeriesBudget.TYPE, fieldEquals(SeriesBudget.SERIES, series.get(Series.ID))));
            Glob currentMonth = repository.get(CurrentMonth.KEY);
            for (Glob budget : seriesBudgets) {
              if (budget.get(SeriesBudget.MONTH) > currentMonth.get(CurrentMonth.LAST_TRANSACTION_MONTH)) {
                repository.update(budget.getKey(),
                                  value(SeriesBudget.PLANNED_AMOUNT, 0.0),
                                  value(SeriesBudget.ACTUAL_AMOUNT, null));
              }
            }
          }
        }
      });
    }
  }

  private void alignFirstAndLastMonth(Key seriesKey, Glob series, GlobRepository repository) {
    Integer firstMonth = currentMonthIds.iterator().next();
    if (series.get(Series.FIRST_MONTH) == null) {
      repository.update(seriesKey, Series.FIRST_MONTH, firstMonth);
    }
    repository.update(seriesKey, Series.LAST_MONTH, series.get(Series.FIRST_MONTH));
    repository.update(seriesKey, Series.getMonthField(series.get(Series.FIRST_MONTH)), true);
  }

  private class SingleMonthProfileTypeUpdater extends DefaultChangeSetListener {
    public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
      changeSet.safeAccept(Series.TYPE, new DefaultFieldValuesChangeSetVisitor() {
        public void visitUpdate(Key seriesKey, FieldValuesWithPrevious values) throws Exception {
          Glob series = repository.get(seriesKey);
          if (values.contains(Series.PROFILE_TYPE) &&
              values.get(Series.PROFILE_TYPE).equals(ProfileType.SINGLE_MONTH.getId())) {
            alignFirstAndLastMonth(seriesKey, series, repository);
          }
          if (series.get(Series.PROFILE_TYPE).equals(ProfileType.SINGLE_MONTH.getId())
              && (values.contains(Series.FIRST_MONTH) ||
                  values.contains(Series.LAST_MONTH))) {
            alignFirstAndLastMonth(seriesKey, series, repository);
          }
          if (values.contains(Series.PROFILE_TYPE)) {
            updateMonthSelectionCard();
          }
        }
      });
    }
  }

  private class ResetAllBudgetIfInAutomaticAndNoneAccountAreImported extends AbstractChangeSetListener {
    public void globsChanged(ChangeSet changeSet, final GlobRepository repository) {
      changeSet.safeAccept(Series.TYPE, new FieldValuesChangeSetVisitor() {
        public void visitCreation(Key key, FieldValues values) throws Exception {
        }

        public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
          if (values.contains(Series.TO_ACCOUNT) || values.contains(Series.FROM_ACCOUNT)) {
            Glob series = repository.get(key);
            Glob fromAccount = repository.findLinkTarget(series, Series.FROM_ACCOUNT_LINK);
            Glob toAccount = repository.findLinkTarget(series, Series.TO_ACCOUNT_LINK);
            boolean noneImported = Account.areNoneImported(fromAccount, toAccount);
            SeriesEditionDialog.this.dayChooser.setVisible(noneImported);
            SeriesEditionDialog.this.savingsMessage.setVisible(!Series.isValid(series));
            SeriesEditionDialog.this.okAction.setEnabled(Series.isValid(series));
          }
        }

        public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
        }
      });
    }
  }
}
