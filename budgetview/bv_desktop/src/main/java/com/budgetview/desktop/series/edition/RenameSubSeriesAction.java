package com.budgetview.desktop.series.edition;

import org.globsframework.model.GlobList;
import com.budgetview.desktop.components.dialogs.PicsouDialog;
import com.budgetview.model.SubSeries;
import com.budgetview.utils.Lang;
import org.globsframework.gui.actions.RenameGlobAction;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.exceptions.InvalidParameter;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class RenameSubSeriesAction extends RenameGlobAction {
  private JDialog owner;

  public RenameSubSeriesAction(GlobRepository repository, Directory directory, JDialog owner) {
    super(Lang.get("rename"), SubSeries.NAME, repository, directory);
    this.owner = owner;
    setEnabled(false);
  }

  public JDialog getDialog(ActionEvent e) {
    return PicsouDialog.create(this, owner, directory);
  }

  protected String getText() {
    return getCurrentObject().get(SubSeries.NAME);
  }

  protected void validateName(GlobType type, StringField namingField, String name, GlobRepository repository) throws InvalidParameter {

    Glob series = repository.findLinkTarget(getCurrentObject(), SubSeries.SERIES_LINK);

    boolean nameAlreadyUsed =
      GlobList.of(repository.findLinkedTo(series, SubSeries.SERIES_LINK))
        .getValueSet(SubSeries.NAME)
        .contains(name);

    if (nameAlreadyUsed) {
      throw new InvalidParameter(Lang.get("subseries.name.already.used"));
    }
  }

  protected String getTitle() {
    return Lang.get("subseries.rename.title");
  }

  protected String getInputLabel() {
    return Lang.get("subseries.rename.inputlabel");
  }

  protected String getOkLabel() {
    return Lang.get("ok");
  }

  protected String getCancelLabel() {
    return Lang.get("close");
  }
}