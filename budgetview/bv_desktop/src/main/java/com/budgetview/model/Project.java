package com.budgetview.model;
import org.globsframework.ui.model.*;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultString;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import com.budgetview.desktop.model.ProjectStat;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.*;
import org.globsframework.model.format.GlobDump;
import org.globsframework.core.model.utils.GlobFieldsComparator;
import org.globsframework.utils.collections.Range;
import org.globsframework.core.utils.exceptions.UnexpectedApplicationState;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.util.HashSet;
import java.util.Set;

import static org.globsframework.core.model.FieldValue.value;
import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;
import static org.globsframework.core.model.utils.GlobMatchers.linkedTo;

public class Project {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static IntegerField SERIES_GROUP;
  public static DirectLink SERIES_GROUP_LINK;

  public static BooleanField ACTIVE;

  public static IntegerField PICTURE;
  public static DirectLink PICTURE_LINK;

  /**
   * @deprecated
   */
  public static IntegerField SERIES;
  public static DirectLink SERIES_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("project");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB, Required.UNIQUE_GLOB, DefaultString.create(""));
    SERIES_GROUP = builder.declareIntegerField("seriesGroup");
    ACTIVE = builder.declareBooleanField("active", DefaultBoolean.create(true));
    PICTURE = builder.declareIntegerField("picture");
    SERIES = builder.declareIntegerField("series");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        SERIES_GROUP_LINK = Links.first(SERIES_GROUP_LINK, linkModel.getDirectLinkBuilder(null, "seriesGroup", false).add(SERIES_GROUP, SeriesGroup.ID).publish());
        PICTURE_LINK = Links.first(PICTURE_LINK, linkModel.getDirectLinkBuilder(null, "picture", false).add(PICTURE, Picture.ID).publish());
        SERIES_LINK = Links.first(SERIES_LINK, linkModel.getDirectLinkBuilder(null, "series", false).add(SERIES, Series.ID).publish());
    });
    TYPE = builder.build();
  }

  public static Glob findProjectForGroup(Glob seriesGroup, GlobRepository repository) {
    return repository.findUnique(Project.TYPE, fieldEquals(Project.SERIES_GROUP, seriesGroup.get(SeriesGroup.ID)));
  }

  public static Glob findProject(Glob series, GlobRepository repository) {
    if (series == null) {
      return null;
    }
    GlobList items = GlobList.of(repository.getAll(ProjectItem.TYPE, linkedTo(series, ProjectItem.SERIES_LINK)));
    if (items.isEmpty()) {
      return null;
    }
    if (items.size() > 1) {
      throw new UnexpectedApplicationState("More than 1 project item for series " + series + " : " + items);
    }
    return repository.findLinkTarget(items.getFirst(), ProjectItem.PROJECT_LINK);
  }

  public static Range<Integer> getMonthRange(Glob project, GlobRepository repository) {
    Glob stat = repository.find(KeyBuilder.create(ProjectStat.TYPE, project.get(Project.ID)));
    if (stat == null) {
      return null;
    }
    Integer firstMonth = stat.get(ProjectStat.FIRST_MONTH);
    Integer lastMonth = stat.get(ProjectStat.LAST_MONTH);
    if (firstMonth == null || lastMonth == null) {
      return null;
    }
    return new Range<Integer>(firstMonth, lastMonth);
  }

  public static void sortItems(Glob project, GlobRepository repository) {
    GlobList items = GlobList.of(repository.findLinkedTo(project, ProjectItem.PROJECT_LINK))
      .sortSelf(new GlobFieldsComparator(ProjectItem.FIRST_MONTH, true,
                                         ProjectItem.ID, true));
    int sequenceNumber = 0;
    for (Glob item : items) {
      repository.update(item.getKey(), ProjectItem.SEQUENCE_NUMBER, sequenceNumber++);
    }
  }

  public static Set<Integer> getSeriesIds(GlobList projects, GlobRepository repository) {
    Set<Integer> seriesIds = new HashSet<Integer>();
    for (Glob project : projects) {
      seriesIds.addAll(getSeriesIds(project, repository));
    }
    return seriesIds;
  }

  public static Set<Integer> getSeriesIds(Glob project, GlobRepository repository) {
    return GlobList.of(repository.findLinkedTo(project, ProjectItem.PROJECT_LINK)).getValueSet(ProjectItem.SERIES);
  }

  public static void duplicate(Glob project, String newProjectName, int offset, GlobRepository repository) {
    repository.startChangeSet();
    try {
      Glob newProject = repository.create(TYPE,
                                          value(NAME, newProjectName),
                                          value(ACTIVE, true),
                                          value(PICTURE, project.get(PICTURE)));
      for (Glob item : repository.findLinkedTo(project, ProjectItem.PROJECT_LINK)) {
        ProjectItem.duplicate(item, item.get(ProjectItem.LABEL), newProject, offset, repository);
      }
    }
    finally {
      repository.completeChangeSet();
    }
  }

  public static void deleteAll(org.globsframework.core.model.Key key, GlobRepository repository) {
    repository.startChangeSet();
    try {
      Glob project = repository.find(key);
      if (project != null) {
        SeriesGroup.deleteAll(repository.findLinkTarget(project, Project.SERIES_GROUP_LINK), repository);
        for (Glob item : repository.findLinkedTo(project, ProjectItem.PROJECT_LINK)) {
          ProjectItem.deleteAll(item, repository);
        }
        repository.delete(ProjectStat.TYPE, linkedTo(project, ProjectStat.PROJECT_LINK));
      }
    }
    finally {
      repository.completeChangeSet();
    }
  }

  public static String toString(Glob project) {
    return GlobDump.init(project)
      .add(NAME)
      .add(ID)
      .add(ACTIVE)
      .toString();
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 5;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 5) {
        deserializeDataV5(fieldSetter, data);
      }
      else if (version == 4) {
        deserializeDataV4(fieldSetter, data);
      }
      else if (version == 3) {
        deserializeDataV3(fieldSetter, data);
      }
      else if (version == 2) {
        deserializeDataV2(fieldSetter, data);
      }
      else if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    public byte[] serializeData(FieldValues fieldValues) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput output = serializedByteArrayOutput.getOutput();
      output.writeUtf8String(fieldValues.get(Project.NAME));
      output.writeInteger(fieldValues.get(Project.SERIES_GROUP));
      output.writeBoolean(fieldValues.get(Project.ACTIVE));
      output.writeInteger(fieldValues.get(Project.PICTURE));
      return serializedByteArrayOutput.toByteArray();
    }

    private void deserializeDataV5(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Project.NAME, input.readUtf8String());
      fieldSetter.set(Project.SERIES_GROUP, input.readInteger());
      fieldSetter.set(Project.ACTIVE, input.readBoolean());
      fieldSetter.set(Project.PICTURE, input.readInteger());
    }

    private void deserializeDataV4(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Project.NAME, input.readUtf8String());
      fieldSetter.set(Project.SERIES_GROUP, input.readInteger());
      fieldSetter.set(Project.ACTIVE, input.readBoolean());
      fieldSetter.set(Project.PICTURE, input.readInteger());
      input.readInteger(); // Project.DEFAULT_ACCOUNT
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Project.NAME, input.readUtf8String());
      fieldSetter.set(Project.SERIES_GROUP, input.readInteger());
      fieldSetter.set(Project.ACTIVE, input.readBoolean());
      fieldSetter.set(Project.PICTURE, input.readInteger());
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Project.NAME, input.readUtf8String());
      fieldSetter.set(Project.SERIES, input.readInteger());
      fieldSetter.set(Project.ACTIVE, input.readBoolean());
      fieldSetter.set(Project.PICTURE, input.readInteger());
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(Project.NAME, input.readUtf8String());
      fieldSetter.set(Project.SERIES, input.readInteger());
      input.readDouble(); // Project.TOTAL_AMOUNT not used anymore;
    }
  }
}
