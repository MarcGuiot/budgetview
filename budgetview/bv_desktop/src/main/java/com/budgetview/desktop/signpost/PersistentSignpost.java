package com.budgetview.desktop.signpost;

import com.budgetview.model.SignpostStatus;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.directory.Directory;

public abstract class PersistentSignpost extends Signpost {

  private BooleanField completionField;

  protected PersistentSignpost(BooleanField completionField, GlobRepository repository, Directory directory) {
    super(repository, directory);
    this.completionField = completionField;
  }

  protected abstract void init();

  public boolean isCompleted() {
    return SignpostStatus.isCompleted(completionField, repository);
  }

  public void dispose() {
    complete();
    super.dispose();
  }

  protected void complete() {
    SignpostStatus.setCompleted(completionField, repository);
  }
}
