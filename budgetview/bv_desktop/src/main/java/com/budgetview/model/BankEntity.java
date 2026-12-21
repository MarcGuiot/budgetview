package com.budgetview.model;
import org.globsframework.ui.model.*;

import org.globsframework.support.SerializedByteArrayOutput;
import org.globsframework.support.SerializedInputOutputFactory;
import org.globsframework.support.Links;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.model.*;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.core.model.*;
import org.globsframework.core.utils.exceptions.ItemAmbiguity;
import org.globsframework.core.utils.exceptions.ItemNotFound;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import static org.globsframework.core.model.utils.GlobMatchers.fieldEquals;

public class BankEntity {

  public static final Integer GENERIC_BANK_ENTITY_ID = -1;

  public static GlobType TYPE;

  public static IntegerField ID;

  public static StringField LABEL;

  public static IntegerField BANK;
  public static DirectLink BANK_LINK;

  public static StringField URL;

  public static Glob getBank(Glob bankEntity, GlobRepository repository) {
    Glob bank = repository.findLinkTarget(bankEntity, BANK_LINK);
    if (bank == null) {
      throw new ItemNotFound("BankEntity with no bank: " + bankEntity);
    }
    return bank;
  }

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("bankEntity");
    ID = builder.declareIntegerField("id", KeyField.ZERO);
    LABEL = builder.declareStringField("label", NamingField.UNIQUE_GLOB);
    BANK = builder.declareIntegerField("bank");
    URL = builder.declareStringField("url");
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        BANK_LINK = Links.first(BANK_LINK, linkModel.getDirectLinkBuilder(null, "bank", false).add(BANK, Bank.ID).publish());
    });
    TYPE = builder.build();
  }

  public static Integer find(String bankEntityLabel, GlobRepository repository) throws ItemAmbiguity {
    GlobList entities = GlobList.of(repository.getAll(BankEntity.TYPE, fieldEquals(BankEntity.LABEL, bankEntityLabel)));
    if (entities.size() > 1) {
      throw new ItemAmbiguity("Several bank entities found with label " + bankEntityLabel);
    }
    if (entities.size() == 1) {
      return entities.getFirst().get(BankEntity.ID);
    }
    return null;
  }

  public static void setLabelIfNeeded(Glob bankEntity, GlobRepository repository) {
    if (bankEntity.get(LABEL) == null) {
      repository.update(bankEntity.getKey(), LABEL, Integer.toString(bankEntity.get(ID)));
    }
  }

  public static class Serializer implements GlobSerializer {

    public int getWriteVersion() {
      return 2;
    }

    public boolean shouldBeSaved(GlobRepository repository, FieldValues fieldValues) {
      Glob glob = repository.find(KeyBuilder.create(Bank.TYPE, fieldValues.get(BANK)));
      if (glob != null){
        return glob.isTrue(Bank.USER_CREATED);
      }
      return false;
    }

    public byte[] serializeData(FieldValues values) {
      SerializedByteArrayOutput serializedByteArrayOutput = new SerializedByteArrayOutput();
      SerializedOutput outputStream = serializedByteArrayOutput.getOutput();
      outputStream.writeInteger(values.get(BANK));
      outputStream.writeUtf8String(values.get(LABEL));
      outputStream.writeUtf8String(values.get(URL));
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
        deserializeDataV1(fieldSetter, data, id);
      }
    }

    private void deserializeDataV3(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(LABEL, input.readUtf8String());
      fieldSetter.set(URL, input.readUtf8String());
    }

    private void deserializeDataV2(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(LABEL, input.readUtf8String());
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data, Integer id) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(BANK, input.readInteger());
      fieldSetter.set(LABEL, Integer.toString(id));
    }
  }

}
