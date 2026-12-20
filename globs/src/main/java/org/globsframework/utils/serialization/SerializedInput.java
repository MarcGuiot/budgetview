package org.globsframework.utils.serialization;

import org.globsframework.metamodel.GlobModel;
import org.globsframework.model.ChangeSet;
import org.globsframework.model.Glob;


public interface SerializedInput {

  Integer readInteger();

  int readNotNullInt();

  Double readDouble();

  double readNotNullDouble();


  String readUtf8String();

  Boolean readBoolean();

  Long readLong();

  long readNotNullLong();

  byte readByte();

  byte[] readBytes();

  Glob readGlob(GlobModel model);

  ChangeSet readChangeSet(GlobModel model);

  int[] readIntArray();

  long[] readLongArray();

  void close();
}
