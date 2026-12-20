package org.globsframework.sqlstreams;

import org.globsframework.streams.accessors.*;
import java.time.ZonedDateTime;
import java.time.LocalDate;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.streams.accessors.*;


public interface SqlCreateBuilder {

  SqlCreateBuilder setAll(GlobAccessor accessor);

  SqlCreateBuilder set(IntegerField field, Integer value);

  SqlCreateBuilder set(BytesField field, byte[] value);

  SqlCreateBuilder set(StringField field, String value);

  SqlCreateBuilder set(BooleanField field, Boolean value);

  SqlCreateBuilder set(LongField field, Long value);

  SqlCreateBuilder set(IntegerField field, IntegerAccessor accessor);

  SqlCreateBuilder set(LongField field, LongAccessor accessor);

  SqlCreateBuilder set(DoubleField field, Double value);

  SqlCreateBuilder set(DoubleField field, DoubleAccessor accessor);

  SqlCreateBuilder set(StringField field, StringAccessor accessor);

  SqlCreateBuilder set(DateTimeField field, DateTimeAccessor accessor);

  SqlCreateBuilder set(DateTimeField field, ZonedDateTime date);

  SqlCreateBuilder set(DateField field, LocalDate date);

  SqlCreateBuilder set(DateField field, DateAccessor accessor);

  SqlCreateBuilder set(BytesField field, BytesAccessor accessor);

  SqlCreateBuilder setValue(Field field, Accessor accessor);

  SqlCreateBuilder setValue(Field field, Object value);

  SqlCreateRequest getRequest();

  void run();
}
