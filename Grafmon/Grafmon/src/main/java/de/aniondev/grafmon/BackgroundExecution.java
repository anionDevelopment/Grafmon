package de.aniondev.grafmon;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Provides the executor which runs the network-requests of the app outside of the main-thread.
 */
public final class BackgroundExecution {

    private static Executor executor = Executors.newCachedThreadPool();

    private BackgroundExecution() {
    }

    public static Executor getExecutor() {
        return executor;
    }

    /**
     * Replaces the executor. This is only intended for testcases, which use an executor that runs the requests
     * immediately, so that the result of a request is known when the testcase continues.
     */
    public static void setExecutor(Executor newExecutor) {
        executor = Objects.requireNonNull(newExecutor);
    }
}
