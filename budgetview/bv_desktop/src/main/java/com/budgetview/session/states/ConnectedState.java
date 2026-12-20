package com.budgetview.session.states;

import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

public interface ConnectedState extends SessionState {
  void getUserData(SerializedInput input, SerializedOutput output);

  void updateData(SerializedInput transactionsInput, SerializedOutput output);

  void takeSnapshot(SerializedInput input);

  void restore(SerializedInput input, SerializedOutput output);

  void renameUser(SerializedInput input, SerializedOutput output);

  void getSnapshotInfos(SerializedInput input, SerializedOutput output);

  void getSnapshotData(SerializedInput input, SerializedOutput output);

  void hasChanged(SerializedInput input, SerializedOutput output);
}
