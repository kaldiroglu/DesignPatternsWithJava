package dev.kaldiroglu.dp.structural.flyweight.pool;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * An object pool, not a flyweight factory. It lends each connection to one caller at a time
 * and takes it back; a flyweight factory hands the same object to every caller at once.
 */
class ConnectionPool {
    private final BlockingQueue<PooledConnection> available;
    private int created;

    public ConnectionPool(int size) {
        this.available = new LinkedBlockingQueue<>(size);
        for (int i = 0; i < size; i++) {
            available.add(new PooledConnection(this));
            created++;
        }
        System.out.println("  [pool] Initialized with " + size + " connections\n");
    }

    public PooledConnection borrow(long timeoutMs) throws InterruptedException {
        PooledConnection conn = available.poll(timeoutMs, TimeUnit.MILLISECONDS);
        if (conn != null) conn.markInUse();
        return conn;
    }

    public void release(PooledConnection conn) {
        if (conn.markFree()) {
            available.add(conn);
        }
    }

    public int availableCount() {
        return available.size();
    }

    /** Connections this pool has created. Borrowing and releasing never add one. */
    public int createdCount() {
        return created;
    }
}
