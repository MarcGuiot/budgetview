package com.budgetview.session.states;

import com.budgetview.client.exceptions.InvalidActionForState;
import org.globsframework.core.utils.serialization.SerializedInput;
import org.globsframework.core.utils.serialization.SerializedOutput;

public interface SessionState {

  String getStateName();

  ConnectingState connect(SerializedInput input, SerializedOutput output) throws InvalidActionForState;

  IdentifiedState identify(SerializedInput input) throws InvalidActionForState;

  void confirmUser(SerializedInput input) throws InvalidActionForState;

  CreatingUserState createUser() throws InvalidActionForState;

  void deleteUser(SerializedInput input);

  ConnectedState connected() throws InvalidActionForState;

  void disconnect(SerializedInput input);

  long getLastAccess();

  void setLang(SerializedInput input);
}
