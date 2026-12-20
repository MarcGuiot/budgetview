package com.budgetview.desktop.utils.datacheck.check;

import org.globsframework.support.FieldLinks;
import org.globsframework.core.metamodel.fields.IntegerField;
import com.budgetview.desktop.model.DesktopModel;
import com.budgetview.desktop.utils.datacheck.DataCheckReport;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;

public class GlobCheck {

  public static void requiredFieldsAreSet(Glob glob, DataCheckReport report) {
    for (Field field : glob.getType().getFields()) {
      if (field.isRequired() && glob.getValue(field) == null) {
        report.addError(field + " should not be null", glob.toString());
      }
    }
  }

  public static void linksAreAllConnected(GlobRepository repository, DataCheckReport report) {
    for (GlobType type : DesktopModel.getUserSpecificTypes()) {
      for (Glob glob : repository.getAll(type)) {
        for (Field field : glob.getType().getFields()) {
          if (field.isRequired() && glob.getValue(field) == null) {
            report.addError(field + " should not be null", glob.toString());
          }
          if (FieldLinks.find(field) != null) {
            Object value = glob.getValue(field);
            if ((value != null) && repository.findLinkTarget(glob, FieldLinks.find(field)) == null) {
              report.addError("Link " + field + " has value " + value + " but no corresponding object", glob.toString());
            }
          }
        }
      }
    }
  }
}
