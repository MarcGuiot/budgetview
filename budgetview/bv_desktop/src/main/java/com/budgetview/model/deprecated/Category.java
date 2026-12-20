package com.budgetview.model.deprecated;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.support.JavaStrings;
import org.globsframework.core.model.KeyBuilder;
import com.budgetview.shared.utils.GlobSerializer;
import com.budgetview.utils.Lang;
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

/**
 * @deprecated
 */
public class Category {

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField NAME;

  public static StringField INNER_NAME;

  public static IntegerField MASTER;
  public static DirectLink MASTER_LINK;

  public static BooleanField SYSTEM;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("category");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    NAME = builder.declareStringField("name");
    INNER_NAME = builder.declareStringField("innerName", NamingField.UNIQUE_GLOB);
    MASTER = builder.declareIntegerField("master");
    SYSTEM = builder.declareBooleanField("system");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        MASTER_LINK = Links.first(MASTER_LINK, linkModel.getDirectLinkBuilder(null, "master", false).add(MASTER, Category.ID).publish());
    });
    TYPE = builder.build();
  }

  public static String getName(Integer categoryId, GlobRepository repository) {
    Glob category = repository.get(KeyBuilder.create(TYPE, categoryId));
    String name = category.get(NAME);
    if (name != null) {
      return name;
    }

    String innerName = category.get(Category.INNER_NAME);
    String translation = Lang.find("category." + innerName);
    if (translation != null) {
      return translation;
    }

    return innerName;
  }

  public static class Serializer implements GlobSerializer {

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeUtf8String(values.get(NAME));
      outputStream.writeUtf8String(values.get(INNER_NAME));
      outputStream.writeInteger(values.get(MASTER));
      outputStream.writeBoolean(values.get(SYSTEM));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
      else if (version == 2) {
        deserializeDataV2(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, JavaStrings.read(input));
      fieldSetter.set(INNER_NAME, JavaStrings.read(input));
      fieldSetter.set(MASTER, input.readInteger());
      fieldSetter.set(SYSTEM, input.readBoolean());
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(NAME, input.readUtf8String());
      fieldSetter.set(INNER_NAME, input.readUtf8String());
      fieldSetter.set(MASTER, input.readInteger());
      fieldSetter.set(SYSTEM, input.readBoolean());
    }

    public int getWriteVersion() {
      return 2;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }
  }

}
