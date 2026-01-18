# RetroCalc II

This project is a time calculator. It adds and subtracts hours, minutes and seconds. There is a limit of 6 digits on all entered hours, minutes and seconds. The project has been implemented in JavaFX. An AI code generation tool was used with this project.

## How to Compile and Run

**Note:** You must explicitly specify a profile (`-Psilicon` or `-Pintel`) for all build commands.

### A. FAT jar (sequential builds)
```bash
mvn clean package -Psilicon
# Output: target/RetroCalcII-1.0.0-mac-aarch64-fat.jar
mvn clean package -Pintel
# Output: target/RetroCalcII-1.0.0-mac-fat.jar
```

### B. Command Line with Modules

To run with modules, you need the "thin" jar (containing only project classes) and the platform-specific dependencies. Since JavaFX is platform-dependent, you must build separate distributions for Silicon and Intel.

#### 1. Silicon (Mac M1/M2/M3)

1. Clean and build the JAR and dependencies:
   ```bash
   rm -rf app-jars-silicon
   rm -rf target
   mvn clean compile jar:jar dependency:copy-dependencies -Psilicon -DoutputDirectory=app-jars-silicon -DexcludeTransitive=true
   ```
2. Copy the built JAR:
   ```bash
   cp target/RetroCalcII-1.0.0-mac-aarch64.jar app-jars-silicon/
   ```
3. Run the application:
   ```bash
   java --module-path app-jars-silicon --module za.net.naturalapps1000.retrocalc/za.net.naturalapps1000.retrocalc.Launcher
   ```

#### 2. Intel (Mac x64)

1. Clean and build the JAR and dependencies:
   ```bash
   rm -rf app-jars-intel
   rm -rf target
   mvn clean compile jar:jar dependency:copy-dependencies -Pintel -DoutputDirectory=app-jars-intel -DexcludeTransitive=true
   ```
2. Copy the built JAR:
   ```bash
   cp target/RetroCalcII-1.0.0-mac.jar app-jars-intel/
   ```
3. Run the application:
   ```bash
   java --enable-native-access=javafx.graphics --module-path app-jars-intel --module za.net.naturalapps1000.retrocalc/za.net.naturalapps1000.retrocalc.Launcher
   ```

### C. Development run

To run directly while developing:
```bash
mvn clean javafx:run -Psilicon
```

### Special instructions
Click on the segmented display to edit hours, minutes or seconds respectively.
