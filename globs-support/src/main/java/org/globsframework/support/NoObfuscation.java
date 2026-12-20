package org.globsframework.support;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Exclut un élément de l'obfuscation (règle « @*.NoObfuscation » de dev/ant/zelix.txt). Reprise de l'annotation
 * de l'ancienne copie interne de Globs, absente du Globs public.
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface NoObfuscation {
}
