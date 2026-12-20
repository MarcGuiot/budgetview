package org.globsframework.support;

import org.globsframework.core.utils.serialization.SerializedInput;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Relecture des chaînes écrites par l'ancien SerializedOutput.writeJavaString, absent du Globs public
 * (comme readJavaString). L'écriture se fait désormais par writeUtf8String, qui produit les mêmes octets.
 */
public class JavaStrings {

  private static final Charset CP1252 = Charset.forName("windows-1252");

  public static String read(SerializedInput input) {
    byte[] bytes = input.readBytes();
    if (bytes == null) {
      return null;
    }
    return decode(bytes);
  }

  /**
   * writeJavaString écrivait avec le charset par défaut de la plateforme : cp1252 sous Windows
   * jusqu'à Java 17, UTF-8 partout depuis Java 18 (JEP 400). On décode en UTF-8 strict et,
   * si les octets ne sont pas de l'UTF-8 valide, on retombe sur cp1252 (anciennes données Windows).
   */
  static String decode(byte[] bytes) {
    try {
      return StandardCharsets.UTF_8.newDecoder()
        .decode(ByteBuffer.wrap(bytes))
        .toString();
    }
    catch (CharacterCodingException e) {
      return new String(bytes, CP1252);
    }
  }

  private JavaStrings() {
  }
}
