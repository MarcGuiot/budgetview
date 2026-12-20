package org.globsframework.model.format;

import org.globsframework.core.model.format.*;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.links.Link;

public interface DescriptionService {

  Formats getFormats();

  String getLabel(GlobType type);

  String getLabel(Field field);

  String getLabel(Link link);

  GlobStringifier getStringifier(GlobType globType);

  GlobListStringifier getListStringifier(GlobType globType);

  GlobStringifier getStringifier(Field field);

  GlobListStringifier getListStringifier(Field field);
  
  GlobStringifier getStringifier(Link link);

  GlobListStringifier getListStringifier(Link link);

  GlobListStringifier getListStringifier(Link link, String textForEmptySelection, String textForMultipleValues);
}
