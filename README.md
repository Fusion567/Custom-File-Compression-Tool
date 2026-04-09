# 🗜️ Huffman Compression Tool

A robust, **lossless file compression tool** built in Core Java using **Huffman Coding**. Supports Text, CSV, and Binary files with guaranteed **100% data integrity**.

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![JUnit5](https://img.shields.io/badge/JUnit-5.10-25A162?style=for-the-badge&logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![Maven](https://img.shields.io/badge/Maven-3.9%2B-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

---

## 📋 Table of Contents

- [Features](#-features)
- [Prerequisites](#-prerequisites)
- [Installation](#-installation)
- [Building the Project](#-building-the-project)
- [Running the Application](#-running-the-application)
- [Usage Guide](#-usage-guide)
- [Project Structure](#-project-structure)
- [.huff File Format](#-huff-file-format)
- [How It Works](#-how-it-works)
- [Running Tests](#-running-tests)
- [Performance & Complexity](#-performance--complexity)
- [Troubleshooting](#-troubleshooting)
- [Contributing](#-contributing)

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| **Lossless Compression** | Byte-for-byte identical decompression guaranteed |
| **Universal File Support** | Works with `.txt`, `.csv`, `.json`, `.xml`, `.bin`, and any binary format |
| **Custom `.huff` Format** | Compact binary format with embedded tree metadata |
| **Efficient Bit-Packing** | Manual bit-level I/O — no wasted space from byte-alignment |
| **Interactive Console UI** | ANSI-colored menu with real-time metrics display |
| **CLI Mode** | Non-interactive command-line interface for scripting |
| **Integrity Verification** | Built-in byte-for-byte comparison tool |
| **Edge Case Handling** | Empty files, single-byte files, uniform data, all 256 byte values |
| **35 JUnit 5 Tests** | Comprehensive test suite including 1MB file round-trip |

---

## 🔧 Prerequisites

Before you begin, make sure you have the following installed on your system:

### 1. Java Development Kit (JDK) 17 or higher

**Windows:**
1. Download JDK 17+ from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [Adoptium (Eclipse Temurin)](https://adoptium.net/)
2. Run the installer
3. Add Java to your system PATH:
   - Open **System Properties** → **Environment Variables**
   - Under **System Variables**, find `Path` and click **Edit**
   - Add the JDK `bin` directory (e.g., `C:\Program Files\Java\jdk-17\bin`)
   - Set `JAVA_HOME` to the JDK root (e.g., `C:\Program Files\Java\jdk-17`)
4. Verify installation:
   ```bash
   java --version
   javac --version
   ```

**macOS:**
```bash
brew install openjdk@17
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

### 2. Apache Maven 3.9+ (Recommended)

Maven handles dependency management (JUnit 5) and builds.

**Windows:**
1. Download from [maven.apache.org](https://maven.apache.org/download.cgi)
2. Extract to a directory (e.g., `C:\Program Files\Apache\maven`)
3. Add `<maven-dir>\bin` to your system `Path`
4. Verify:
   ```bash
   mvn --version
   ```

**macOS:**
```bash
brew install maven
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt install maven
```

> **Note:** Maven is optional. You can build with `javac` directly, but Maven is needed to run the JUnit 5 test suite.

---

## 📥 Installation

### Clone or Download

```bash
# Clone the repository
git clone https://github.com/your-username/huffman-compression-tool.git
cd huffman-compression-tool

# OR download and extract the ZIP, then navigate to the project folder
cd "Custom File Compression Tool"
```

### Verify Project Structure

After downloading, your directory should look like this:

```
Custom File Compression Tool/
├── pom.xml
├── build.bat
├── run-tests.bat
├── README.md
└── src/
    ├── main/java/com/huffman/    (14 source files)
    └── test/java/com/huffman/    (4 test files)
```

---

## 🔨 Building the Project

### Option A: Maven (Recommended)

```bash
# Compile the project
mvn clean compile

# Compile + Run tests + Package as JAR
mvn clean package

# Skip tests during build (faster)
mvn clean package -DskipTests
```

After a successful build, the executable JAR is located at:
```
target/huffman-compression-tool-1.0.0.jar
```

### Option B: Direct `javac` (No Maven)

Use the included batch script:

```bash
# Windows
build.bat

# Manual compilation (any OS)
mkdir -p out/classes
javac -d out/classes src/main/java/com/huffman/**/*.java src/main/java/com/huffman/*.java
cd out/classes
jar cfe ../huffman-tool.jar com.huffman.Main com/
cd ../..
```

### Option C: IDE (IntelliJ IDEA / Eclipse / VS Code)

1. **IntelliJ IDEA**: `File` → `Open` → Select the project folder → It auto-detects the Maven `pom.xml`
2. **Eclipse**: `File` → `Import` → `Maven` → `Existing Maven Projects` → Browse to folder
3. **VS Code**: Install the *Extension Pack for Java*, then open the folder

---

## 🚀 Running the Application

### Interactive Mode (Console UI)

```bash
# With Maven build
java -jar target/huffman-compression-tool-1.0.0.jar

# With manual build
java -jar out/huffman-tool.jar

# Or run directly from classes
java -cp out/classes com.huffman.Main
```

This launches the interactive menu:

```
  ╔══════════════════════════════════════════════════════════════╗
  ║       ██╗  ██╗██╗   ██╗███████╗███████╗                      ║
  ║       ███████║██║   ██║█████╗  █████╗                        ║
  ║       ██║  ██║╚██████╔╝██║     ██║                           ║
  ║                                                              ║
  ║    Huffman Compression Tool   v1.0                           ║
  ║    Lossless • Binary-Safe • O(n log n)                       ║
  ╚══════════════════════════════════════════════════════════════╝

  ─────────────────────────────────────────────
  MAIN MENU
  ─────────────────────────────────────────────
  [1]  Compress a file
  [2]  Decompress a .huff file
  [3]  Verify data integrity
  [4]  File information
  [0]  Exit
```

### CLI Mode (Non-Interactive)

Perfect for scripting and automation:

```bash
# Compress a file
java -jar target/huffman-compression-tool-1.0.0.jar compress myfile.txt

# Compress with custom output path
java -jar target/huffman-compression-tool-1.0.0.jar compress myfile.txt output.huff

# Decompress a .huff file
java -jar target/huffman-compression-tool-1.0.0.jar decompress myfile.txt.huff

# Decompress with custom output path
java -jar target/huffman-compression-tool-1.0.0.jar decompress myfile.txt.huff restored.txt
```

---

## 📖 Usage Guide

### 1. Compressing a File

1. Run the application and select option `[1]`
2. Enter the path to the file you want to compress:
   ```
   ? Input file path: C:\Documents\report.txt
   ? Output path (Enter for default): 
   ```
3. The tool outputs real-time metrics:
   ```
   ┌─────────────────────── RESULT ───────────────────────┐
   │   Operation        : COMPRESS                        │
   │   Original Size    : 45.67 KB (46762 B)              │
   │   Compressed Size  : 26.12 KB (26746 B)              │
   │   Compression Ratio: 42.80%                          │
   │   Processing Time  : 12 ms                           │
   │   Output File      : ...Documents\report.txt.huff    │
   │   ✓ Compression successful.                          │
   └─────────────────────────────────────────────────────┘
   ```

> **Tip:** You can drag and drop a file into the terminal window instead of typing the path.

### 2. Decompressing a File

1. Select option `[2]`
2. Enter the `.huff` file path:
   ```
   ? Input .huff file path: C:\Documents\report.txt.huff
   ? Output path (Enter for default): 
   ```
3. The original file is restored with 100% integrity.

### 3. Verifying Data Integrity

1. Select option `[3]`
2. Provide both the original and decompressed file paths:
   ```
   ? Original file path: C:\Documents\report.txt
   ? Decompressed file path: C:\Documents\report.txt
   
   ✓ VERIFIED: Files are byte-for-byte identical! 100% data integrity.
   ```

### 4. Viewing File Information

Select option `[4]` and enter a file path to see size, type, and extension details.

### Supported File Types

| Type | Extensions | Notes |
|------|-----------|-------|
| Text | `.txt`, `.log`, `.md` | Best compression ratios (40-65%) |
| Structured Data | `.csv`, `.json`, `.xml`, `.html` | Good compression (35-55%) |
| Binary | `.bin`, `.dat`, `.exe` | Varies by entropy |
| Already Compressed | `.zip`, `.jpg`, `.png` | May increase size (low entropy gain) |

---

## 📁 Project Structure

```
src/main/java/com/huffman/
├── Main.java                          # Entry point: CLI + interactive mode
│
├── model/                             # Data structures
│   ├── HuffmanNode.java               # Abstract base class (Comparable)
│   ├── LeafNode.java                  # Leaf: stores byte value + frequency
│   ├── InternalNode.java              # Internal: stores left/right children
│   └── CompressionResult.java         # Immutable metrics DTO (Builder pattern)
│
├── service/                           # Core algorithms
│   ├── FrequencyAnalyzer.java         # O(n) byte frequency counting
│   ├── HuffmanTreeBuilder.java        # O(k log k) tree construction + code gen
│   ├── HuffmanEncoder.java            # Serializes tree + writes bit-packed data
│   ├── HuffmanDecoder.java            # Reconstructs tree + decodes bit stream
│   └── CompressionService.java        # Facade orchestrating the full pipeline
│
├── ui/                                # Presentation layer
│   └── ConsoleUI.java                 # ANSI-colored interactive console menu
│
└── util/                              # Low-level utilities
    ├── BitWriter.java                 # Bit-level output (MSB-first packing)
    ├── BitReader.java                 # Bit-level input (MSB-first unpacking)
    └── FileUtils.java                 # File I/O helpers, size formatting
```

---

## 📦 .huff File Format

The custom binary format stores everything needed for self-contained decompression:

```
┌──────────────────────────────────────────────────────────────────┐
│  Offset  │  Size     │  Field              │  Description        │
├──────────┼───────────┼─────────────────────┼─────────────────────┤
│  0       │  4 bytes  │  MAGIC              │  "HUFF" (0x48554646)│
│  4       │  1 byte   │  VERSION            │  0x01               │
│  5       │  8 bytes  │  ORIGINAL_SIZE      │  Original file size │
│  13      │  8 bytes  │  TOTAL_ENCODED_BITS │  Exact bit count    │
│  21      │  1 byte   │  TRAILING_BITS      │  Valid bits in last │
│  22      │  4 bytes  │  TREE_SIZE          │  Serialized tree len│
│  26      │  variable │  TREE_DATA          │  Pre-order tree     │
│  26+T    │  variable │  ENCODED_DATA       │  Bit-packed payload │
└──────────────────────────────────────────────────────────────────┘
```

---

## ⚙️ How It Works

### Compression Pipeline

```
Input File  →  Read Bytes  →  Count Frequencies  →  Build Huffman Tree
                                   O(n)                 O(k log k)
                                                            │
Output .huff  ←  Write Binary  ←  Encode Bits  ←  Generate Codes
                                     O(n)              O(k)
```

1. **Read**: Load the entire file as a raw byte array
2. **Frequency Analysis**: Count occurrences of each byte (0–255) using `HashMap`
3. **Tree Construction**: Insert leaf nodes into a `PriorityQueue` (min-heap), then repeatedly merge the two lowest-frequency nodes
4. **Code Generation**: DFS traversal — left = `0`, right = `1` — produces prefix-free bit strings
5. **Encoding**: Replace each input byte with its Huffman code, pack bits into bytes, write `.huff` file

### Decompression Pipeline

```
.huff File  →  Read Header  →  Reconstruct Tree  →  Walk Tree Bit-by-Bit  →  Output
                                                         O(n)
```

### Bit-Packing (The Critical Detail)

Java writes **bytes**, not bits. Huffman codes like `"010"` or `"1101"` must be packed tightly:

- **BitWriter** accumulates bits into a buffer. Every 8th bit triggers a byte flush.
- The last byte may be partial — e.g., only 5 of 8 bits are real data.
- The `TRAILING_BITS` header field tells the decoder to ignore the padding zeros.

---

## 🧪 Running Tests

### With Maven

```bash
# Run all 35 tests
mvn test

# Run with verbose output
mvn test -X

# Run a specific test class
mvn test -Dtest=CompressionServiceTest

# Run a specific test method
mvn test -Dtest=CompressionServiceTest#testEnglishText
```

### Test Suite Overview

| Test Class | Tests | What It Covers |
|------------|-------|----------------|
| `FrequencyAnalyzerTest` | 6 | Empty data, single byte, repeated, all 256 values, uniform |
| `HuffmanTreeBuilderTest` | 7 | Empty map, single symbol, prefix-free property, full byte range |
| `CompressionServiceTest` | 14 | End-to-end: empty, 1-byte, text, CSV, binary, 1MB, corrupt file |
| `BitIOTest` | 8 | Bit-level: padding, round-trip, boundary, multi-byte, invalid input |

### Expected Output

```
[INFO] Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 📊 Performance & Complexity

| Phase | Time Complexity | Space Complexity |
|-------|----------------|-----------------|
| Frequency Counting | O(n) | O(k) |
| Tree Construction | O(k log k) | O(k) |
| Code Generation | O(k) | O(k) |
| Encoding | O(n) | O(n) |
| Decoding | O(n) | O(n) |

Where **n** = file size in bytes, **k** = unique byte values (max 256).

### Expected Compression Ratios

| Input Type | Typical Ratio |
|------------|--------------|
| English text | 40–60% reduction |
| CSV / structured data | 35–55% reduction |
| Source code | 30–50% reduction |
| Repetitive data (e.g., "AAAA...") | 85–95% reduction |
| Random binary | 0–5% (may increase size) |

---

## 🔍 Troubleshooting

### 1. `'java' is not recognized as an internal or external command`
**Cause:** Java is not installed or not on PATH.  
**Fix:** Install JDK 17+ and add `<JDK_HOME>\bin` to your system `Path` variable.

### 2. `'mvn' is not recognized`
**Cause:** Maven is not installed.  
**Fix:** Install Maven and add `<MAVEN_HOME>\bin` to your system `Path`. Or use `build.bat` for a Maven-free build.

### 3. `Not a valid .huff file: invalid magic number`
**Cause:** The file you're trying to decompress is not a `.huff` file or is corrupted.  
**Fix:** Ensure you're pointing to a file created by this tool.

### 4. `Compressed file is larger than the original`
**Cause:** The input has high entropy (e.g., already compressed files, random data). Huffman coding adds overhead (tree metadata + header) that exceeds savings.  
**This is expected behavior**, not a bug.

### 5. ANSI colors not showing in terminal
**Cause:** Windows CMD doesn't support ANSI by default.  
**Fix:** Use **Windows Terminal**, **PowerShell 7+**, or **Git Bash** instead of legacy `cmd.exe`.

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/my-feature`
3. Commit your changes: `git commit -m "Add my feature"`
4. Push to the branch: `git push origin feature/my-feature`
5. Open a Pull Request

### Code Style

- Use Java naming conventions (camelCase methods, PascalCase classes)
- Add Javadoc to all public methods
- Write JUnit 5 tests for new functionality
- Keep methods focused and under 30 lines where possible

---

## 📄 License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

---

<p align="center">
  Built with ☕ Java 17 &nbsp;•&nbsp; Tested with 🧪 JUnit 5 &nbsp;•&nbsp; Packed with 🔬 Bit-level precision
</p>
