package ThreadPool;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Benchmark tool to measure server throughput
 * Compares single-threaded vs multi-threaded vs thread pool performance
 */
public class Benchmark {
    
    public static class BenchmarkConfig {
        public int numRequests;
        public int numThreads;
        public String testPath;
        public String serverHost;
        public int serverPort;

        public BenchmarkConfig(int numRequests, int numThreads, String testPath, 
                             String serverHost, int serverPort) {
            this.numRequests = numRequests;
            this.numThreads = numThreads;
            this.testPath = testPath;
            this.serverHost = serverHost;
            this.serverPort = serverPort;
        }
    }

    public static class BenchmarkResult {
        public long totalTime;
        public int successCount;
        public int failureCount;
        public double throughput;
        public double avgResponseTime;

        @Override
        public String toString() {
            return String.format(
                    "Total Time: %d ms\n" +
                    "Success: %d, Failures: %d\n" +
                    "Throughput: %.2f requests/sec\n" +
                    "Avg Response Time: %.2f ms",
                    totalTime, successCount, failureCount, throughput, avgResponseTime);
        }
    }

    public static BenchmarkResult runBenchmark(BenchmarkConfig config) {
        AtomicLong successCount = new AtomicLong(0);
        AtomicLong failureCount = new AtomicLong(0);
        AtomicLong totalResponseTime = new AtomicLong(0);

        ExecutorService executor = Executors.newFixedThreadPool(config.numThreads);
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < config.numRequests; i++) {
            executor.submit(() -> {
                try {
                    long requestStart = System.currentTimeMillis();
                    
                    Socket socket = new Socket(config.serverHost, config.serverPort);
                    PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(socket.getInputStream()));

                    // Send HTTP request
                    writer.println("GET " + config.testPath + " HTTP/1.1");
                    writer.println("Host: " + config.serverHost);
                    writer.println("Connection: close");
                    writer.println();
                    writer.flush();

                    // Read response
                    String line;
                    while ((line = reader.readLine()) != null) {
                        // Consume response
                    }

                    reader.close();
                    socket.close();

                    long requestTime = System.currentTimeMillis() - requestStart;
                    totalResponseTime.addAndGet(requestTime);
                    successCount.incrementAndGet();

                } catch (Exception ex) {
                    failureCount.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.MINUTES);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }

        long totalTime = System.currentTimeMillis() - startTime;

        BenchmarkResult result = new BenchmarkResult();
        result.totalTime = totalTime;
        result.successCount = (int) successCount.get();
        result.failureCount = (int) failureCount.get();
        result.throughput = (config.numRequests * 1000.0) / totalTime;
        result.avgResponseTime = successCount.get() > 0 ? 
                totalResponseTime.get() / (double) successCount.get() : 0;

        return result;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   ThreadPool Server Benchmark                          ║");
        System.out.println("║   Measuring throughput and performance                 ║");
        System.out.println("╚════════════════════════════════════════════════════════╝\n");

        // Wait for server to be ready
        System.out.println("Make sure the server is running on localhost:8010");
        System.out.println("Press Enter to start benchmark...");
        new BufferedReader(new InputStreamReader(System.in)).readLine();

        System.out.println("\nStarting benchmarks...\n");

        // Benchmark 1: Light load
        BenchmarkConfig lightConfig = new BenchmarkConfig(
                100,    // 100 requests
                5,      // 5 concurrent threads
                "/api/health",
                "localhost",
                8010
        );

        System.out.println("Benchmark 1: Light Load (100 requests, 5 threads)");
        System.out.println("-".repeat(60));
        BenchmarkResult lightResult = runBenchmark(lightConfig);
        System.out.println(lightResult);
        System.out.println();

        // Benchmark 2: Medium load
        BenchmarkConfig mediumConfig = new BenchmarkConfig(
                500,    // 500 requests
                20,     // 20 concurrent threads
                "/api/health",
                "localhost",
                8010
        );

        System.out.println("Benchmark 2: Medium Load (500 requests, 20 threads)");
        System.out.println("-".repeat(60));
        BenchmarkResult mediumResult = runBenchmark(mediumConfig);
        System.out.println(mediumResult);
        System.out.println();

        // Benchmark 3: Heavy load
        BenchmarkConfig heavyConfig = new BenchmarkConfig(
                1000,   // 1000 requests
                50,     // 50 concurrent threads
                "/api/health",
                "localhost",
                8010
        );

        System.out.println("Benchmark 3: Heavy Load (1000 requests, 50 threads)");
        System.out.println("-".repeat(60));
        BenchmarkResult heavyResult = runBenchmark(heavyConfig);
        System.out.println(heavyResult);
        System.out.println();

        // Summary
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   Benchmark Summary                                    ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.printf("Light Load Throughput:  %.2f req/sec\n", lightResult.throughput);
        System.out.printf("Medium Load Throughput: %.2f req/sec\n", mediumResult.throughput);
        System.out.printf("Heavy Load Throughput:  %.2f req/sec\n", heavyResult.throughput);
        System.out.println();
        
        double improvement = heavyResult.throughput / lightResult.throughput;
        System.out.printf("Performance Improvement (Heavy vs Light): %.2fx\n", improvement);
    }
}
