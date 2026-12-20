package org.globsframework.utils;

import org.globsframework.core.utils.*;
import junit.framework.TestCase;
import org.globsframework.core.directory.DefaultDirectory;
import org.globsframework.core.directory.Directory;

public abstract class ServicesTestCase extends TestCase {
  protected Directory directory = new DefaultDirectory();
}
