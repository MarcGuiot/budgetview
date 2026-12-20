package org.globsframework.model.utils;

import org.globsframework.model.Glob;

import java.util.function.Predicate;

/**
 * Comme dans le Globs public : un Predicate<Glob>. Un matcher qui lit un repository le reçoit à sa construction.
 *
 * @see GlobMatchers
 */
public interface GlobMatcher extends Predicate<Glob> {
}
