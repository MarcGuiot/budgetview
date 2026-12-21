package org.globsframework.support;

import org.globsframework.core.utils.exceptions.UnexpectedApplicationState;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZonedDateTime;

/**
 * Écriture au format binaire de l'ancienne copie interne de Globs (entiers et longs en petit-boutiste, octet de
 * nullité 0/1, booléens 0/1/2). Le DefaultSerializationOutput public écrit en gros-boutiste : les instantanés,
 * journaux et sauvegardes existants de BudgetView ne seraient plus lisibles.
 */
public class LegacySerializationOutput implements SerializedOutput {
  private final OutputStream outputStream;

  public LegacySerializationOutput(OutputStream outputStream) {
    this.outputStream = outputStream;
  }

  public void write(int value) {
    try {
      outputStream.write(value & 0xFF);
      outputStream.write((value >> 8) & 0xFF);
      outputStream.write((value >> 16) & 0xFF);
      outputStream.write((value >> 24) & 0xFF);
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public void writeInteger(Integer value) {
    if (value == null) {
      writeByte(1);
    }
    else {
      writeByte(0);
      write(value.intValue());
    }
  }

  public void write(long value) {
    try {
      for (int i = 0; i < 8; i++) {
        outputStream.write((int)(value & 0xFF));
        value >>= 8;
      }
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public void writeLong(Long value) {
    if (value == null) {
      writeByte(1);
    }
    else {
      writeByte(0);
      write(value.longValue());
    }
  }

  public void write(double value) {
    write(Double.doubleToLongBits(value));
  }

  public void writeDouble(Double value) {
    if (value == null) {
      writeByte(1);
    }
    else {
      writeByte(0);
      write(Double.doubleToLongBits(value));
    }
  }

  public void write(boolean value) {
    writeByte(value ? 1 : 0);
  }

  public void writeBoolean(Boolean value) {
    writeByte(value == null ? 2 : value ? 1 : 0);
  }

  public void writeByte(int value) {
    try {
      outputStream.write(value);
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public void writeByte(byte value) {
    writeByte((int)value);
  }

  public void writeBytes(byte[] value) {
    try {
      if (value == null) {
        write(-1);
        return;
      }
      write(value.length);
      outputStream.write(value);
    }
    catch (IOException e) {
      throw new UnexpectedApplicationState(e);
    }
  }

  public void writeUtf8String(String value) {
    writeBytes(value == null ? null : value.getBytes(StandardCharsets.UTF_8));
  }

  // Les méthodes suivantes n'existaient pas dans l'ancienne copie : composées à partir des primitives ci-dessus.

  public void write(BigDecimal value) {
    writeUtf8String(value == null ? null : value.toString());
  }

  public void write(int[] values) {
    write(values.length);
    for (int value : values) {
      write(value);
    }
  }

  public void write(long[] values) {
    write(values.length);
    for (long value : values) {
      write(value);
    }
  }

  public void write(double[] values) {
    write(values.length);
    for (double value : values) {
      write(value);
    }
  }

  public void write(String[] values) {
    write(values.length);
    for (String value : values) {
      writeUtf8String(value);
    }
  }

  public void write(boolean[] values) {
    write(values.length);
    for (boolean value : values) {
      write(value);
    }
  }

  public void write(BigDecimal[] values) {
    write(values.length);
    for (BigDecimal value : values) {
      write(value);
    }
  }

  public void writeDate(LocalDate date) {
    SerializedDates.writeDate(this, date);
  }

  public void writeDateTime(ZonedDateTime date) {
    SerializedDates.writeDateTime(this, date);
  }
}
