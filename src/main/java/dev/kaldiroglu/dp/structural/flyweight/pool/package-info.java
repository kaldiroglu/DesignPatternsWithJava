/**
 * NOT FLYWEIGHT — a database connection pool, kept as a counter-example.
 *
 * <p>Connection pooling is the commonest thing people call Flyweight that is not Flyweight,
 * so this package stays in the repository with its label corrected rather than deleted.
 * See {@code README.md} in this package for the full comparison.</p>
 *
 * <p>The short version: a flyweight is held by many callers <em>at the same time</em> and is
 * immutable, which is what makes that safe. A pooled connection is held by exactly one caller
 * at a time, is mutable, carries a transaction, and must be given back. Flyweight saves
 * memory; a pool saves the 5-10 ms of TCP connect, TLS handshake and authentication.</p>
 */
package dev.kaldiroglu.dp.structural.flyweight.pool;
