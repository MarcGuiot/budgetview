package com.budgetview.client;

import com.budgetview.client.exceptions.BadPassword;
import com.budgetview.client.exceptions.IdentificationFailed;
import com.budgetview.client.exceptions.UserAlreadyExists;
import com.budgetview.client.exceptions.UserNotRegistered;
import com.budgetview.session.serialization.SerializedGlob;
import com.budgetview.shared.encryption.PasswordBasedEncryptor;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.model.ChangeSet;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.delta.MutableChangeSet;
import org.globsframework.core.utils.collections.MapOfMaps;

import java.util.List;

public interface DataAccess {

  boolean createUser(String name, char[] password, boolean autoLog)
    throws UserAlreadyExists, IdentificationFailed, PasswordBasedEncryptor.EncryptFail;

  boolean initConnection(String name, char[] password, boolean privateComputer)
    throws BadPassword, UserNotRegistered;

  void setLang(String lang);

  void applyChanges(ChangeSet changeSet, GlobRepository globRepository);

  boolean hasChanged();

  void takeSnapshot();

  LocalInfo connect(long version);

  MapOfMaps<String, Integer, SerializedGlob> getServerData();

  void replaceData(MapOfMaps<String, Integer, SerializedGlob> data);

  void deleteUser(String name, char[] password);

  boolean rename(String name, char[] passwd, char[] previousPasswd) throws UserAlreadyExists;

  List<SnapshotInfo> getSnapshotInfos();

  MapOfMaps<String, Integer, SerializedGlob> getSnapshotData(SnapshotInfo info, IdUpdater idUpdater);

  class UserInfo{
    public final String name;
    public final boolean autologin;

    public UserInfo(String name, Boolean autologin) {
      this.name = name;
      this.autologin = autologin;
    }

    public String toString() {
      return name + "(" + autologin + ")";
    }
  }

  class SnapshotInfo implements Comparable<SnapshotInfo> {
    public final long timestamp;
    public final String file;
    public final String password;

    public SnapshotInfo(long timestamp, String file, String password) {
      this.timestamp = timestamp;
      this.file = file;
      this.password = password;
    }

    public int compareTo(SnapshotInfo other) {
      if (other.timestamp == timestamp) {
        return 0;
      }
      return other.timestamp < timestamp ? -1 : 1;
    }
  }

  List<UserInfo> getLocalUsers();

  interface IdUpdater {
    void update(IntegerField field, Integer lastAllocatedId);
  }

  GlobList getUserData(MutableChangeSet upgradeChangeSetToApply, IdUpdater idUpdater);

  void disconnect();

  static final DataAccess NULL = new DataAccess() {
    public boolean createUser(String name, char[] password, boolean autoLogin) throws UserAlreadyExists, IdentificationFailed, PasswordBasedEncryptor.EncryptFail {
      return true;
    }

    public boolean initConnection(String name, char[] password, boolean privateComputer) throws BadPassword, UserNotRegistered {
      return true;
    }

    public void setLang(String lang) {
    }

    public void applyChanges(ChangeSet changeSet, GlobRepository globRepository) {
    }

    public boolean hasChanged() {
      return false;
    }

    public void takeSnapshot() {
    }

    public LocalInfo connect(long version) {
      return null;
    }

    public MapOfMaps<String, Integer, SerializedGlob> getServerData() {
      return null;
    }

    public void replaceData(MapOfMaps<String, Integer, SerializedGlob> data) {
    }

    public void deleteUser(String name, char[] password) {
    }

    public boolean rename(String name, char[] passwd, char[] previousPasswd) throws UserAlreadyExists {
      return false;
    }

    public List<SnapshotInfo> getSnapshotInfos() {
      return null;
    }

    public MapOfMaps<String, Integer, SerializedGlob> getSnapshotData(SnapshotInfo info, IdUpdater idUpdater) {
      return null;
    }

    public List<UserInfo> getLocalUsers() {
      return null;
    }

    public GlobList getUserData(MutableChangeSet upgradeChangeSetToApply, IdUpdater idUpdater) {
      return GlobList.EMPTY;
    }

    public void disconnect() {
    }
  };

  class LocalInfo {
    private String lang;
    private long jarVersion;

    public LocalInfo(String lang, long jarVersion) {
      this.lang = lang;
      this.jarVersion = jarVersion;
    }

    public String getLang() {
      return lang;
    }

    public long getJarVersion() {
      return jarVersion;
    }
  }
}
