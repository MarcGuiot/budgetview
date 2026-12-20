package com.budgetview.desktop.importer.components;

import com.budgetview.budgea.model.BudgeaConnectionValue;
import org.globsframework.gui.editors.GlobPasswordEditor;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

import javax.swing.*;

public class CloudConnectionPasswordFieldEditor extends CloudConnectionFieldEditor {
  private GlobPasswordEditor editor;

  public CloudConnectionPasswordFieldEditor(Glob budgeaField, Glob budgeaConnectionValue, GlobRepository repository, Directory directory) {
    super(budgeaField, budgeaConnectionValue, repository, directory);
    editor = GlobPasswordEditor.init(BudgeaConnectionValue.VALUE, repository, directory)
      .forceSelection(budgeaConnectionValue.getKey())
      .setNotifyOnKeyPressed(true);
  }

  public JTextField getEditor() {
    return editor.getComponent();
  }

  public void dispose() {
    super.dispose();
    editor.dispose();
    editor = null;
  }
}
