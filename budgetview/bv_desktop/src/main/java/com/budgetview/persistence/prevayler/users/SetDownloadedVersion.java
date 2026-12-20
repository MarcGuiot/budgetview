package com.budgetview.persistence.prevayler.users;

import com.budgetview.persistence.prevayler.CustomSerializable;
import com.budgetview.persistence.prevayler.CustomSerializableFactory;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;
import org.prevayler.Transaction;

import java.util.Date;

/**
 * Version du jar téléchargé (5.01 et avant). Plus rien ne l'émet : la classe reste pour relire les journaux
 * Prevayler qui en contiennent.
 */
public class SetDownloadedVersion implements Transaction, CustomSerializable {
  private long version;
  private static final String TRANSACTION_DV = "DV";

  public SetDownloadedVersion() {
  }

  public void executeOn(Object prevalentSystem, Date executionTime) {
    ((PRootData)prevalentSystem).setDownloadedVersion(version);
  }

  public String getSerializationName() {
    return TRANSACTION_DV;
  }

  public void read(SerializedInput input, Directory directory) {
    int version = input.readNotNullInt();
    if (version == 1){
      this.version = input.readNotNullLong();
    }
  }

  public void write(SerializedOutput output, Directory directory) {
    output.write(1);
    output.write(version);
  }

  public static CustomSerializableFactory getFactory() {
    return new Factory();
  }

  private static class Factory implements CustomSerializableFactory {

    public String getSerializationName() {
      return TRANSACTION_DV;
    }

    public CustomSerializable create() {
      return new SetDownloadedVersion();
    }
  }

}
