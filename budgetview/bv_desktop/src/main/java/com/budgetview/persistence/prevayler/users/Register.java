package com.budgetview.persistence.prevayler.users;

import org.globsframework.support.JavaStrings;
import com.budgetview.persistence.prevayler.CustomSerializable;
import com.budgetview.persistence.prevayler.CustomSerializableFactory;
import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;
import org.prevayler.Transaction;

import java.util.Date;

/**
 * Enregistrement de la licence (5.01 et avant). Plus rien ne l'émet : la classe reste pour relire les journaux
 * Prevayler qui en contiennent.
 */
public class Register implements Transaction, CustomSerializable {
  private static final byte V1 = 1;
  private static final byte V2 = 2;
  private static final String REGISTER = "register";
  private byte[] mail;
  private byte[] signature;
  private String activationCode;

  private Register() {
  }

  public void executeOn(Object prevalentSystem, Date executionTime) {
    ((PRootData)prevalentSystem).register(mail, signature, activationCode);
  }

  public String getSerializationName() {
    return REGISTER;
  }

  public void read(SerializedInput input, Directory directory) {
    int version = input.readNotNullInt();
    if (version == V1) {
      mail = input.readBytes();
      signature = input.readBytes();
      activationCode = JavaStrings.read(input);
    }
    if (version == V2) {
      mail = input.readBytes();
      signature = input.readBytes();
      activationCode = input.readUtf8String();
    }
  }

  public void write(SerializedOutput output, Directory directory) {
    output.write(V2);
    output.writeBytes(mail);
    output.writeBytes(signature);
    output.writeUtf8String(activationCode);
  }

  public static CustomSerializableFactory getFactory() {
    return new Factory();
  }

  private static class Factory implements CustomSerializableFactory {

    public String getSerializationName() {
      return REGISTER;
    }

    public CustomSerializable create() {
      return new Register();
    }
  }
}
