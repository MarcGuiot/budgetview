package org.globsframework.support;

import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/** Comme la classe publique du même nom, mais au format binaire de l'ancienne copie interne. */
public final class SerializedByteArrayOutput {
  private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
  private final SerializedOutput serializedOutput = SerializedInputOutputFactory.init(outputStream);

  public SerializedOutput getOutput() {
    return serializedOutput;
  }

  public byte[] toByteArray() {
    return outputStream.toByteArray();
  }

  public int size() {
    return outputStream.size();
  }

  public SerializedInput getInput() {
    return SerializedInputOutputFactory.init(new ByteArrayInputStream(toByteArray()));
  }

  public void reset() {
    outputStream.reset();
  }
}
