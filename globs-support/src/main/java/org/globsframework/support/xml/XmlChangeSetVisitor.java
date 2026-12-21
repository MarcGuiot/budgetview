package org.globsframework.support.xml;

import org.globsframework.support.FieldValuesChangeSetVisitor;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.ui.model.ChangeSetVisitor;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.FieldValuesWithPrevious;
import org.globsframework.core.model.Key;
import org.saxstack.writer.PrettyPrintRootXmlTag;
import org.saxstack.writer.RootXmlTag;
import org.saxstack.writer.XmlTag;

import java.io.IOException;
import java.io.Writer;

public class XmlChangeSetVisitor implements FieldValuesChangeSetVisitor {
  private final XmlTag changesTag;
  private final FieldConverter converter = new FieldConverter();

  public XmlChangeSetVisitor(XmlTag changesTag) {
    this.changesTag = changesTag;
  }

  public XmlChangeSetVisitor(Writer writer, int indent) {
    try {
      XmlTag root = new PrettyPrintRootXmlTag(writer, indent);
      changesTag = root.createChildTag("changes");
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public XmlChangeSetVisitor(Writer writer) {
    try {
      XmlTag root = new RootXmlTag(writer);
      changesTag = root.createChildTag("changes");
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public void visitCreation(Key key, FieldValues values) throws Exception {
    dumpChanges("create", key, values, false);
  }

  public void visitUpdate(Key key, FieldValuesWithPrevious values) throws Exception {
    dumpChanges("update", key, values);
  }

  public void visitDeletion(Key key, FieldValues values) throws Exception {
    dumpChanges("delete", key, values, true);
  }

  private void dumpChanges(String change, Key key, FieldValues values, boolean previousValues) throws IOException {
    XmlTag tag = changesTag.createChildTag(change);
    tag.addAttribute("type", key.getGlobType().getName());
    dumpFieldValues(tag, key.asFieldValues(), false);
    dumpFieldValues(tag, values, previousValues);
    tag.end();
  }

  private void dumpChanges(String change, Key key, FieldValuesWithPrevious values) throws IOException {
    XmlTag tag = changesTag.createChildTag(change);
    tag.addAttribute("type", key.getGlobType().getName());
    dumpFieldValues(tag, key.asFieldValues(), false);
    dumpFieldValues(tag, values);
    tag.end();
  }

  private void dumpFieldValues(final XmlTag tag, FieldValues values, final boolean previousValues) throws IOException {
    values.safeApply(new FieldValues.Functor() {
      public void process(Field field, Object value) throws IOException {
        if (value != null) {
          final String name = previousValues ? "_" + field.getName() : field.getName();
          tag.addAttribute(name, converter.toString(field, value));
        }
      }
    });
  }

  private void dumpFieldValues(final XmlTag tag, FieldValuesWithPrevious values) throws IOException {
    values.safeApplyWithPrevious(new FieldValuesWithPrevious.FunctorWithPrevious() {
      public void process(Field field, Object value, Object previousValue) throws IOException {
        if ((value != null) || (previousValue != null)) {
          tag.addAttribute(field.getName(), converter.toString(field, value));
          tag.addAttribute("_" + field.getName(), converter.toString(field, previousValue));
        }
      }
    });
  }

  public void complete() {
    try {
      changesTag.end();
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
