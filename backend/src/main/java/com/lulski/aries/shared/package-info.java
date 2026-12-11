/**
 * Cross-cutting code reused by every other module: response DTOs, generic
 * exceptions, the global exception handler, the correlation-id filter and the
 * Mongo configuration.
 * <p>
 * Declared OPEN so its sub-packages ({@code dto}, {@code exception},
 * {@code util}, ...) are usable from other modules. It must not depend on any
 * other module, which keeps the module graph free of cycles.
 */
@ApplicationModule(displayName = "Shared", type = ApplicationModule.Type.OPEN)
package com.lulski.aries.shared;

import org.springframework.modulith.ApplicationModule;
