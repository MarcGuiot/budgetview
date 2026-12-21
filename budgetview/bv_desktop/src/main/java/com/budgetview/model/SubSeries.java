package com.budgetview.model;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.NotUniqueIndex;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class SubSeries {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField SERIES;
  public static DirectLink SERIES_LINK;

  public static StringField NAME;

  public static NotUniqueIndex SERIES_INDEX;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("subSeries");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    SERIES = builder.declareIntegerField("series");
    NAME = builder.declareStringField("name", NamingField.UNIQUE_GLOB);
    builder.addAnnotation(DbIndex.notUnique("SERIES_INDEX", SERIES));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        SERIES_LINK = Links.first(SERIES_LINK, linkModel.getDirectLinkBuilder(null, "series", false).add(SERIES, Series.ID).publish());
    });
    TYPE = builder.build();
    SERIES_INDEX = (NotUniqueIndex) DbIndex.findIndex(TYPE, "SERIES_INDEX");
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
      output.writeInteger(fieldValues.get(SubSeries.SERIES));
      output.writeUtf8String(fieldValues.get(SubSeries.NAME));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(SubSeries.SERIES, input.readInteger());
      fieldSetter.set(SubSeries.NAME, input.readUtf8String());
    }
  }
}