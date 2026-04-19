package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.exception.TaskExecutionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskRunnableFactory {

    private final TaskTransactionalService txService;
    private final TaskExecutionTracker executionTracker;

    public Runnable createFactorialTaskRunnable(UUID taskUuid, long n) {
        if (n < 0) {
            throw new TaskExecutionException("The N must be non-negative", Thread.currentThread().getName());
        }

        return () -> executeTask(
                taskUuid, "Factorial task: n = " + n, () -> computeFactorial(n),
                result -> String.format("%s! has %s digits", n, result.toString().length())
        );
    }

    public Runnable createFibonacciTaskRunnable(UUID taskUuid, long n) {
        if (n < 0) {
            throw new TaskExecutionException("The N must be non-negative", Thread.currentThread().getName());
        }

         return () -> executeTask(
                taskUuid, "Fibonacci task: n = " + n, () -> computeFibonacci(n),
                result -> String.format("F(%s) has %s digits", n, result.toString().length())
        );
    }

    public Runnable createPrimeSieveTaskRunnable(UUID taskUuid, long limit) {
        if (limit < 2) {
            throw new TaskExecutionException("limit must be >= 2", Thread.currentThread().getName());
        }

        return () -> executeTask(
                taskUuid, "Prime sieve task: limit = " + limit, () -> computePrimes(limit),
                count -> String.format("Found %s primes up to %s", count, limit)
        );
    }

    private <T> void executeTask(UUID taskUuid, String taskDescription, Callable<T> task, Function<T, String> resultFormatter) {
        log.info("{} started", taskDescription);
        long startTime = System.nanoTime();

        try {
            T result = task.call();
            long duration = (System.nanoTime() - startTime) / 1_000_000_000;
            log.info("Execution time: {} s", duration);
            String message = resultFormatter.apply(result);
            txService.completeTask(taskUuid, message);
            log.info("{} completed", taskDescription);
        } catch (InterruptedException e) {
            if (executionTracker.isCancelled(taskUuid)) {
                log.warn("{} cancelled by user");
                txService.updateToCancelled(taskUuid);
            } else {
                log.warn("{} interrupted", taskDescription);
                txService.updateToInterrupted(taskUuid);
            }
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("{} failed", taskDescription, e);
            txService.updateToFailed(taskUuid);
        }
    }

    private BigInteger computeFactorial(long n) throws InterruptedException {
        if (n == 0 || n == 1) return BigInteger.ONE;

        BigInteger result = BigInteger.ONE;

        for (long i = 2; i <= n; i++) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
            result = result.multiply(BigInteger.valueOf(i));
            if (i % (n / 100 + 1) == 0) {
                log.debug("Factorial progress: {}%", (i * 100 / n));
            }
        }

        log.info("Factorial result has {} digits", result.toString().length());
        return result;
    }

    private BigInteger computeFibonacci(long n) throws InterruptedException {
        return fastDoublingFibonacci(n);
    }

    private long computePrimes(long limit) throws InterruptedException {
        return segmentedSieve(limit);
    }

    private BigInteger fastDoublingFibonacci(long n) throws InterruptedException {
        if (n == 0) return BigInteger.ZERO;
        if (n == 1) return BigInteger.ONE;

        long k = n;
        BigInteger a = BigInteger.ZERO;
        BigInteger b = BigInteger.ONE;

        for (long bit = Long.highestOneBit(k); bit != 0; bit >>= 1) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }

            BigInteger d = a.multiply(b.shiftLeft(1).subtract(a));
            BigInteger e = a.multiply(a).add(b.multiply(b));
            a = d;
            b = e;

            if ((k & bit) != 0) {
                BigInteger c = a.add(b);
                a = b;
                b = c;
            }
        }

        return a;
    }

    private long segmentedSieve(long limit) throws InterruptedException {
        if (limit < 2) return 0;

        int sqrt = (int) Math.sqrt(limit);

        boolean[] isPrimeSmall = new boolean[sqrt + 1];
        Arrays.fill(isPrimeSmall, true);
        isPrimeSmall[0] = isPrimeSmall[1] = false;

        for (int i = 2; i <= sqrt; i++) {
            if (isPrimeSmall[i]) {
                for (int j = i * i; j <= sqrt; j+= i) {
                    isPrimeSmall[j] = false;
                }
            }
        }

        List<Integer> primesSmall = new ArrayList<>();
        for (int i = 2; i <= sqrt; i++) {
            if (isPrimeSmall[i]) {
                primesSmall.add(i);
            }
        }

        long primeCount = primesSmall.size();
        long segmentSize = Math.max(1_000_000, sqrt);
        long low = sqrt + 1;
        long high;

        while (low <= limit) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }

            high = Math.min(low + segmentSize - 1, limit);
            boolean[] isPrimeSegment = new boolean[(int) (high - low + 1)];
            Arrays.fill(isPrimeSegment, true);

            for (int p : primesSmall) {
                long start = Math.max((long) p * p, ((low + p - 1) / p) * p);

                for (long j = start; j <= high ; j += p) {
                    isPrimeSegment[(int) (j - low)] = false;
                }
            }

            for (long i = low; i <= high; i++) {
                if (isPrimeSegment[(int) (i - low)]) {
                    primeCount++;
                }
            }

            if ((low / segmentSize) % 10 == 0) {
                log.debug("Prime sieve progress: {}%", (low * 100 / limit));
            }

            low = high + 1;
        }

        return primeCount;
    }
}
