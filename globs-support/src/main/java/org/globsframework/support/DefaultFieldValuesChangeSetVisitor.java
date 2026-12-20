package org.globsframework.support;

import org.globsframework.support.DefaultFieldValuesChangeSetVisitor;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.FieldValuesWithPrevious;
import org.globsframework.core.model.Key;

/** Équivalent de DefaultFieldValuesChangeSetVisitor (méthodes vides à surcharger) avec les signatures historiques. */
public class DefaultFieldValuesChangeSetVisitor implements FieldValuesChangeSetVisitor {
  public void visitCreation(Key key, FieldValues values) throws Exception {
  }

  public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
  }

  public void visitDeletion(Key key, FieldValues previousValues) throws Exception {
  }
}
