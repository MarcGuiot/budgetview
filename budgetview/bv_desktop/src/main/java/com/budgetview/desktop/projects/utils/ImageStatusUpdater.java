package com.budgetview.desktop.projects.utils;

import com.budgetview.desktop.components.images.GlobImageLabelView;
import org.globsframework.gui.utils.AbstractGlobBooleanUpdater;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Key;

public class ImageStatusUpdater extends AbstractGlobBooleanUpdater {
  private GlobImageLabelView view;

  public ImageStatusUpdater(BooleanField field, GlobImageLabelView view, GlobRepository repository) {
    this(null, field, view, repository);
  }

  public ImageStatusUpdater(Key key, BooleanField field, GlobImageLabelView view, GlobRepository repository) {
    super(field, repository);
    this.view = view;
    if (key != null) {
      setKey(key);
    }
  }

  protected void doUpdate(boolean enabled) {
    view.setEnabled(enabled);
  }
}
