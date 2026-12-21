package com.budgetview.desktop.importer.edition;
import org.globsframework.ui.model.*;

import org.globsframework.model.*;
import com.budgetview.desktop.accounts.utils.MonthDay;
import com.budgetview.desktop.components.dialogs.PicsouDialog;
import com.budgetview.model.Account;
import com.budgetview.model.AccountCardType;
import com.budgetview.model.Bank;
import com.budgetview.model.BankEntity;
import com.budgetview.utils.Lang;
import com.jidesoft.swing.AutoResizingTextArea;
import org.globsframework.gui.GlobsPanelBuilder;
import org.globsframework.gui.editors.GlobLinkComboEditor;
import org.globsframework.gui.splits.PanelBuilder;
import org.globsframework.gui.splits.repeat.RepeatComponentFactory;
import org.globsframework.gui.splits.utils.Disposable;
import org.globsframework.gui.splits.utils.GuiUtils;
import org.globsframework.core.model.*;
import org.globsframework.model.format.DescriptionService;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.ui.model.repository.LocalGlobRepository;
import org.globsframework.ui.model.repository.LocalGlobRepositoryBuilder;
import org.globsframework.ui.model.utils.DefaultChangeSetListener;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

import static org.globsframework.core.model.utils.GlobMatchers.fieldIn;

public class CardTypeChooserDialog {
  private GlobRepository repository;
  private Directory directory;
  private PicsouDialog dialog;

  public CardTypeChooserDialog(GlobRepository repository, Directory directory) {
    this.repository = repository;
    this.directory = directory;
  }

  public void show(Window parent, final GlobList accounts) {
    final LocalGlobRepository localRepository = LocalGlobRepositoryBuilder.init(repository)
      .copy(Account.TYPE, AccountCardType.TYPE, Bank.TYPE, BankEntity.TYPE, MonthDay.TYPE)
      .get();

    GlobsPanelBuilder builder = new GlobsPanelBuilder(getClass(), "/layout/importexport/cardTypeChooserDialog.splits",
                                                      localRepository, directory);

    builder.addRepeat("cardTypeRepeat", accounts, new RepeatFactory(localRepository));

    dialog = PicsouDialog.createWithButtons(this, parent, directory,
                                            builder.<JPanel>load(),
                                            new ValidateAction(localRepository),
                                            new CancelAction());
    dialog.pack();
    dialog.showCentered();
    builder.dispose();
  }

  private String getAccountName(Glob account, LocalGlobRepository localRepository) {
    GlobStringifier globStringifier = directory.get(DescriptionService.class).getStringifier(Account.TYPE);
    return globStringifier.toString(account, localRepository);
  }

  private class ValidateAction extends AbstractAction {
    private LocalGlobRepository repository;

    public ValidateAction(LocalGlobRepository repository) {
      super(Lang.get("ok"));
      this.repository = repository;
      this.repository.addChangeListener(new DefaultChangeSetListener() {
        public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
          updateState();
        }
      });
      updateState();
    }

    private void updateState() {
      setEnabled(!repository.contains(Account.TYPE,
                                      fieldIn(Account.CARD_TYPE, AccountCardType.UNDEFINED.getId(), null)));
    }

    public void actionPerformed(ActionEvent e) {
      dialog.setVisible(false);
      repository.commitChanges(true);
    }
  }

  private class CancelAction extends AbstractAction {
    public CancelAction() {
      super(Lang.get("cancel"));
    }

    public void actionPerformed(ActionEvent e) {
      dialog.setVisible(false);
    }
  }

  private class RepeatFactory implements RepeatComponentFactory<Glob> {
    private final LocalGlobRepository localRepository;

    public RepeatFactory(LocalGlobRepository localRepository) {
      this.localRepository = localRepository;
    }

    public void registerComponents(PanelBuilder cellBuilder, final Glob account) {
      String accountName = getAccountName(account, localRepository);
      cellBuilder.add("accountName", new JLabel(accountName));

      final JPanel accountPanel = new JPanel();
      accountPanel.setName("accountPanel:" + accountName);
      cellBuilder.add("accountPanel", accountPanel);

      final JTextArea messageArea = new AutoResizingTextArea();
      cellBuilder.add("message", messageArea);
      messageArea.setVisible(false);

      final Key accountKey = account.getKey();
      GlobLinkComboEditor comboEditor =
        GlobLinkComboEditor.init(Account.CARD_TYPE_LINK, localRepository, directory)
          .forceSelection(accountKey)
          .setName("cardType:" + accountName)
          .setEmptyOptionLabel(Lang.get("cardTypeChooser.selectType"))
          .setFilter(fieldIn(AccountCardType.ID,
                             AccountCardType.CREDIT.getId(),
                             AccountCardType.DEFERRED.getId()));
      cellBuilder.add("cardTypeCombo", comboEditor.getComponent());

      final DefaultChangeSetListener accountUpdateListener = new DefaultChangeSetListener() {
        public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
          if (!changeSet.containsChanges(accountKey)) {
            return;
          }
          Glob account = repository.get(accountKey);
          AccountCardType cardType = AccountCardType.get(account);
          if (AccountCardType.CREDIT.equals(cardType)){
            messageArea.setText(Lang.get("cardTypeChooser.credit.message"));
            messageArea.setVisible(true);
          }
          else if (AccountCardType.DEFERRED.equals(cardType)){
            messageArea.setText(Lang.get("cardTypeChooser.deferred.message"));
            messageArea.setVisible(true);
          }
          GuiUtils.revalidate(accountPanel);
        }
      };

      localRepository.addChangeListener(accountUpdateListener);

      cellBuilder.addDisposable(new Disposable() {
        public void dispose() {
          localRepository.removeChangeListener(accountUpdateListener);
        }
      });
    }
  }
}
