package com.budgetview.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import java.util.function.Predicate;
import com.budgetview.shared.model.BudgetArea;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

public class SeriesGroup {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static IntegerField BUDGET_AREA;
  public static DirectLink BUDGET_AREA_LINK;

  public static BooleanField EXPANDED;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("seriesGroup");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    BUDGET_AREA = builder.declareIntegerField("budgetArea");
    EXPANDED = builder.declareBooleanField("expanded", DefaultBoolean.create(true));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        BUDGET_AREA_LINK = Links.first(BUDGET_AREA_LINK, linkModel.getDirectLinkBuilder(null, "budgetArea", false).add(BUDGET_AREA, BudgetArea.ID).publish());
    });
    TYPE = builder.build();
  }

  public static BudgetArea getBudgetArea(Glob group) {
    return BudgetArea.get(group.get(BUDGET_AREA));
  }

  public static boolean isForProject(Glob group, GlobRepository repository) {
    return group != null && repository.contains(Project.TYPE, fieldEquals(Project.SERIES_GROUP, group.get(SeriesGroup.ID)));
  }

  public static Predicate<Glob> userCreatedGroups(final GlobRepository repository) {
    return new Predicate<Glob>() {
      public boolean test(Glob group) {
        return !isForProject(group, repository);
      }
    };
  }

  public static void deleteAll(Glob group, GlobRepository repository) {
    if (group == null) {
      return;
    }
    repository.startChangeSet();
    try {
      for (Glob series : repository.findLinkedTo(group, Series.GROUP_LINK)) {
        repository.update(series.getKey(), Series.GROUP, null);
      }
      repository.delete(group);
    }
    finally {
      repository.completeChangeSet();
    }
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 1;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeUtf8String(values.get(NAME));
      outputStream.writeInteger(values.get(BUDGET_AREA));
      outputStream.writeBoolean(values.get(EXPANDED));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(BUDGET_AREA, input.readInteger());
      fieldSetter.set(EXPANDED, input.readBoolean());
    }
  }
}
