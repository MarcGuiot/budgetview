package org.globsframework.gui.views.impl;

import org.globsframework.gui.views.LabelCustomizer;
import static org.globsframework.gui.views.utils.LabelCustomizers.*;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.GlobStringifier;
import org.globsframework.core.utils.Ref;

public class GlobLabelCustomizerFactory {

  private GlobLabelCustomizerFactory() {
    // static class
  }

  public static LabelCustomizer create(Field field,
                                       final GlobStringifier stringifier,
                                       final GlobRepository repository) {

    final Ref<LabelCustomizer> result = new Ref<LabelCustomizer>();
    field.safeVisit(new FieldVisitor() {
      public void visitInteger(IntegerField field) throws Exception {
        result.set(createNumberCellRenderer(stringifier, repository));
      }

      public void visitLong(LongField field) throws Exception {
        result.set(createNumberCellRenderer(stringifier, repository));
      }

      public void visitDouble(DoubleField field) throws Exception {
        result.set(createNumberCellRenderer(stringifier, repository));
      }

      public void visitString(StringField field) throws Exception {
        result.set(stringifier(stringifier, repository));
      }

      public void visitDate(DateField field) throws Exception {
        result.set(stringifier(stringifier, repository));
      }

      public void visitBoolean(BooleanField field) throws Exception {
        result.set(stringifier(stringifier, repository));
      }

      public void visitDateTime(DateTimeField field) throws Exception {
        result.set(stringifier(stringifier, repository));
      }

      public void visitBytes(BytesField field) throws Exception {
        result.set(stringifier(stringifier, repository));
      }

      public void visitLink(LinkField field) throws Exception {
        visitInteger(field);
      }
    });
    return result.get();
  }

  private static LabelCustomizer createNumberCellRenderer(GlobStringifier stringifier, GlobRepository repository) {
    return chain(stringifier(stringifier, repository), ALIGN_RIGHT);
  }
}
