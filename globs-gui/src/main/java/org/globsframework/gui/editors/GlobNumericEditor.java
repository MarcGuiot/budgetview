package org.globsframework.gui.editors;

import java.time.ZonedDateTime;
import java.time.LocalDate;
import org.globsframework.utils.Dates;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.DescriptionService;
import org.globsframework.core.utils.Strings;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.exceptions.InvalidFormat;

import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Date;

public class GlobNumericEditor extends AbstractGlobTextFieldEditor<GlobNumericEditor> {
  private boolean positiveNumbersOnly = false;
  private Object valueForNull = null;

  public static GlobNumericEditor init(Field field, GlobRepository repository, Directory directory) {
    return new GlobNumericEditor(field, repository, directory);
  }

  protected GlobNumericEditor(Field field, GlobRepository repository, Directory directory) {
    super(field, repository, directory);
  }

  public GlobNumericEditor setValueForNull(Object value) {
    this.valueForNull = value;
    return this;
  }

  public Object getValueForNull() {
    return valueForNull;
  }

  public GlobNumericEditor setPositiveNumbersOnly(boolean value) {
    this.positiveNumbersOnly = value;
    return this;
  }

  protected boolean checkValue(String text) {
    if ("-".equals(text)) {
      return !positiveNumbersOnly;
    }
    if (positiveNumbersOnly && text.startsWith("-")) {
      return false;
    }
    if ("".equals(text)) {
      return true;
    }
    try {
      convertValue(text);
      return true;
    }
    catch (Exception e) {
      return false;
    }
  }

  protected Object getConvertedDisplayedValue() {
    String text = textComponent.getText();
    if (!"".equals(text.trim())) {
      text = processDisplayedValue(text);
    }
    return convertValue(text);
  }

  private String processDisplayedValue(String text) {
    if (text == null) {
      return "";
    }
    if (positiveNumbersOnly && text.startsWith("-")) {
      return text.substring(1);
    }
    return text;
  }

  private Object convertValue(String text) {
    StringParserVisitor visitor = new StringParserVisitor(text, descriptionService, valueForNull);
    try {
      field.visit(visitor);
    }
    catch (Exception e) {
      throw new InvalidFormat(e);
    }
    return visitor.getValue();
  }

  protected void setDisplayedValue(Object value) {
    setAdjusting(true);
    try {
      if (value == null || "".equals(value)) {
        textComponent.setText("");
        return;
      }

      StringifierFieldValueVisitor visitor = new StringifierFieldValueVisitor(descriptionService);
      field.safeVisit(visitor, value);
      String text;
      if (value.equals(valueForNull)) {
        text = visitor.getText();
      }
      else {
        text = processDisplayedValue(visitor.getText());
      }
      textComponent.setText(text);
    }
    finally {
      setAdjusting(false);
    }
  }

  protected void registerActionListener() {
    textComponent.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        apply();
      }
    });
    ((AbstractDocument)textComponent.getDocument()).setDocumentFilter(new DocumentFilter() {
      public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        StringBuilder buffer = new StringBuilder();
        String text = textComponent.getText();
        buffer
          .append(text, 0, offset)
          .append(string);
        if (text.length() - offset > 0) {
          buffer.append(text, offset, text.length());
        }

        if (checkValue(buffer.toString())) {
          super.insertString(fb, offset, string, attr);
        }
      }

      public void replace(FilterBypass fb, int offset, int length, String replaceText, AttributeSet attrs) throws BadLocationException {
        if (isAdjusting()) {
          super.replace(fb, offset, length, replaceText, attrs);
          return;
        }
        StringBuilder buffer = new StringBuilder();
        String text = textComponent.getText();
        buffer
          .append(text, 0, offset);
        if (replaceText != null) {
          buffer.append(replaceText);
        }
        if (text.length() - offset > 0) {
          buffer.append(text, offset + length, text.length());
        }

        try {
          setAdjusting(true);
          if (Strings.isNullOrEmpty(buffer.toString())) {
            super.replace(fb, offset, length, replaceText, attrs);
            return;
          }
          if (checkValue(buffer.toString())) {
            super.replace(fb, offset, length, replaceText, attrs);
          }
        }
        finally {
          setAdjusting(false);
          if (isNotifiedOnKeyPressed()){
            apply();
          }
        }
      }

      public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        StringBuilder buffer = new StringBuilder();
        String text = textComponent.getText();
        if (text.length() == 0) {
          return;
        }
        buffer
          .append(text, 0, offset)
          .append(text, offset + length, text.length());
        if (checkValue(buffer.toString())) {
          super.remove(fb, offset, length);
        }
      }
    });
  }

  private static class StringParserVisitor implements FieldVisitor {
    private String text;
    private Object value;
    private DescriptionService descriptionService;
    private Object valueForNull;

    private StringParserVisitor(String text, DescriptionService descriptionService, Object valueForNull) {
      this.text = text;
      value = text;
      this.descriptionService = descriptionService;
      this.valueForNull = valueForNull;
    }

    public void visitInteger(IntegerField field) throws Exception {
      value = valueForNull;
      if (!"".equals(text.trim())) {
        value = Integer.parseInt(text);
      }
    }

    public void visitDouble(DoubleField field) throws Exception {
      value = valueForNull;
      if (!"".equals(text.trim())) {
        value = Double.parseDouble(text.replace(',', '.'));
      }
    }

    public void visitString(StringField field) throws Exception {
      value = text;
    }

    public void visitDate(DateField field) throws Exception {
      value = valueForNull;
      if (!"".equals(text)) {
        value = Dates.toLocalDate(descriptionService.getFormats().getDateFormat().parse(text));
      }
    }

    public void visitBoolean(BooleanField field) throws Exception {
    }

    public void visitDateTime(DateTimeField field) throws Exception {
      value = valueForNull;
      if (!"".equals(text)) {
        value = Dates.toZonedDateTime(descriptionService.getFormats().getTimestampFormat().parse(text));
      }
    }

    public void visitBytes(BytesField field) throws Exception {
    }

    public void visitLong(LongField field) throws Exception {
    }

    public void visitLink(LinkField field) throws Exception {
    }

    public Object getValue() {
      return value;
    }
  }

  private static class StringifierFieldValueVisitor implements FieldValueVisitor {
    private String text;
    private DescriptionService descriptionService;

    public StringifierFieldValueVisitor(DescriptionService descriptionService) {
      this.descriptionService = descriptionService;
    }

    public String getText() {
      return text;
    }

    public void visitInteger(IntegerField field, Integer value) throws Exception {
      if (value != null) {
        text = value.toString();
      }
    }

    public void visitDouble(DoubleField field, Double value) throws Exception {
      if (value != null) {
        text = descriptionService.getFormats().getDecimalFormat().format(value);
      }
    }

    public void visitString(StringField field, String value) throws Exception {
      if (value != null) {
        text = value;
      }
    }

    public void visitDate(DateField field, LocalDate value) throws Exception {
      if (value != null) {
        text = descriptionService.getFormats().getDateFormat().format(Dates.toDate(value));
      }
    }

    public void visitBoolean(BooleanField field, Boolean value) throws Exception {
    }

    public void visitDateTime(DateTimeField field, ZonedDateTime value) throws Exception {
      if (value != null) {
        text = descriptionService.getFormats().getTimestampFormat().format(Dates.toDate(value));
      }
    }

    public void visitBytes(BytesField field, byte[] value) throws Exception {
    }

    public void visitLong(LongField field, Long value) throws Exception {
      if (value != null) {
        text = value.toString();
      }
    }

    public void visitLink(LinkField field, Integer value) throws Exception {
    }
  }

}
