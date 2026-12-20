package org.globsframework.support;

import junit.framework.TestCase;
import org.globsframework.utils.Dates;
import org.globsframework.core.utils.serialization.SerializedByteArrayOutput;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedInputOutputFactory;
import org.globsframework.core.utils.serialization.SerializedOutput;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

public class SerializedDatesTest extends TestCase {

  public void testFormatIsTheOneOfTheFormerWriteDate() throws Exception {
    Date date = Dates.parseTimestamp("2016/09/02 14:30:00");
    SerializedByteArrayOutput bytes = new SerializedByteArrayOutput();
    SerializedOutput output = bytes.getOutput();
    output.write(date.getTime());
    output.write(-1L);
    SerializedInput input = SerializedInputOutputFactory.init(bytes.toByteArray());
    assertEquals(LocalDate.of(2016, 9, 2), SerializedDates.readDate(input));
    assertNull(SerializedDates.readDate(input));
  }

  public void testRoundTrip() throws Exception {
    LocalDate date = LocalDate.of(2008, 10, 31);
    ZonedDateTime dateTime = ZonedDateTime.of(2012, 1, 9, 17, 45, 12, 0, ZoneId.systemDefault());
    SerializedByteArrayOutput bytes = new SerializedByteArrayOutput();
    SerializedOutput output = bytes.getOutput();
    SerializedDates.writeDate(output, date);
    SerializedDates.writeDateTime(output, dateTime);
    SerializedDates.writeDate(output, (LocalDate)null);
    SerializedInput input = SerializedInputOutputFactory.init(bytes.toByteArray());
    assertEquals(date, SerializedDates.readDate(input));
    assertEquals(dateTime, SerializedDates.readDateTime(input));
    assertNull(SerializedDates.readDate(input));
  }
}
