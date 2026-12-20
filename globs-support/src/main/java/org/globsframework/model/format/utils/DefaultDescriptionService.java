package org.globsframework.model.format.utils;

import org.globsframework.model.format.*;
import java.time.ZonedDateTime;
import java.time.LocalDate;
import org.globsframework.utils.Dates;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.links.Link;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.metamodel.utils.GlobTypeUtils;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.format.*;
import org.globsframework.core.utils.Ref;
import org.globsframework.core.utils.Utils;

import java.util.Date;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public class DefaultDescriptionService implements DescriptionService {
  private Formats formats;
  private ResourceBundle bundle;

  public DefaultDescriptionService() {
    this(Formats.DEFAULT, null);
  }

  public DefaultDescriptionService(Formats formats) {
    this(formats, null);
  }

  public DefaultDescriptionService(Formats formats, ResourceBundle bundle) {
    this.formats = formats;
    this.bundle = bundle;
  }

  public DefaultDescriptionService(Formats formats, String baseName, Locale locale, ClassLoader loader) {
    this(formats, ResourceBundle.getBundle(baseName, locale, loader));
  }

  public Formats getFormats() {
    return formats;
  }

  protected void setFormats(Formats formats) {
    this.formats = formats;
  }

  public String getLabel(GlobType type) {
    return getBundleValue(type.getName(), type.getName());
  }

  public String getLabel(Field field) {
    return getBundleValue(field.getGlobType().getName() + "." + field.getName(), field.getName());
  }

  public String getLabel(Link link) {
    return getBundleValue(link.getSourceType().getName() + "." + link.getName(), link.getName());
  }

  private String getBundleValue(String key, String defaultValue) {
    if (bundle != null) {
      try {
        String value = bundle.getString(key);
        if (value != null) {
          return value;
        }
      }
      catch (MissingResourceException e) {
        // Will return the default value
      }
    }
    return defaultValue;
  }

  public GlobStringifier getStringifier(GlobType globType) {
    Field namingField = GlobTypeUtils.findNamingField(globType);
    if (namingField != null) {
      return getStringifier(namingField);
    }

    return new AbstractGlobStringifier() {
      public String toString(Glob glob, GlobRepository globRepository) {
        if (glob == null) {
          return "";
        }
        return glob.getKey().toString();
      }
    };
  }

  public GlobListStringifier getListStringifier(GlobType type) {
    final GlobStringifier stringifier = getStringifier(type);
    return new CompositeGlobListStringifier(stringifier);
  }

  public GlobStringifier getStringifier(Field targetField) {
    final Ref<GlobStringifier> result = new Ref<GlobStringifier>();
    targetField.safeVisit(new FieldVisitor() {
      public void visitLong(LongField field) throws Exception {
        result.set(GlobStringifiers.get(field));
      }

      public void visitInteger(final IntegerField field) throws Exception {
        result.set(GlobStringifiers.get(field));
      }

      public void visitLink(final LinkField field) throws Exception {
        result.set(getStringifier((Link)field));
      }

      public void visitDouble(final DoubleField field) throws Exception {
        result.set(new AbstractGlobFieldStringifier<DoubleField, Double>(field) {
          protected String valueToString(Double value) {
            return formats.getDecimalFormat().format(value);
          }
        });
      }

      public void visitString(final StringField field) throws Exception {
        result.set(GlobStringifiers.get(field));
      }

      public void visitDate(final DateField field) throws Exception {
        result.set(new AbstractGlobFieldStringifier<DateField, LocalDate>(field) {
          protected String valueToString(LocalDate value) {
            return formats.getDateFormat().format(Dates.toDate(value));
          }
        });
      }

      public void visitBoolean(final BooleanField field) throws Exception {
        result.set(new AbstractGlobFieldStringifier<BooleanField, Boolean>(field) {
          protected String valueToString(Boolean value) {
            return formats.convertToString(value);
          }
        });
      }

      public void visitDateTime(DateTimeField field) throws Exception {
        result.set(new AbstractGlobFieldStringifier<DateTimeField, ZonedDateTime>(field) {
          protected String valueToString(ZonedDateTime value) {
            return formats.getTimestampFormat().format(Dates.toDate(value));
          }
        });
      }

      public void visitBytes(BytesField field) throws Exception {
        result.set(new AbstractGlobFieldStringifier<BytesField, byte[]>(field) {
          protected String valueToString(byte[] values) {
            return new String(values);
          }
        });
      }
    });
    return result.get();
  }

  public GlobListStringifier getListStringifier(Field field) {
    GlobStringifier stringifier = getStringifier(field);
    return new CompositeGlobListStringifier(stringifier);
  }

  public GlobStringifier getStringifier(Link link) {
    return new GlobLinkStringifier(link, getStringifier(link.getTargetType()));
  }

  public GlobListStringifier getListStringifier(Link link) {
    GlobStringifier stringifier = getStringifier(link);
    return new CompositeGlobListStringifier(stringifier);
  }

  public GlobListStringifier getListStringifier(Link link, String textForEmptySelection, String textForMultipleValues) {
    GlobStringifier stringifier = getStringifier(link);
    return new CompositeGlobListStringifier(stringifier, textForEmptySelection, textForMultipleValues);
  }

  public GlobStringifier getStringifier(LinkField link) {
    return getStringifier((Link)link);
  }

  public GlobListStringifier getListStringifier(LinkField link) {
    return getListStringifier((Link)link);
  }

  private static class CompositeGlobListStringifier implements GlobListStringifier {
    private final GlobStringifier stringifier;
    private String textForEmptySelection;
    private String textForMultipleValues;

    public CompositeGlobListStringifier(GlobStringifier stringifier) {
      this(stringifier, "", "...");
    }

    public CompositeGlobListStringifier(GlobStringifier stringifier,
                                        String textForEmptySelection,
                                        String textForMultipleValues) {
      this.stringifier = stringifier;
      this.textForEmptySelection = textForEmptySelection;
      this.textForMultipleValues = textForMultipleValues;
    }

    public String toString(GlobList list, GlobRepository repository) {
      if (list.isEmpty()) {
        return textForEmptySelection;
      }
      String current = stringifier.toString(list.get(0), repository);
      for (Glob glob : list) {
        String text = stringifier.toString(glob, repository);
        if (!Utils.equal(current, text)) {
          return textForMultipleValues;
        }
      }
      return current;
    }
  }
}
