package org.globsframework.gui.editors;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import javax.swing.*;
import java.awt.event.ActionListener;

public abstract class AbstractGlobTextFieldEditor<PARENT extends AbstractGlobTextFieldEditor>
  extends AbstractGlobTextEditor<JTextField, PARENT> {

  private Action validationAction;

  protected AbstractGlobTextFieldEditor(Field field, GlobRepository repository, Directory directory) {
    super(field, new JTextField(), repository, directory);
  }

  public PARENT setValidationAction(Action action) {
    if (validationAction != null){
      textComponent.removeActionListener(validationAction);
    }
    this.validationAction = action;
    textComponent.addActionListener(validationAction);
    return (PARENT)this;
  }

  protected void registerActions() {
//    textComponent.addActionListener(validationAction);
  }

  public void dispose() {
    super.dispose();
    for (ActionListener listener : textComponent.getActionListeners()) {
      textComponent.removeActionListener(listener);
    }
    textComponent.setUI(null);
  }
}
