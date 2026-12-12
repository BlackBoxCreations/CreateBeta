package net.createmod.catnip.annotations;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Marks code that only ever runs on the client. Dedicated servers never call it.
 */
@Retention(RetentionPolicy.CLASS)
public @interface ClientOnly {
}
