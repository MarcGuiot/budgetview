package com.budgetview.persistence.prevayler;

import org.globsframework.core.directory.Directory;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

public interface CustomSerializable {

  String getSerializationName();

  void read(SerializedInput input, Directory directory);

  void write(SerializedOutput output, Directory directory);

}
