package org.globsframework.model.format;

import org.globsframework.core.model.format.*;
import org.globsframework.core.metamodel.links.Link;
import org.globsframework.core.model.Glob;
import org.globsframework.core.model.GlobRepository;
import org.globsframework.model.format.utils.AbstractGlobStringifier;

public class GlobLinkStringifier extends AbstractGlobStringifier {
  private GlobStringifier targetStringifier;
  private Link link;

  public GlobLinkStringifier(Link link, GlobStringifier targetStringifier) {
    this.link = link;
    this.targetStringifier = targetStringifier;
  }

  public String toString(Glob glob, GlobRepository repository) {
    return targetStringifier.toString(repository.findLinkTarget(glob, link), repository);
  }
}
