package org.globsframework.sqlstreams.drivers.jdbc.request;

import org.globsframework.metamodel.DummyObject;
import static org.globsframework.core.model.KeyBuilder.newKey;
import org.globsframework.sqlstreams.drivers.jdbc.GlobsDatabaseTestCase;
import org.globsframework.core.streams.accessors.utils.ValueBytesAccessor;
import org.globsframework.core.streams.accessors.utils.ValueIntegerAccessor;
import org.globsframework.core.streams.accessors.utils.ValueStringAccessor;

public class SqlCreateBuilderTest extends GlobsDatabaseTestCase {

  public void testSimpleCreate() throws Exception {
    sqlConnection.createTables(DummyObject.TYPE);
    sqlConnection.startCreate(DummyObject.TYPE)
      .set(DummyObject.ID, new ValueIntegerAccessor(1))
      .set(DummyObject.NAME, new ValueStringAccessor("hello"))
      .set(DummyObject.PASSWORD, new ValueBytesAccessor("world".getBytes()))
      .getRequest()
      .execute();
    checkDb(newKey(DummyObject.TYPE, 1), DummyObject.NAME, "hello", sqlConnection);
    assertEquals("world",
                 new String((byte[])getNextValue(newKey(DummyObject.TYPE, 1), sqlConnection, DummyObject.PASSWORD)));
  }
}
