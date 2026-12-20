package org.globsframework.gui.splits.color;

import org.globsframework.core.utils.exceptions.ItemNotFound;
import org.globsframework.core.utils.exceptions.InvalidParameter;

import java.awt.*;

public interface ColorLocator {
  Color get(Object key) throws ItemNotFound, InvalidParameter;
}
