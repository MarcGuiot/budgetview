package com.budgetview.model;

import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class AddOns {
  public static final Integer SINGLETON_ID = 0;
  public static org.globsframework.core.model.Key KEY;

  public static GlobType TYPE;

  public static IntegerField ID;

  public static BooleanField EXTRA_RANGE;
  public static BooleanField PROJECTS;
  public static BooleanField GROUPS;
  public static BooleanField ANALYSIS;
  public static BooleanField MOBILE;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("addOns");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    EXTRA_RANGE = builder.declareBooleanField("extraRange");
    PROJECTS = builder.declareBooleanField("projects");
    GROUPS = builder.declareBooleanField("groups");
    ANALYSIS = builder.declareBooleanField("analysis");
    MOBILE = builder.declareBooleanField("mobile");
    TYPE = builder.build();
    KEY = KeyBuilder.create(TYPE, SINGLETON_ID);
  }

  public static Glob get(GlobRepository repository) {
    return repository.get(KEY);
  }

  public static boolean isEnabled(BooleanField field, GlobRepository repository) {
    Glob addons = repository.find(KEY);
    return addons != null && addons.isTrue(field);
  }

  public static void setEnabled(BooleanField field, GlobRepository repository, boolean enabled) {
    repository.update(AddOns.KEY, field, enabled);
  }

  public static void setAllEnabled(GlobRepository repository, boolean enabled) {
    repository.startChangeSet();
    try {
      for (Field field : TYPE.getFields()) {
        if (field instanceof BooleanField) {
          repository.update(KEY, field, enabled);
        }
      }
    }
    finally {
      repository.completeChangeSet();
    }
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 3;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeBoolean(values.get(EXTRA_RANGE));
      outputStream.writeBoolean(values.get(PROJECTS));
      outputStream.writeBoolean(values.get(GROUPS));
      outputStream.writeBoolean(values.get(ANALYSIS));
      outputStream.writeBoolean(values.get(MOBILE));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 3) {
        deserializeDataV3(fieldSetter, data);
      }
      else if (version == 2) {
        deserializeDataV2(fieldSetter, data);
      }
      else if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(EXTRA_RANGE, input.readBoolean());
      fieldSetter.set(PROJECTS, input.readBoolean());
      fieldSetter.set(GROUPS, input.readBoolean());
      fieldSetter.set(ANALYSIS, input.readBoolean());
      fieldSetter.set(MOBILE, input.readBoolean());
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      Boolean projects = input.readBoolean();
      fieldSetter.set(EXTRA_RANGE, projects);
      fieldSetter.set(PROJECTS, projects);
      fieldSetter.set(GROUPS, input.readBoolean());
      fieldSetter.set(ANALYSIS, input.readBoolean());
      fieldSetter.set(MOBILE, input.readBoolean());
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      Boolean projects = input.readBoolean();
      fieldSetter.set(EXTRA_RANGE, projects);
      fieldSetter.set(PROJECTS, projects);
      fieldSetter.set(GROUPS, input.readBoolean());
      fieldSetter.set(ANALYSIS, input.readBoolean());
      fieldSetter.set(MOBILE, projects);
    }
  }
}
