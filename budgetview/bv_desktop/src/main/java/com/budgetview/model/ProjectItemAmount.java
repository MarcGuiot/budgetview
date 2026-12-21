package com.budgetview.model;
import org.globsframework.ui.model.*;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.annotations.DefaultDouble;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.MultiFieldUniqueIndex;
import org.globsframework.core.model.*;
import org.globsframework.core.utils.exceptions.InvalidState;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import static org.globsframework.core.model.FieldValue.value;

public class ProjectItemAmount {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField PROJECT_ITEM;
  public static DirectLink PROJECT_ITEM_LINK;

  public static IntegerField MONTH;

  public static DoubleField PLANNED_AMOUNT;

  public static MultiFieldUniqueIndex PROJECT_ITEM_INDEX;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("projectItemAmount");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    PROJECT_ITEM = builder.declareIntegerField("projectItem");
    MONTH = builder.declareIntegerField("month");
    PLANNED_AMOUNT = builder.declareDoubleField("plannedAmount", DefaultDouble.create(0.00), DoublePrecision.create(4));
    builder.addAnnotation(DbIndex.unique("PROJECT_ITEM_INDEX", PROJECT_ITEM, MONTH));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        PROJECT_ITEM_LINK = Links.first(PROJECT_ITEM_LINK, linkModel.getDirectLinkBuilder(null, "projectItem", false).add(PROJECT_ITEM, ProjectItem.ID).publish());
    });
    TYPE = builder.build();
    PROJECT_ITEM_INDEX = (MultiFieldUniqueIndex) DbIndex.findIndex(TYPE, "PROJECT_ITEM_INDEX");
  }

  public static Glob findOrCreate(Integer projectItemId, Integer monthId, GlobRepository repository) {
    Glob existing = findUnique(projectItemId, monthId, repository);
    if (existing != null) {
      return existing;
    }
    return repository.create(TYPE,
                             value(PROJECT_ITEM, projectItemId),
                             value(MONTH, monthId));
  }

  public static Glob findUnique(Integer projectItemId, Integer monthId, GlobRepository repository) {
    GlobList all = getAll(projectItemId, monthId, repository);
    if (all.isEmpty()) {
      return null;
    }
    if (all.size() > 1) {
      throw new InvalidState("There should be only one item amount per projectItem and month - actual: " + all);
    }
    return all.getFirst();
  }

  public static GlobList getAll(Integer projectItemId, Integer monthId, GlobRepository repository) {
    return GlobList.of(repository
      .findByIndex(PROJECT_ITEM_INDEX, PROJECT_ITEM, projectItemId)
      .findByIndex(MONTH, monthId)
      .getGlobs());
  }

  public static class Serializer implements GlobSerializer {
    public int getWriteVersion() {
      return 1;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues fieldValues) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput output = serializedByteArrayOutput.getOutput();
      output.writeInteger(fieldValues.get(PROJECT_ITEM));
      output.writeInteger(fieldValues.get(MONTH));
      output.writeDouble(fieldValues.get(PLANNED_AMOUNT));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(PROJECT_ITEM, input.readInteger());
      fieldSetter.set(MONTH, input.readInteger());
      fieldSetter.set(PLANNED_AMOUNT, input.readDouble());
    }
  }
}
