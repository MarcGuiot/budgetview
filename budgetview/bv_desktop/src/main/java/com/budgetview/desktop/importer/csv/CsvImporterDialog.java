package com.budgetview.desktop.importer.csv;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import com.budgetview.desktop.components.dialogs.CancelAction;
import com.budgetview.desktop.components.dialogs.PicsouDialog;
import com.budgetview.io.importer.csv.CsvReader;
import com.budgetview.io.importer.csv.CsvType;
import com.budgetview.io.importer.csv.utils.InvalidCsvFileFormat;
import com.budgetview.io.importer.utils.TypedInputStream;
import com.budgetview.model.*;
import com.budgetview.utils.Lang;
import org.globsframework.gui.GlobsPanelBuilder;
import org.globsframework.gui.splits.PanelBuilder;
import org.globsframework.gui.splits.repeat.RepeatComponentFactory;
import org.globsframework.gui.splits.utils.Disposable;
import org.globsframework.gui.splits.utils.GuiUtils;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.repository.LocalGlobRepository;
import org.globsframework.core.model.repository.LocalGlobRepositoryBuilder;
import org.globsframework.core.model.utils.GlobBuilder;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.utils.Log;
import org.globsframework.core.utils.Ref;
import org.globsframework.core.utils.Strings;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.exceptions.InvalidFormat;
import org.globsframework.core.utils.exceptions.ItemAlreadyExists;
import org.globsframework.core.utils.exceptions.OperationCancelled;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;
import java.util.List;

import static org.globsframework.core.model.FieldValue.value;

public class CsvImporterDialog {

  private LocalGlobRepository localRepository;
  private GlobRepository initialRepository;

  private GlobList globs = new GlobList();
  private final List<FieldAssociation> associations = new ArrayList<FieldAssociation>();
  private TypedInputStream inputStream;

  private final PicsouDialog dialog;
  private final GlobsPanelBuilder builder;
  private boolean cancelled;
  private JEditorPane messageField;
  private CsvImporterDialog.OkAction okAction;

  public CsvImporterDialog(Window parent, TypedInputStream inputStream, GlobRepository initialRepository,
                           GlobRepository repository, Directory directory) throws IOException, InvalidFormat {
    this.initialRepository = initialRepository;

    this.localRepository =
      LocalGlobRepositoryBuilder.init(repository)
        .copy(CsvMapping.TYPE, ImportedSeries.TYPE)
        .get();

    builder = new GlobsPanelBuilder(getClass(), "/layout/importexport/csvImporterDialog.splits",
                                    localRepository, directory);

    initAssociations(inputStream);
    builder.addRepeat("csvAssociationsRepeat", associations, new CsvImporterFieldRepeatComponentFactory());

    messageField = GuiUtils.createReadOnlyHtmlComponent("blah");
    builder.add("message", messageField);

    this.dialog = PicsouDialog.create(this, parent, directory);
    this.okAction = new OkAction();
    dialog.registerDisposable(new Disposable() {
      public void dispose() {
        builder.dispose();
      }
    });
    this.dialog.addPanelWithButtons(builder.<JPanel>load(), okAction, new CancelAction(dialog) {
      public void actionPerformed(ActionEvent e) {
        cancelled = true;
        super.actionPerformed(e);
      }
    });

    updateMessage();
  }

  public GlobList show() throws OperationCancelled {
    if (globs.isEmpty()) {
      return globs;
    }
    dialog.pack();
    GuiUtils.showCentered(dialog);
    builder.dispose();
    if (cancelled) {
      throw new OperationCancelled("CSV import cancelled");
    }
    return globs;
  }

  private static class FieldAssociation {
    public final StringField fileField;
    public CsvType.Mapper mapper;

    public FieldAssociation(StringField fileField) {
      this.fileField = fileField;
    }
  }

  private void initAssociations(TypedInputStream inputStream) throws IOException {
    this.inputStream = inputStream;

    InvalidCsvFileFormat lastError = null;
    int ignoreFirstLine = 0;
    while (true) {
      globs.clear();
      associations.clear();

      BufferedReader reader = getReader();
      String firstLine = readSkipEmpty(reader);
      for (int i = 0; i < ignoreFirstLine; i++) {
        firstLine = readSkipEmpty(reader);
      }

      if (Strings.isNotEmpty(firstLine)) {

        CsvSeparator separator = null;
        try {
          separator = CsvReader.findSeparator(firstLine);

          Ref<Boolean> ignoreLastEmptyEntry = new Ref<Boolean>(false);
          GlobType type = createGlobType(firstLine, separator, ignoreLastEmptyEntry);

          if (type != null && parseLineGlobs(reader, type, separator, ignoreLastEmptyEntry.get())) {

            List<Field> fields = Arrays.asList(type.getFields()).subList(1, type.getFieldCount());
            for (Field field : fields) {
              FieldAssociation association = new FieldAssociation((StringField)field);
              associations.add(association);
            }
            presetAssociations();
            return;
          }
        }
        catch (ItemAlreadyExists exists) {
        }
        catch (InvalidCsvFileFormat format) {
          lastError = format;
        }
        ignoreFirstLine++;
      }
      else {
        if (lastError != null) {
          throw lastError;
        }
        return;
      }
    }
  }

  private boolean parseLineGlobs(BufferedReader reader, GlobType type,
                                 CsvSeparator separator, boolean ignoreLastEmptyEntry) throws IOException {
    List<String> elements = split(reader, separator, ignoreLastEmptyEntry);
    int expectedCount = type.getFieldCount() - 1;
    while (elements != null) {
      if (Math.abs(elements.size() - expectedCount) > 2) {
        return false;
      }
      GlobBuilder globBuilder = GlobBuilder.init(type);
      int i = 1;
      for (String element : elements) {
        if (i < type.getFieldCount()) {
          StringField field = (StringField) type.getField(i);
          globBuilder.set(field, element);
        }
        i++;
      }
      globs.add(globBuilder.get());
      elements = split(reader, separator, ignoreLastEmptyEntry);
    }
    return true;
  }

  private List<String> split(BufferedReader reader, CsvSeparator separator, boolean ignoreLastEmptyEntry) throws IOException {
    List<String> elements = CsvReader.parseLine(readSkipEmpty(reader), separator);
    if (ignoreLastEmptyEntry) {
      if (elements != null && elements.size() > 1) {
        String remove = elements.remove(elements.size() - 1);
        if (Strings.isNotEmpty(remove)) {
          Log.write("[CSV] Incorrect content: " + elements + " - last element should be empty");
        }
      }
    }
    return elements;
  }

  private String readSkipEmpty(BufferedReader reader) throws IOException {
    String line = reader.readLine();
    while (line != null && line.trim().length() == 0) {
      line = reader.readLine();
    }
    return line;
  }

  private GlobType createGlobType(String firstLine, CsvSeparator separator, Ref<Boolean> ignoreLastEmptyEntry) {
    GlobTypeBuilder typeBuilder = GlobTypeBuilderFactory.create("CSV");
    typeBuilder.declareIntegerField("ID", KeyField.ZERO);
    List<String> elements = CsvReader.parseLine(firstLine, separator);
    int added = 0;
    for (int i = 0; i < elements.size(); i++) {
      String element = elements.get(i);
      if (Strings.isNullOrEmpty(element)) {
        if (added > 3 && elements.size() - 1 == i) {
          ignoreLastEmptyEntry.set(true);
        }
        else {
          return null;
        }
      }
      else {
        added++;
        typeBuilder.declareStringField(element);
      }
    }
    return typeBuilder.build();
  }

  private void presetAssociations() {
    Map<String, CsvType.Mapper> csvTypesByName = new HashMap<String, CsvType.Mapper>();
    for (CsvType.Mapper mapper : CsvType.getMappers()) {
      for (String fieldName : mapper.defaultFieldNames) {
        csvTypesByName.put(normalize(fieldName), mapper);
      }
    }
    for (Glob csvMapping : initialRepository.getAll(CsvMapping.TYPE)) {
      csvTypesByName.put(normalize(csvMapping.get(CsvMapping.FIELD_NAME)),
                         CsvType.get(csvMapping.get(CsvMapping.CSV_TYPE_NAME)));
    }
    for (FieldAssociation association : associations) {
      CsvType.Mapper mapper = csvTypesByName.get(normalize(association.fileField.getName()));
      if (mapper != null) {
        association.mapper = mapper;
      }
    }
  }

  private String normalize(String fieldName) {
    return Strings.unaccent(fieldName.toLowerCase())
      .replace("-", " ")
      .replace("\"", "")
      .trim();
  }

  private BufferedReader getReader() {
    return new BufferedReader(inputStream.getBestProbableReader());
  }

  private void updateMessage() {
    String message = getMessage();
    if (Strings.isNullOrEmpty(message)) {
      messageField.setText(Lang.get("import.csv.message.complete"));
      okAction.setEnabled(true);
    }
    else {
      messageField.setText(message);
      okAction.setEnabled(false);
    }
  }

  private String getMessage() {
    Set<StringField> actualTypes = new HashSet<StringField>();
    for (FieldAssociation association : associations) {
      if (association.mapper != null) {
        actualTypes.add(association.mapper.field);
      }
    }

    if (actualTypes.contains(CsvType.AMOUNT)) {
      if (actualTypes.contains(CsvType.DEBIT)) {
        return Lang.get("import.csv.message.amountAndDebit");
      }
      else if (actualTypes.contains(CsvType.CREDIT)) {
        return Lang.get("import.csv.message.amountAndCredit");
      }
    }

    List<CsvType.Mapper> missingMappers = new ArrayList<CsvType.Mapper>();
    if (!actualTypes.contains(CsvType.BANK_DATE)) {
      missingMappers.add(CsvType.get(CsvType.BANK_DATE));
    }
    if (!actualTypes.contains(CsvType.LABEL)) {
      missingMappers.add(CsvType.get(CsvType.LABEL));
    }
    if (!actualTypes.contains(CsvType.AMOUNT) &&
        !actualTypes.contains(CsvType.DEBIT) &&
        !actualTypes.contains(CsvType.CREDIT)) {
      missingMappers.add(CsvType.get(CsvType.AMOUNT));
    }
    else if (actualTypes.contains(CsvType.DEBIT) &&
             !actualTypes.contains(CsvType.CREDIT)) {
      missingMappers.add(CsvType.get(CsvType.CREDIT));
    }
    else if (!actualTypes.contains(CsvType.DEBIT) &&
             actualTypes.contains(CsvType.CREDIT)) {
      missingMappers.add(CsvType.get(CsvType.DEBIT));
    }

    List<String> names = new ArrayList<String>();
    for (CsvType.Mapper mapper : missingMappers) {
      names.add(mapper.name);
    }
    if (missingMappers.isEmpty()) {
      return null;
    }
    else if (missingMappers.size() == 1) {
      return Lang.get("import.csv.message.missing.one", names.get(0));
    }
    else {
      return Lang.get("import.csv.message.missing.many", Strings.joinWithSeparator(", ", names));
    }
  }

  private class CsvImporterFieldRepeatComponentFactory implements RepeatComponentFactory<FieldAssociation> {

    private static final int MAX_LABEL_LENGTH = 40;

    public void registerComponents(PanelBuilder cellBuilder, final FieldAssociation fieldAssociation) {
      final StringField field = fieldAssociation.fileField;

      String firstLineContent = Strings.cut(field.getName(), MAX_LABEL_LENGTH);
      cellBuilder.add("first", new JLabel(firstLineContent));

      String secondLineContent = globs.size() > 0 ? Strings.cut(globs.get(0).get(field), MAX_LABEL_LENGTH) : "";
      cellBuilder.add("second", new JLabel(secondLineContent));

      CsvReader.TextType textType = null;
      for (Glob glob : globs) {
        if (textType == null) {
          textType = CsvReader.getTextType(glob.get(field));
        }
        else {
          CsvReader.TextType tmp = CsvReader.getTextType(glob.get(field));
          if (tmp != textType) {
            textType = null;
          }
          break;
        }
      }

      CsvType.Mapper[] mappers = CsvType.getMappers(textType);

      final JComboBox combo = new JComboBox(mappers);
      if (fieldAssociation.mapper != null) {
        combo.setSelectedItem(fieldAssociation.mapper);
      }
      combo.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          fieldAssociation.mapper = (CsvType.Mapper)combo.getSelectedItem();
          updateMessage();
        }
      });
      cellBuilder.add("dataName", combo);
    }
  }

  private class OkAction extends AbstractAction {
    public OkAction() {
      super(Lang.get("ok"));
    }

    public void actionPerformed(ActionEvent e) {
      validate();
      dialog.setVisible(false);
    }
  }

  private void validate() {
    int accountId = localRepository.create(RealAccount.TYPE).get(RealAccount.ID);
    for (Glob glob : globs) {
      String envelope = "";
      String subEnvelope = "";
      Glob targetGlob = localRepository.create(ImportedTransaction.TYPE,
                                               value(ImportedTransaction.IMPORT_TYPE, ImportType.CSV.getId()));
      for (FieldAssociation association : associations) {
        if (association.mapper == null || association.mapper.field == CsvType.NOT_IMPORTED) {
          continue;
        }
        if (association.mapper.importedTransactionField != null) {
          localRepository.update(targetGlob.getKey(), association.mapper.importedTransactionField,
                                 association.mapper.converter.convert(targetGlob.getValue(association.mapper.importedTransactionField),
                                                                      glob.get(association.fileField)));
        }
        else if (association.mapper.field == CsvType.ENVELOPE) {
          envelope = glob.get(association.fileField);
        }
        else if (association.mapper.field == CsvType.SUB_ENVELOPE) {
          subEnvelope = glob.get(association.fileField);
        }
      }
      String newSeries = envelope + (Strings.isNotEmpty(subEnvelope) ? ":" + subEnvelope : "");
      if (Strings.isNotEmpty(newSeries)) {
        Glob series = GlobList.of(localRepository.getAll(ImportedSeries.TYPE, GlobMatchers.fieldEquals(ImportedSeries.NAME, newSeries))).getFirst();
        if (series == null) {
          series = localRepository.create(ImportedSeries.TYPE, value(ImportedSeries.NAME, newSeries));
        }
        int seriesId = series.get(ImportedSeries.ID);
        localRepository.update(targetGlob.getKey(), ImportedTransaction.SERIES, seriesId);
      }
      localRepository.update(targetGlob.getKey(), ImportedTransaction.ACCOUNT, accountId);
    }
    initialRepository.deleteAll(CsvMapping.TYPE);
    for (FieldAssociation associate : associations) {
      if (associate.mapper != null) {
        initialRepository.create(CsvMapping.TYPE,
                                 value(CsvMapping.FIELD_NAME, associate.fileField.getName()),
                                 value(CsvMapping.CSV_TYPE_NAME, associate.mapper.field.getName()));
      }
    }
    localRepository.commitChanges(true);
  }
}
