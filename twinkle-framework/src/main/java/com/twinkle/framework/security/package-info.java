/**
 * Product security package boundary after optional-capabilities consume.
 *
 * <p>Filter-chain / JWT / {@code ss} / GlobalExceptionHandler assemblies now live on {@code
 * com.twinkle.platform:twinkle-security} (same historical FQCNs under {@code
 * com.twinkle.framework.*}). Ordinary contracts ({@link
 * com.twinkle.common.security.JwtAuthenticationSupport}, {@link
 * com.twinkle.common.core.domain.ExceptionApiResults}, MCP SPIs) live on {@code
 * com.twinkle.platform:twinkle-common}. Do not restore product copies or fold these into aggregate
 * {@code twinkle-starter}.
 */
package com.twinkle.framework.security;
