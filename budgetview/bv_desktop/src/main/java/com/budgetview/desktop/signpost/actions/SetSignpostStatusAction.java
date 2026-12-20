package com.budgetview.desktop.signpost.actions;

import com.budgetview.model.SignpostStatus;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.model.GlobRepository;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class SetSignpostStatusAction extends AbstractAction {

  private BooleanField field;
  private BooleanField prerequisiteField;
  private GlobRepository repository;

  public SetSignpostStatusAction(BooleanField field, GlobRepository repository) {
    this(field, null, repository);
  }

  public SetSignpostStatusAction(BooleanField field,
                                 BooleanField prerequisiteField,
                                 GlobRepository repository) {
    this.field = field;
    this.prerequisiteField = prerequisiteField;
    this.repository = repository;
  }

  public void actionPerformed(ActionEvent e) {
    if ((prerequisiteField != null) && !SignpostStatus.isCompleted(prerequisiteField, repository)) {
      return;
    }
    SignpostStatus.setCompleted(field, repository);
  }
}
