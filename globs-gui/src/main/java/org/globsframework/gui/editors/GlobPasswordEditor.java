package org.globsframework.gui.editors;

import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.exceptions.InvalidFormat;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GlobPasswordEditor extends AbstractGlobTextEditor<JPasswordField, GlobPasswordEditor> {
  public static GlobPasswordEditor init(StringField field, GlobRepository repository, Directory directory) {
    return new GlobPasswordEditor(field, repository, directory, new JPasswordField());
  }

  public GlobPasswordEditor(StringField field, GlobRepository repository, Directory directory, JPasswordField component) {
    super(field, component, repository, directory);
  }

  protected void registerActionListener() {
    textComponent.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        apply();
      }
    });
  }

  protected Object getConvertedDisplayedValue() throws InvalidFormat {
    return new String(textComponent.getPassword());
  }
}
