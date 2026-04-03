package com.ahicode.AsyncTaskExecutor.service.task;

import com.ahicode.AsyncTaskExecutor.exception.TaskExecutionException;
import com.ahicode.AsyncTaskExecutor.model.entities.TaskEntity;
import com.ahicode.AsyncTaskExecutor.model.enums.TaskStatus;
import com.ahicode.AsyncTaskExecutor.repositories.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskRunnableFactory {

    private final TaskRepository repository;

    public Runnable createFactorialTaskRunnable(UUID taskUuid, long n) {
        if (n < 0) {
            throw new TaskExecutionException("The N must be non-negative", Thread.currentThread().getName());
        }

        return () -> {
            long startTime = System.nanoTime();

            log.info("Factorial task started: n = {}", n);
            BigInteger result = BigInteger.ONE;

            try {
                for (long i = 2; i <= n; i++) {
                    if (Thread.currentThread().isInterrupted()) {
                        log.warn("Factorial task interrupted at i = {}", i);
                        return;
                    }

                    result = result.multiply(BigInteger.valueOf(i));

                    if (i % (n / 100 + 1) == 0) {
                        log.debug("Factorial progress: {}%", (i * 100 / n));
                    }
                }

                log.info("Factorial task completed. Result has {} digits", result.toString().length());
            } catch (OutOfMemoryError e) {
                log.error("Factorial OOM: result too large", e);
            } catch (Exception e) {
                log.error("Factorial task failed", e);
            }

            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / 1_000_000_000;
            log.warn("Execution time: {} s", duration);

            Optional<TaskEntity> optionalTask = repository.findByTaskUuid(taskUuid);

            if (optionalTask.isEmpty()) {
                throw new IllegalArgumentException("Task didn't find by uuid " + taskUuid);
            }

            TaskEntity task = optionalTask.get();
            task.setStatus(TaskStatus.COMPLETED);
            task.setCompletedAt(LocalDateTime.now());
            task.setResult(Map.of("result", String.format("%s! has %s digits", n, result.toString().length())));

            repository.save(task);
        };
    }

    public Runnable createFibonacciTaskRunnable(UUID taskUuid, long n) {
        if (n < 0) {
            throw new TaskExecutionException("The N must be non-negative", Thread.currentThread().getName());
        }

        return () -> {
            long startTime = System.nanoTime();

            log.info("Fibonacci task started: n = {}", n);
            BigInteger fib = null;
            
            try {
                fib = fastDoublingFibonacci(n);
                log.info("Fibonacci task completed. F({}) has {} digits.", n, fib.toString().length());
            } catch (InterruptedException e) {
                log.warn("Fibonacci task interrupted");
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                log.error("Fibonacci task failed", e);
            }

            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / 1_000_000_000;
            log.warn("Execution time: {} s", duration);

            Optional<TaskEntity> optionalTask = repository.findByTaskUuid(taskUuid);

            if (optionalTask.isEmpty()) {
                throw new IllegalArgumentException("Task didn't find by uuid " + taskUuid);
            }

            TaskEntity task = optionalTask.get();
            task.setStatus(TaskStatus.COMPLETED);
            task.setCompletedAt(LocalDateTime.now());
            task.setResult(Map.of("result", String.format("F(%s) has %s digits", n, fib.toString().length())));

            repository.save(task);

        };
    }

    public Runnable createPrimeSieveTaskRunnable(UUID taskUuid, long limit) {
        if (limit < 2) {
            throw new TaskExecutionException("limit must be >= 2", Thread.currentThread().getName());
        }
        return () -> {
            long startTime = System.nanoTime();

            log.info("Prime sieve task started: limit = {}", limit);
            long count = 0;
            
            try {
                count = segmentedSieve(limit);
                log.info("Prime sieve task completed. Found {} primes up to {}.",
                        count, limit);
            } catch (InterruptedException e) {
                log.warn("Prime sieve task interrupted");
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                log.error("Prime sieve task failed", e);
            }

            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / 1_000_000_000;
            log.warn("Execution time: {} s", duration);

            Optional<TaskEntity> optionalTask = repository.findByTaskUuid(taskUuid);

            if (optionalTask.isEmpty()) {
                throw new IllegalArgumentException("Task didn't find by uuid " + taskUuid);
            }

            TaskEntity task = optionalTask.get();
            task.setStatus(TaskStatus.COMPLETED);
            task.setCompletedAt(LocalDateTime.now());
            task.setResult(Map.of("result", String.format("Found %s primes up to %s", count, limit)));

            repository.save(task);
        };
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

            for (int i = 0; i < isPrimeSegment.length; i++) {
                isPrimeSegment[i] = true;
            }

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
