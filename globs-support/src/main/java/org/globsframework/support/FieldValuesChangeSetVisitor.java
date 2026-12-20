package org.globsframework.support;

import org.globsframework.core.model.ChangeSetVisitor;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.FieldValuesBuilder;
import org.globsframework.core.model.FieldValuesWithPrevious;
import org.globsframework.core.model.FieldsValueScanner;
import org.globsframework.core.model.FieldsValueWithPreviousScanner;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.utils.DefaultFieldValuesWithPrevious;

/**
 * Visiteur de changeset à la manière de l'ancienne copie interne de Globs : il reçoit des FieldValues, que l'on
 * interroge champ par champ (get, contains, getPrevious). Le ChangeSetVisitor public ne passe que des
 * FieldsValueScanner, qu'on ne peut que parcourir : ce pont les recopie avant d'appeler les méthodes historiques.
 */
public interface FieldValuesChangeSetVisitor extends ChangeSetVisitor {

  void visitCreation(Key key, FieldValues values) throws Exception;

  void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception;

  void visitDeletion(Key key, FieldValues previousValues) throws Exception;

  default void visitCreation(Key key, FieldsValueScanner values) throws Exception {
    visitCreation(key, toFieldValues(values));
  }

  default void visitUpdate(Key key, FieldsValueWithPreviousScanner values) throws Exception {
    visitUpdate(key, toFieldValuesWithPrevious(key, values));
  }

  default void visitDeletion(Key key, FieldsValueScanner previousValues) throws Exception {
    visitDeletion(key, toFieldValues(previousValues));
  }

  static FieldValues toFieldValues(FieldsValueScanner scanner) {
    if (scanner instanceof FieldValues values) {
      return values;
    }
    FieldValuesBuilder builder = FieldValuesBuilder.init();
    scanner.safeApply(builder::setValue);
    return builder.get();
  }

  static FieldValuesWithPrevious toFieldValuesWithPrevious(Key key, FieldsValueWithPreviousScanner scanner) {
    if (scanner instanceof FieldValuesWithPrevious values) {
      return values;
    }
    DefaultFieldValuesWithPrevious values = new DefaultFieldValuesWithPrevious(key.getGlobType());
    scanner.safeApplyWithPrevious(values::setValue);
    return values;
  }
}
