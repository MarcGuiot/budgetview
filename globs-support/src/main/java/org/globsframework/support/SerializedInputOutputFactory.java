package org.globsframework.support;

import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Remplace la fabrique publique du même nom pour BudgetView : flux au format binaire de l'ancienne copie interne
 * (petit-boutiste), pour rester compatible avec les données existantes.
 */
public class SerializedInputOutputFactory {

  public static SerializedOutput init(OutputStream outputStream) {
    return new LegacySerializationOutput(outputStream);
  }

  public static SerializedInput init(InputStream inputStream) {
    return new LegacySerializationInput(inputStream);
  }

  public static SerializedInput init(byte[] bytes) {
    return new LegacySerializationInput(new ByteArrayInputStream(bytes));
  }

  private SerializedInputOutputFactory() {
  }
}
