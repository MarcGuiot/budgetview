package com.budgetview.client;

import com.budgetview.client.exceptions.*;
import org.globsframework.core.utils.serialization.SerializedInput;

public interface DataTransport {

  SerializedInput connect(long version) throws BadConnection;

  SerializedInput createUser(Long sessionId, byte[] bytes) throws UserAlreadyExists, IdentificationFailed, BadConnection;

  SerializedInput identifyUser(Long sessionId, byte[] data) throws BadConnection, BadPassword,
    UserNotRegistered;

  void confirmUser(Long sessionId, byte[] data) throws IdentificationFailed, BadConnection;

  SerializedInput updateUserData(Long sessionId, byte[] bytes);

  SerializedInput getUserData(Long sessionId, byte[] bytes);

  SerializedInput hasChanged(Long sessionId, byte[] bytes);

  SerializedInput restore(Long sessionId, byte[] data);

  void disconnect(Long sessionId, byte[] bytes);

  void takeSnapshot(Long sessionId, byte[] bytes);

  SerializedInput getLocalUsers();

  SerializedInput deleteUser(Long sessionId, byte[] bytes);

  SerializedInput rename(Long sessionId, byte[] bytes);

  SerializedInput getSnapshotInfos(Long sessionId, byte[] bytes);

  SerializedInput getSnapshotData(Long sessionId, byte[] data);

  void setLang(Long sessionId, byte[] privateId, String lang);
}
