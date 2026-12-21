package com.budgetview.model;
import org.globsframework.ui.model.*;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.annotations.DefaultInteger;
import org.globsframework.core.metamodel.annotations.Required;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.MultiFieldUniqueIndex;
import org.globsframework.core.model.*;
import org.globsframework.core.model.utils.GlobMatchers;
import org.globsframework.core.utils.exceptions.InvalidState;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import static org.globsframework.core.model.FieldValue.value;

public class SeriesBudget {
  public static GlobType TYPE;

  public static IntegerField ID;

  public static IntegerField SERIES;
  public static DirectLink SERIES_LINK;

  public static IntegerField MONTH;
  public static DirectLink MONTH_LINK;

  public static DoubleField PLANNED_AMOUNT;

  public static DoubleField ACTUAL_AMOUNT;

  public static IntegerField DAY;

  public static BooleanField ACTIVE;

  public static MultiFieldUniqueIndex SERIES_INDEX;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("seriesBudget");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    SERIES = builder.declareIntegerField("series", Required.UNIQUE_GLOB);
    MONTH = builder.declareIntegerField("month", Required.UNIQUE_GLOB);
    PLANNED_AMOUNT = builder.declareDoubleField("plannedAmount", DoublePrecision.create(4));
    ACTUAL_AMOUNT = builder.declareDoubleField("actualAmount", DoublePrecision.create(4));
    DAY = builder.declareIntegerField("day", Required.UNIQUE_GLOB, DefaultInteger.create(1));
    ACTIVE = builder.declareBooleanField("active", Required.UNIQUE_GLOB);
    builder.addAnnotation(DbIndex.unique("SERIES_INDEX", SERIES, MONTH));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        SERIES_LINK = Links.first(SERIES_LINK, linkModel.getDirectLinkBuilder(null, "series", true).add(SERIES, Series.ID).publish());
        MONTH_LINK = Links.first(MONTH_LINK, linkModel.getDirectLinkBuilder(null, "month", true).add(MONTH, Month.ID).publish());
    });
    TYPE = builder.build();
    SERIES_INDEX = (MultiFieldUniqueIndex) DbIndex.findIndex(TYPE, "SERIES_INDEX");
  }

  public static GlobList getAll(Glob series, GlobRepository repository) {
    return getAll(series.get(Series.ID), repository);

  }

  public static GlobList getAll(Integer seriesId, GlobRepository repository) {
    return GlobList.of(repository
      .findByIndex(SeriesBudget.SERIES_INDEX, SeriesBudget.SERIES, seriesId)
      .getGlobs());
  }

  public static GlobList getAll(Integer seriesId, Integer monthId, GlobRepository repository) {
    return GlobList.of(repository
      .findByIndex(SeriesBudget.SERIES_INDEX, SeriesBudget.SERIES, seriesId)
      .findByIndex(SeriesBudget.MONTH, monthId)
      .getGlobs());
  }

  public static void deleteAllForSeries(Glob series, GlobRepository repository) {
    repository.delete(SeriesBudget.TYPE, GlobMatchers.fieldEquals(SeriesBudget.SERIES, series.get(Series.ID)));
  }

  public static Glob get(Integer seriesId, Integer monthId, GlobRepository repository) {
    return GlobList.of(repository
      .findByIndex(SeriesBudget.SERIES_INDEX, SeriesBudget.SERIES, seriesId)
      .findByIndex(SeriesBudget.MONTH, monthId)
      .getGlobs())
      .getFirst();
  }

  public static Glob findOrCreate(Integer seriesId, Integer monthId, GlobRepository repository) {
    Glob result = find(seriesId, monthId, repository);
    if (result != null) {
      return result;
    }
    return repository.create(SeriesBudget.TYPE,
                             value(SeriesBudget.SERIES, seriesId),
                             value(SeriesBudget.MONTH, monthId));
  }

  public static Glob find(Integer seriesId, Integer monthId, GlobRepository repository) {
    GlobList list = getAll(seriesId, monthId, repository);
    if (list.size() > 1) {
      throw new InvalidState("Only one budget should exist for " + seriesId + " / " + monthId);
    }
    if (list.size() == 1) {
      return list.getFirst();
    }
    return null;
  }

  public static class Serializer implements GlobSerializer {

    public byte[] serializeData(FieldValues fieldValues) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput output = serializedByteArrayOutput.getOutput();
      output.writeInteger(fieldValues.get(SeriesBudget.SERIES));
      output.writeInteger(fieldValues.get(SeriesBudget.MONTH));
      output.writeDouble(fieldValues.get(SeriesBudget.PLANNED_AMOUNT));
      output.writeInteger(fieldValues.get(SeriesBudget.DAY));
      output.writeBoolean(fieldValues.get(SeriesBudget.ACTIVE));
      output.writeDouble(fieldValues.get(SeriesBudget.ACTUAL_AMOUNT));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
      if (version == 2) {
        deserializeDataV2(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(SeriesBudget.SERIES, input.readInteger());
      fieldSetter.set(SeriesBudget.MONTH, input.readInteger());
      fieldSetter.set(SeriesBudget.PLANNED_AMOUNT, input.readDouble());
      fieldSetter.set(SeriesBudget.DAY, input.readInteger());
      fieldSetter.set(SeriesBudget.ACTIVE, input.readBoolean());
      fieldSetter.set(SeriesBudget.ACTUAL_AMOUNT, null);
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(SeriesBudget.SERIES, input.readInteger());
      fieldSetter.set(SeriesBudget.MONTH, input.readInteger());
      fieldSetter.set(SeriesBudget.PLANNED_AMOUNT, input.readDouble());
      fieldSetter.set(SeriesBudget.DAY, input.readInteger());
      fieldSetter.set(SeriesBudget.ACTIVE, input.readBoolean());
      fieldSetter.set(SeriesBudget.ACTUAL_AMOUNT, input.readDouble());
    }

    public int getWriteVersion() {
      return 2;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      return true;
    }
  }
}
