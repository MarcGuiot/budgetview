package org.globsframework.support;

import junit.framework.TestCase;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

public class JavaStringsTest extends TestCase {

  public void testAccentsWrittenInUtf8AreReadBack() throws Exception {
    SerializedByteArrayOutput bytes = new SerializedByteArrayOutput();
    SerializedOutput output = bytes.getOutput();
    output.writeUtf8String("Épargne, crédit, dépôt €");
    output.writeUtf8String(null);
    SerializedInput input = SerializedInputOutputFactory.init(bytes.toByteArray());
    assertEquals("Épargne, crédit, dépôt €", JavaStrings.read(input));
    assertNull(JavaStrings.read(input));
  }

  public void testStringWrittenInCp1252IsReadBack() throws Exception {
    String value = "Épargne, crédit, dépôt €";
    assertEquals(value, JavaStrings.decode(value.getBytes("windows-1252")));
    assertEquals(value, JavaStrings.decode(value.getBytes("UTF-8")));
    assertEquals("blah", JavaStrings.decode("blah".getBytes("windows-1252")));
  }
}
