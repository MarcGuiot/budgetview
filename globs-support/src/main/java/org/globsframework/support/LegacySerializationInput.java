package org.globsframework.support;

import org.globsframework.core.utils.exceptions.EOFIOFailure;
import org.globsframework.core.utils.exceptions.InvalidData;
import org.globsframework.core.utils.exceptions.UnexpectedApplicationState;
import org.globsframework.core.utils.serialization.SerializedInput;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZonedDateTime;

/**
 * Lecture au format binaire de l'ancienne copie interne de Globs (voir LegacySerializationOutput).
 */
public class LegacySerializationInput implements SerializedInput {
  private static final int MAX_BYTES = 512 * 1024;
  private final InputStream inputStream;

  public LegacySerializationInput(InputStream inputStream) {
    this.inputStream = inputStream;
  }

  private int read() {
    try {
      int i = inputStream.read();
      if (i == -1) {
        throw new EOFIOFailure("eof");
      }
      return i;
    }
    catch (EOFException e) {
      throw new EOFIOFailure(e);
    }
    catch (IOException e) {
      throw new UnexpectedApplicationState(e);
    }
  }

  private boolean isNull() {
    return read() != 0;
  }

  public int readNotNullInt() {
    return (read() & 0xFF) +
           ((read() & 0xFF) << 8) +
           ((read() & 0xFF) << 16) +
           ((read() & 0xFF) << 24);
  }

  public Integer readInteger() {
    return isNull() ? null : readNotNullInt();
  }

  public long readNotNullLong() {
    long result = 0;
    for (int i = 0; i < 8; i++) {
      result += (read() & 0xFFL) << (8 * i);
    }
    return result;
  }

  public Long readLong() {
    return isNull() ? null : readNotNullLong();
  }

  public double readNotNullDouble() {
    return Double.longBitsToDouble(readNotNullLong());
  }

  public Double readDouble() {
    Long l = readLong();
    return l == null ? null : Double.longBitsToDouble(l);
  }

  public Boolean readBoolean() {
    int i = read();
    return i == 0 ? Boolean.FALSE : i == 1 ? Boolean.TRUE : null;
  }

  public byte readByte() {
    return (byte)read();
  }

  public byte[] readBytes() {
    int length = readNotNullInt();
    if (length == -1) {
      return null;
    }
    if (length > MAX_BYTES) {
      throw new InvalidData("More than " + MAX_BYTES + " : " + length);
    }
    if (length < 0) {
      throw new InvalidData("negative length : " + length);
    }
    try {
      byte[] bytes = new byte[length];
      int readed = 0;
      while (readed != length) {
        int readSize = inputStream.read(bytes, readed, length - readed);
        if (readSize == -1) {
          throw new EOFIOFailure("Missing data in buffer expected " + length + " but was " + readed);
        }
        readed += readSize;
      }
      return bytes;
    }
    catch (IOException e) {
      throw new UnexpectedApplicationState(e);
    }
  }

  public String readUtf8String() {
    byte[] bytes = readBytes();
    return bytes == null ? null : new String(bytes, StandardCharsets.UTF_8);
  }

  public int[] readIntArray() {
    int[] array = new int[readNotNullInt()];
    for (int i = 0; i < array.length; i++) {
      array[i] = readNotNullInt();
    }
    return array;
  }

  public long[] readLongArray() {
    long[] array = new long[readNotNullInt()];
    for (int i = 0; i < array.length; i++) {
      array[i] = readNotNullLong();
    }
    return array;
  }

  public double[] readDoubleArray() {
    double[] array = new double[readNotNullInt()];
    for (int i = 0; i < array.length; i++) {
      array[i] = readNotNullDouble();
    }
    return array;
  }

  public boolean[] readBooleanArray() {
    boolean[] array = new boolean[readNotNullInt()];
    for (int i = 0; i < array.length; i++) {
      array[i] = read() == 1;
    }
    return array;
  }

  public String[] readStringArray() {
    String[] array = new String[readNotNullInt()];
    for (int i = 0; i < array.length; i++) {
      array[i] = readUtf8String();
    }
    return array;
  }

  public BigDecimal readBigDecimal() {
    String value = readUtf8String();
    return value == null ? null : new BigDecimal(value);
  }

  public BigDecimal[] readBigDecimalArray() {
    BigDecimal[] array = new BigDecimal[readNotNullInt()];
    for (int i = 0; i < array.length; i++) {
      array[i] = readBigDecimal();
    }
    return array;
  }

  public LocalDate readDate() {
    return SerializedDates.readDate(this);
  }

  public ZonedDateTime readDateTime() {
    return SerializedDates.readDateTime(this);
  }

  public void close() {
    try {
      inputStream.close();
    }
    catch (IOException e) {
      throw new RuntimeException("fail to close", e);
    }
  }
}
