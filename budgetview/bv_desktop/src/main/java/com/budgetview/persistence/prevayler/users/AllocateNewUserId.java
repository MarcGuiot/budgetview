package com.budgetview.persistence.prevayler.users;

import org.globsframework.support.JavaStrings;
import com.budgetview.persistence.prevayler.CustomSerializable;
import com.budgetview.persistence.prevayler.CustomSerializableFactory;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.exceptions.UnexpectedApplicationState;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;
import org.prevayler.TransactionWithQuery;

import java.util.Date;

public class AllocateNewUserId implements TransactionWithQuery, CustomSerializable {
  private String name;
  private static final String TRANSACTION_NAME = "AllocateNewUserId";


  public AllocateNewUserId(String name) {
    this.name = name;
  }

  public AllocateNewUserId() {
  }

  public Object executeAndQuery(Object prevalentSystem, Date executionTime) {
    PRootData rootData = ((PRootData)prevalentSystem);
    return rootData.getNewUserId(executionTime, name);
  }

  public String getSerializationName() {
    return TRANSACTION_NAME;
  }

  public void read(SerializedInput input, Directory directory) {
    byte version = input.readByte();
    switch (version) {
      case 1:
        readV1(input);
        break;
      default:
        throw new UnexpectedApplicationState("version " + version + " not managed");
    }
  }

  private void readV1(SerializedInput input) {
    name = JavaStrings.read(input);
   }

  public void write(SerializedOutput output, Directory directory) {
    output.writeByte(1);
    output.writeUtf8String(name);
  }
  public static CustomSerializableFactory getFactory() {
    return new Factory();
  }

  private static class Factory implements CustomSerializableFactory {

    public String getSerializationName() {
      return TRANSACTION_NAME;
    }

    public CustomSerializable create() {
      return new AllocateNewUserId();
    }
  }
}
