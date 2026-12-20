package org.globsframework.sqlstreams;

import org.globsframework.streams.accessors.*;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.Glob;
import org.globsframework.model.GlobList;
import org.globsframework.core.streams.accessors.*;
import org.globsframework.core.utils.Ref;

// attention sur le distinct : les valeurs de la clef sont automatiquement ajoutees  ==> faire un distinct a part

public interface SqlSelectBuilder {

  SqlSelectBuilder select(Field field);

  SqlSelectBuilder selectAll();

  SqlSelectBuilder select(IntegerField field, Ref<IntegerAccessor> accessor);

  SqlSelectBuilder select(LongField field, Ref<LongAccessor> accessor);

  SqlSelectBuilder select(BooleanField field, Ref<BooleanAccessor> accessor);

  SqlSelectBuilder select(StringField field, Ref<StringAccessor> accessor);

  SqlSelectBuilder select(DateField field, Ref<DateAccessor> accessor);

  SqlSelectBuilder select(DoubleField field, Ref<DoubleAccessor> accessor);

  SqlSelectBuilder select(DateTimeField field, Ref<DateTimeAccessor> accessor);

  SqlSelectBuilder select(BytesField field, Ref<BytesAccessor> accessor);

  IntegerAccessor retrieve(IntegerField field);

  LongAccessor retrieve(LongField field);

  StringAccessor retrieve(StringField field);

  DateAccessor retrieve(DateField field);

  BooleanAccessor retrieve(BooleanField field);

  DoubleAccessor retrieve(DoubleField field);

  BytesAccessor retrieve(BytesField field);

  Accessor retrieveValue(Field field);

  GlobAccessor retrieveAll();

  SqlSelectBuilder orderBy(IntegerField field);

  SqlSelectBuilder orderBy(DateField field);

  SqlSelectBuilder orderBy(DateTimeField field);

  SqlSelect getQuery();

  SqlSelect getNotAutoCloseQuery();

  GlobList getList();

  Glob getUnique();
}
