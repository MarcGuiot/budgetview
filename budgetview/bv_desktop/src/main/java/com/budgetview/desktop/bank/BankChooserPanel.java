package com.budgetview.desktop.bank;

import org.globsframework.model.GlobList;
import java.util.function.Predicate;
import org.globsframework.core.model.Glob;
import com.budgetview.desktop.accounts.utils.AccountMatchers;
import com.budgetview.desktop.bank.actions.AddBankAction;
import com.budgetview.desktop.bank.actions.DeleteBankAction;
import com.budgetview.desktop.bank.actions.EditBankAction;
import com.budgetview.desktop.components.JPopupButton;
import com.budgetview.model.Account;
import com.budgetview.model.Bank;
import com.budgetview.model.Country;
import com.budgetview.utils.Lang;
import org.globsframework.gui.GlobsPanelBuilder;
import org.globsframework.gui.views.GlobListView;
import org.globsframework.gui.views.GlobListViewFilter;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.KeyBuilder;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Set;

import static org.globsframework.core.model.utils.GlobMatchers.and;
import static org.globsframework.core.model.utils.GlobMatchers.fieldEqualsIgnoreCase;

public class BankChooserPanel {

  private JPanel panel;
  private GlobListViewFilter filter;
  private DeleteBankAction deleteBankAction;
  private GlobsPanelBuilder builder;
  private final Predicate<Glob> baseMatcher;
  private JPopupButton countryButton;
  private GlobListView bankListView;
  private JPopupMenu actionMenu;

  public BankChooserPanel(GlobRepository repository,
                          Directory directory,
                          Action validateAction,
                          Predicate<Glob> matcher,
                          Window owner) {

    builder = new GlobsPanelBuilder(getClass(),
                                    "/layout/bank/bankChooserPanel.splits",
                                    repository, directory);

    bankListView = builder.addList("bankList", Bank.TYPE)
      .setSingleSelectionMode()
      .addDoubleClickAction(validateAction);

    filter = GlobListViewFilter.init(bankListView).setIgnoreAccents(true);
    if (matcher == null) {
      filter.setDefaultValue(KeyBuilder.create(Bank.TYPE, Bank.GENERIC_BANK_ID));
      baseMatcher = GlobMatchers.ALL;
    }
    else {
      baseMatcher = matcher;
    }
    filter.setDefaultMatcher(baseMatcher);
    builder.add("bankEditor", filter);

    JPopupMenu countryMenu = new JPopupMenu();
    countryMenu.add(new ShowCountryAction(null));
    countryMenu.addSeparator();
    for (Country country : Country.values()) {
      countryMenu.add(new ShowCountryAction(country));
    }
    countryButton = new JPopupButton("", countryMenu);
    builder.add("countrySelector", countryButton);
    setCountry(getDefaultCountry(repository));

    actionMenu = new JPopupMenu();
    actionMenu.add(new EditBankAction(owner, repository, directory));
    deleteBankAction = new DeleteBankAction(owner, repository, directory);
    actionMenu.add(deleteBankAction);
    actionMenu.addSeparator();
    actionMenu.add(new AddBankAction(owner, repository, builder.getDirectory()));
    builder.add("bankActions", new JPopupButton(Lang.get("budgetView.actions"), actionMenu));

    panel = builder.load();
  }

  public void setEnabled(boolean enabled) {
    bankListView.getComponent().setEnabled(enabled);
    filter.setEnabled(enabled);
    countryButton.setEnabled(enabled);
    actionMenu.setEnabled(enabled);
  }

  private Country getDefaultCountry(GlobRepository repository) {
    Set<String> countries =
      GlobList.of(repository.getAll(Account.TYPE, AccountMatchers.userCreatedAccounts()))
        .getTargets(Account.BANK_LINK, repository)
        .getValueSet(Bank.COUNTRY);
    if (countries.isEmpty() && "fr".equals(Lang.getLocale().getLanguage())) {
      return Country.FRANCE;
    }
    if (countries.size() == 1) {
      return Country.get(countries.iterator().next());
    }
    return null;
  }

  public void setExcludedAccounts(Set<Integer> excludedAccountIds) {
    deleteBankAction.setExcludedAccounts(excludedAccountIds);
  }

  public void requestFocus() {
    filter.getComponent().requestFocus();
  }

  public void refresh() {
    filter.resetFilter();
  }

  public JPanel getPanel() {
    return panel;
  }

  public void dispose() {
    builder.dispose();
  }

  private class ShowCountryAction extends AbstractAction {
    private Country country;

    public ShowCountryAction(Country country) {
      super(country == null ? Country.getLabelForAll() : country.getLabel());
      this.country = country;
    }

    public void actionPerformed(ActionEvent actionEvent) {
      setCountry(country);
    }
  }

  public void setCountry(Country country) {
    if (country == null) {
      countryButton.setText(Country.getLabelForAll());
      filter.setDefaultMatcher(baseMatcher);
    }
    else {
      countryButton.setText(country.getLabel());
      filter.setDefaultMatcher(and(fieldEqualsIgnoreCase(Bank.COUNTRY, country.getCode()), baseMatcher));
    }
  }
}
