package com.budgetview.desktop.components;

import org.globsframework.support.FieldLinks;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.gui.views.AbstractGlobTextView;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.DescriptionService;
import org.globsframework.model.format.GlobListStringifier;
import org.globsframework.core.directory.Directory;

import javax.swing.*;

public class ReadOnlyGlobTextFieldView extends AbstractGlobTextView<ReadOnlyGlobTextFieldView> {

  private JTextField textField = new JTextField();

  public static ReadOnlyGlobTextFieldView init(GlobType type, GlobRepository repository, Directory directory, GlobListStringifier stringifier) {
    return new ReadOnlyGlobTextFieldView(type, repository, directory, stringifier);
  }

  public static ReadOnlyGlobTextFieldView init(IntegerField link, GlobRepository repository, Directory directory) {
    GlobListStringifier stringifier = directory.get(DescriptionService.class).getListStringifier(link);
    return new ReadOnlyGlobTextFieldView(link.getGlobType(), repository, directory, stringifier);
  }

  public ReadOnlyGlobTextFieldView(GlobType type, GlobRepository repository, Directory directory, GlobListStringifier stringifier) {
    super(type, repository, directory, stringifier);
    textField.setEditable(false);
  }

  protected void doUpdate(String text) {
    textField.setText(text);
  }

  protected String getText() {
    return textField.getText();
  }

  public JTextField getComponent() {
    if (!initCompleted) {
      initCompleted = true;
      complete();
      update();
    }
    return textField;
  }
}
