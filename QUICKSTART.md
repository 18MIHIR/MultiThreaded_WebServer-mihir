# Quick Start Guide

## Prerequisites
- Java 8 or higher installed
- Port 8010 available

## Start the Server (Recommended - ThreadPool)

### Step 1: Compile
```bash
cd ThreadPool
javac *.java
```

### Step 2: Run Server
```bash
java Server
```

Expected output:
```
╔════════════════════════════════════════════════════════╗
║   HTTP/1.1 Server with ThreadPoolExecutor              ║
║   Port: 8010                                           ║
║   Thread Pool Size: 10                                 ║
║   Ready to accept connections...                       ║
```

### Step 3: Test in Another Terminal

#### Option A: Using Client Application
```bash
cd ThreadPool
java Client
```

#### Option B: Using curl
```bash
# Test home page
curl http://localhost:8010/

# Test health endpoint
curl http://localhost:8010/api/health

# Test with authentication
curl -u admin:password123 http://localhost:8010/api/stats

# Test POST
curl -u user:user123 -X POST -d "test" http://localhost:8010/api/echo
```

## Run Performance Benchmark

```bash
cd ThreadPool
java Benchmark
```

Follow the prompts to run load tests and see performance metrics.

## Test Endpoints

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | / | None | Welcome page |
| GET | /api/health | None | Health check |
| GET | /api/status | None | Server status |
| GET | /api/stats | admin | Request statistics |
| POST | /api/echo | user | Echo service |

## Default Credentials

- **Admin**: `admin:password123`
- **User**: `user:user123`

## Compare Implementations

To compare performance, run each version:

### ThreadPool (Fast)
```bash
cd ThreadPool && java Server
```

### Multithreaded (Medium)
```bash
cd Multithreaded && java Server
```

### SingleThreaded (Slow)
```bash
cd SingleThreaded && java Server
```

## Key Features Implemented

✅ HTTP/1.1 request parsing (GET/POST)  
✅ Request routing with pattern matching  
✅ Response headers and status codes  
✅ Basic authentication (RFC 7617)  
✅ ReentrantLock synchronization  
✅ ThreadPoolExecutor for concurrency  
✅ Request statistics tracking  
✅ Performance benchmarking  
✅ Error handling (400, 401, 404, etc.)  

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Port 8010 in use | Change port in Server.java |
| Permission denied | Run with proper permissions |
| Compilation error | Ensure Java 8+ is installed |
| Connection refused | Ensure server is running |
| Auth fails | Use credentials: admin/password123 or user/user123 |

## Next Steps

1. ✅ Run the server
2. ✅ Test endpoints with client
3. ✅ Review source code
4. ✅ Run benchmarks
5. ✅ Compare implementations
6. ✅ Modify and experiment

For detailed documentation, see [README.md](README.md)
