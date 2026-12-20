package org.globsframework.model;

import java.util.function.Predicate;
import org.globsframework.metamodel.Field;
import org.globsframework.metamodel.GlobType;
import org.globsframework.metamodel.Link;
import org.globsframework.metamodel.index.Index;
import org.globsframework.metamodel.index.MultiFieldIndex;
import org.globsframework.model.utils.GlobFunctor;
import org.globsframework.utils.exceptions.ItemAmbiguity;
import org.globsframework.utils.exceptions.ItemNotFound;

import java.util.Comparator;
import java.util.Set;
import java.util.SortedSet;

public interface ReadOnlyGlobRepository {

  boolean contains(Glob key);

  boolean contains(Key key);

  boolean contains(GlobType type);

  boolean contains(GlobType type, Predicate<Glob> matcher);
  
  Glob find(Key key);

  Glob get(Key key)
    throws ItemNotFound;

  GlobList getAll(GlobType... type);

  GlobList getAll(GlobType type, Predicate<Glob> matcher);

  void apply(GlobType type, Predicate<Glob> matcher, GlobFunctor callback) throws Exception;

  void safeApply(GlobType type, Predicate<Glob> matcher, GlobFunctor callback);

  Glob findUnique(GlobType type, FieldValue... values)
    throws ItemAmbiguity;

  Glob findUnique(GlobType type, Predicate<Glob> matcher)
    throws ItemAmbiguity;

  Glob[] getSorted(GlobType type, Comparator<Glob> comparator, Predicate<Glob> matcher);

  GlobList findByIndex(Index index, Object value);

  MultiFieldIndexed findByIndex(MultiFieldIndex uniqueIndex, Field field, Object value);

  Set<GlobType> getTypes();

  Glob findLinkTarget(Glob source, Link link);

  GlobList findLinkedTo(Key target, Link link);

  GlobList findLinkedTo(Glob target, Link link);

  interface MultiFieldIndexed {
    GlobList getGlobs();

    GlobList findByIndex(Object value);

    MultiFieldIndexed findByIndex(Field field, Object value);

    void saveApply(GlobFunctor functor, GlobRepository repository);
  }
}
