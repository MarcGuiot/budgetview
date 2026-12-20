package com.budgetview.model.deprecated;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.model.Series;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

/** @deprecated */
public class SeriesToCategory {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField SERIES;
  public static DirectLink SERIES_LINK;

  public static IntegerField CATEGORY;
  public static DirectLink CATEGORY_LINK;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("seriesToCategory");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    SERIES = builder.declareIntegerField("series");
    CATEGORY = builder.declareIntegerField("category");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        SERIES_LINK = Links.first(SERIES_LINK, linkModel.getDirectLinkBuilder(null, "series", false).add(SERIES, Series.ID).publish());
        CATEGORY_LINK = Links.first(CATEGORY_LINK, linkModel.getDirectLinkBuilder(null, "category", false).add(CATEGORY, Category.ID).publish());
    });
    TYPE = builder.build();
  }

  public static class Serializer implements GlobSerializer {

    public byte[] serializeData(FieldValues fieldValues) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput output = serializedByteArrayOutput.getOutput();
      output.writeInteger(fieldValues.get(SeriesToCategory.SERIES));
      output.writeInteger(fieldValues.get(SeriesToCategory.CATEGORY));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(SeriesToCategory.SERIES, input.readInteger());
      fieldSetter.set(SeriesToCategory.CATEGORY, input.readInteger());
    }

    public int getWriteVersion() {
      return 1;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }
  }

}
