package org.globsframework.support;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.ui.model.ChangeSetVisitor;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.FieldValuesBuilder;
import org.globsframework.core.model.FieldValuesWithPrevious;
import org.globsframework.core.model.MutableFieldValues;
import org.globsframework.core.model.FieldsValueScanner;
import org.globsframework.core.model.FieldsValueWithPreviousScanner;
import org.globsframework.core.model.Key;
import org.globsframework.core.model.utils.DefaultFieldValuesWithPrevious;
import org.globsframework.core.utils.Unset;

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
    visitCreation(key, toFieldValues(key, values));
  }

  default void visitUpdate(Key key, FieldsValueWithPreviousScanner values) throws Exception {
    visitUpdate(key, toFieldValuesWithPrevious(key, values));
  }

  default void visitDeletion(Key key, FieldsValueScanner previousValues) throws Exception {
    visitDeletion(key, toFieldValues(key, previousValues));
  }

  static FieldValues toFieldValues(Key key, FieldsValueScanner scanner) {
    KeyedFieldValues values = new KeyedFieldValues(key);
    // Création et suppression : l'ancienne copie interne transmettait tous les champs (contains vrai, valeur
    // éventuellement null) ; le Globs public omet les champs null.
    for (Field field : key.getGlobType().getFields()) {
      if (!field.isKeyField()) {
        values.setValue(field, null, null);
      }
    }
    scanner.safeApply((field, value) -> {
      if (!field.isKeyField()) {
        values.setValue(field, value, value);
      }
    });
    return values;
  }

  static FieldValuesWithPrevious toFieldValuesWithPrevious(Key key, FieldsValueWithPreviousScanner scanner) {
    KeyedFieldValues values = new KeyedFieldValues(key);
    scanner.safeApplyWithPrevious((field, value, previous) -> {
      if (!field.isKeyField()) {
        values.setValue(field, value, previous);
      }
    });
    return values;
  }

  /**
   * Valeurs telles que l'ancienne copie interne les passait au visiteur (DefaultDeltaGlob) : get renvoie aussi
   * les champs de la clé (que le Globs public retire, delta.withoutKey()) et null pour un champ absent ;
   * apply/accept ne parcourent que les champs hors clé qui ont une valeur.
   */
  class KeyedFieldValues extends DefaultFieldValuesWithPrevious {
    private final Key key;

    KeyedFieldValues(Key key) {
      super(key.getGlobType());
      this.key = key;
    }

    protected Object doGet(Field field) {
      if (field.isKeyField() && field.getGlobType() == key.getGlobType()) {
        return key.getValue(field);
      }
      Object value = super.doGet(field);
      return value == Unset.VALUE ? null : value;
    }

    protected Object doGetPrevious(Field field) {
      if (field.isKeyField() && field.getGlobType() == key.getGlobType()) {
        return key.getValue(field);
      }
      Object value = super.doGetPrevious(field);
      return value == Unset.VALUE ? null : value;
    }

    public boolean contains(Field field) {
      return (field.isKeyField() && field.getGlobType() == key.getGlobType()) || super.contains(field);
    }

    public boolean isSet(Field field) {
      return contains(field);
    }

    /** Valeurs précédentes des seuls champs modifiés (hors clé), comme l'ancien DeltaFieldValuesFromArray. */
    public MutableFieldValues getPreviousValues() {
      FieldValuesBuilder builder = FieldValuesBuilder.init();
      safeApplyWithPrevious((field, value, previous) -> builder.setValue(field, previous));
      return builder.get();
    }
  }
}
