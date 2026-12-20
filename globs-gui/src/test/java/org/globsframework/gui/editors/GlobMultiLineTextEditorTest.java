package org.globsframework.gui.editors;

import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.Key;
import org.uispec4j.TextBox;

import javax.swing.*;

public class GlobMultiLineTextEditorTest extends AbstractGlobTextEditorTestCase {
  private GlobMultiLineTextEditor editor;

  protected TextBox init(StringField name, String defaultValueForMultivalue, boolean isEditable, boolean sendAtKeyPressed) {
    editor = GlobMultiLineTextEditor.init(name, repository, directory)
      .setMultiSelectionText(defaultValueForMultivalue)
      .setNotifyOnKeyPressed(sendAtKeyPressed)
      .setEditable(isEditable);
    JTextArea field = editor.getComponent();
    return new TextBox(field);
  }

  void forceEdition(Key key) {
    editor.forceSelection(key);
  }

  protected void enterTextAndValidate(TextBox textBox, String text) {
    super.enterTextAndValidate(textBox, text);
    simulateFocusLost(textBox);
  }
}
