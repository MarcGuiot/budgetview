package com.budgetview.model;

import org.globsframework.support.Links;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.links.DirectLink;
import org.globsframework.core.metamodel.MutableGlobLinkModel;
import org.globsframework.core.metamodel.annotations.DefaultBoolean;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import com.budgetview.shared.utils.GlobSerializer;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.fields.BooleanField;
import org.globsframework.core.model.FieldSetter;
import org.globsframework.core.model.FieldValues;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class ProjectAccountGraph {
  public static GlobType TYPE;

  public static IntegerField ACCOUNT;
  public static DirectLink ACCOUNT_LINK;

  public static BooleanField SHOW;

  static {
    GlobTypeBuilder builder = GlobTypeBuilderFactory.create("projectAccountGraph");
    ACCOUNT = builder.declareIntegerField("account", KeyField.ZERO);
    SHOW = builder.declareBooleanField("show", DefaultBoolean.create(true));
    builder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {
        ACCOUNT_LINK = Links.first(ACCOUNT_LINK, linkModel.getDirectLinkBuilder(null, "account", false).add(ACCOUNT, Account.ID).publish());
    });
    TYPE = builder.build();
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
      output.writeBoolean(fieldValues.get(ProjectAccountGraph.SHOW));
      return serializedByteArrayOutput.toByteArray();
    }

    public void deserializeData(int version, byte[] data, Integer id, FieldSetter fieldSetter) {
      if (version == 1) {
        deserializeDataV1(fieldSetter, data);
      }
    }

    private void deserializeDataV1(FieldSetter fieldSetter, byte[] data) {
      SerializedInput input = SerializedInputOutputFactory.init(data);
      fieldSetter.set(ProjectAccountGraph.SHOW, input.readBoolean());
    }
  }
}