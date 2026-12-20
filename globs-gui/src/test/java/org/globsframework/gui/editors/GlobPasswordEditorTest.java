package org.globsframework.gui.editors;

import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.Key;
import org.uispec4j.TextBox;

import javax.swing.*;

public class GlobPasswordEditorTest extends AbstractGlobTextEditorTestCase {
  private GlobPasswordEditor editor;

  protected TextBox init(StringField name, String defaultValueForMultivalue, boolean isEditable, boolean sendAtKeyPressed) {
    editor = GlobPasswordEditor.init(name, repository, directory)
      .setMultiSelectionText(defaultValueForMultivalue)
      .setNotifyOnKeyPressed(sendAtKeyPressed)
      .setEditable(isEditable);
    JPasswordField textField =
      editor.getComponent();
    return new TextBox(textField);
  }

  void forceEdition(Key glob) {
    editor.forceSelection(glob);
  }
}
