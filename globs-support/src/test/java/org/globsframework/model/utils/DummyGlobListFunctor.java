package org.globsframework.model.utils;

import org.globsframework.core.model.utils.*;
import org.globsframework.model.GlobList;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.core.model.Glob;
import org.globsframework.utils.TestUtils;
import junit.framework.Assert;

public class DummyGlobListFunctor implements GlobListFunctor {
  private GlobList lastList;

  public void run(GlobList list, GlobRepository repository) {
    this.lastList = list;
  }

  public void checkNothingReceived() {
    Assert.assertNull(lastList);
  }

  public void checkEmpty() {
    Assert.assertTrue(lastList.isEmpty());
  }

  public void checkReceived(Glob... globs) {
    TestUtils.assertEquals(lastList, globs);
  }
}
