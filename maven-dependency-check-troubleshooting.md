# Maven Dependency & OWASP Dependency-Check Troubleshooting

## 1. Mockito-Core Dependency Setup
**User:** mockito-core-5.14.2.jar maven dependency

**AI:** Here is the **Maven dependency** configuration for **`mockito-core` version 5.14.2**:

```xml
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>5.14.2</version>
    <scope>test</scope>
</dependency>
```

### 💡 Additional Artifacts (If needed)
If you are using **JUnit 5 (Jupiter)**, you will also want to include the JUnit extension artifact for seamless lifecycle integration:

```xml
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <version>5.14.2</version>
    <scope>test</scope>
</dependency>
```

### ⚠️ Note for Java 21+ Users
For modern Java versions, you may encounter dynamic agent loading warnings when mocking certain classes. You can resolve this in your `pom.xml` by configuring the `maven-surefire-plugin` and `maven-dependency-plugin` to attach Mockito as a Java agent. Refer to the documentation for the complete plugin configuration snippet.

---

## 2. Understanding `mvn -U -Psecurity dependency-check:check`
**User:** mvn -U -Psecurity dependency-check:check what it does

**AI:** The command `mvn -U -Psecurity dependency-check:check` is used to **scan your project's dependencies for known security vulnerabilities (CVEs)**. 

It generates a detailed report showing whether any third-party libraries you are using have publicly documented security flaws.

### 🔍 Command Breakdown

*   **`mvn`**
    Invokes Apache Maven, the build automation and project management tool.
*   **`-U` (or `--update-snapshots`)**
    Forces Maven to check for **updated snapshots and releases** on remote repositories. This ensures your project pulls the absolute latest version of your dependencies before running the security scan.
*   **`-Psecurity`**
    Activates a specific **Maven profile named `security`**. Profiles are defined in your project's `pom.xml` file. In this case, the profile likely contains specific configurations, system properties, or plugins needed for your security pipeline.
*   **`dependency-check:check`**
    Executes the `check` goal of the **OWASP Dependency-Check Maven Plugin**. This plugin analyzes the project's dependencies, collects evidence about them (like GroupID, ArtifactID, and Version), and cross-references them against the **National Vulnerability Database (NVD)** to look for matches.

### 📊 What happens when you run it?

1.  **Dependency Resolution:** Maven updates and downloads all required libraries.
2.  **Database Sync:** The OWASP plugin checks and downloads the latest vulnerability definitions from the NVD.
3.  **Analysis:** The plugin reviews your project's JAR files and dependencies.
4.  **Report Generation:** It creates an HTML report (usually located in `target/dependency-check-report.html`) detailing every vulnerability found, its severity score (CVSS), and links to fixes.
5.  **Build Failure (Optional):** If configured with a fail-threshold (e.g., fail on any "High" or "Critical" vulnerability), **the Maven build will fail**, preventing vulnerable code from moving forward in a CI/CD pipeline.

---

## 3. NVD API Key Warning
**User:** An NVD API Key was not provided - it is highly recommended to use an NVD API key as the update can take a VERY long time without an API Key

**AI:** This warning appears because older versions of the OWASP Dependency-Check plugin relied on raw data feeds (downloadable text/JSON files), but starting with **version 9.0.0**, the plugin switched to using the official **National Vulnerability Database (NVD) API** to fetch CVE data. 

Because the NVD enforces strict rate limits on anonymous traffic, the plugin has a built-in delay between requests so it doesn't get blocked. Without a key, your initial database download or daily updates can take **upwards of 10 to 30 minutes** (or fail entirely due to rate limiting). Adding a free API key increases your rate limit, dropping the update time down to seconds.

### 🛠️ How to Fix This

#### Step 1: Request a Free Key
Go to the official NVD API Key Request Page and submit your email. They will instantly email you a unique key. *(Note: Make sure to activate it within 7 days so it doesn't expire.)*

#### Step 2: Pass the Key to Maven (Without committing secrets)
The safest practice is to supply the key using an **environment variable** rather than hardcoding it into your `pom.xml`.

**Option A: Pass it directly via the Command Line**
You don't need to change any files. Simply inject the key as a Maven property (`-DnvdApiKey=...`) directly inside your execution command:

```bash
mvn -U -Psecurity dependency-check:check -DnvdApiKey=YOUR_ACTUAL_API_KEY_HERE
```

**Option B: Map it to an Environment Variable (Recommended for Local & CI/CD Pipelines)**
1. Save the key to your machine's environment variables:
   ```bash
   export NVD_API_KEY="your_api_key_here"
   ```
2. Update your `pom.xml` plugin definition so it maps to that environment variable:
   ```xml
   <plugin>
       <groupId>org.owasp</groupId>
       <artifactId>dependency-check-maven</artifactId>
       <version>13.0.0</version> <!-- Use the latest version available -->
       <configuration>
           <!-- The plugin will look for the NVD_API_KEY environment variable -->
           <nvdApiKeyEnvironmentVariable>NVD_API_KEY</nvdApiKeyEnvironmentVariable>
       </configuration>
   </plugin>
   ```

---

## 4. Troubleshooting Invalid API Key (Verification UUID Error)
**User:** at org.codehaus.plexus.classworlds.launcher.Launcher.main (Launcher.java:314)
Caused by: io.github.jeremylong.openvulnerability.client.nvd.NvdApiException: Invalid API Key: 04BB5-*****-E670D
On that page, please verify your email address and use the following UUID: 04BB5F05-E3C2-F111-8375-0EBF96DE670D

**AI:** This error means **Maven is sending the wrong value as your NVD API key**, causing the National Vulnerability Database to reject the request. 

The string beginning with `04BB5...` is **not your actual API key**. That is a verification UUID sent to your email to activate the key, or it's a placeholder you accidentally copied. The actual NVD API key is typically a **long alphanumeric string** provided only *after* you click the activation link.

### 🛠️ How to Fix This

#### 1. Formally Activate & Retrieve Your Real Key
1. Go back to the confirmation email you received from the NVD (`nvd@nist.gov`).
2. Click the **activation link** inside that email, or copy/paste it directly into your browser.
3. Once the web page loads and confirms your email is verified, it will display your **actual NVD API Key**. Copy that exact string.

#### 2. Clear Out the Wrong Value
```bash
unset NVD_API_KEY
```

#### 3. Run It with the Correct Key
```bash
mvn -U -Psecurity dependency-check:check -DnvdApiKey=YOUR_ACTUAL_API_KEY_HERE
```

---

## 5. Troubleshooting Invalid API Key (Freshly Generated Key Error)
**User:** *(Sends image showing Generated Key: `F7DD61CE-2325-4DD1-9B30-78C3EF1C4F77`)*
Caused by: io.github.jeremylong.openvulnerability.client.nvd.NvdApiException: Invalid API Key: F7DD6-*****-C4F77

**AI:** Based on the image provided, you have the **correct API key** format (`F7DD61CE-2325-4DD1-9B30-78C3EF1C4F77`), but the error message indicates that the OWASP plugin is still rejecting it. 

### 1. The Key Needs Time to "Wake Up" (Most Common)
The National Vulnerability Database (NVD) system takes time to replicate new keys across their servers. If you attempt to use a freshly generated key immediately, it will fail with an `Invalid API Key` error.
* **The Fix:** Wait **5 to 10 minutes** for the key to synchronize globally on the NVD side, then try running your command again.

### 2. Hidden Characters or Whitespace
* **The Fix:** Carefully type out or paste the key into a plain text editor first to ensure there are no spaces at the beginning or end before using it in your command.

### 3. Special Character Escaping Issues in the Terminal
* **The Fix:** Wrap the API key in **double quotes** when passing it via the command line:
  ```bash
  mvn -U -Psecurity dependency-check:check -DnvdApiKey="F7DD61CE-2325-4DD1-9B30-78C3EF1C4F77"
  ```

### 4. A Known Plugin Version Bug
* **The Fix:** Ensure you are using a modern version of the plugin in your `pom.xml` configuration (such as version `10.0.0` or higher). 

Alternatively, switch to using environment variables:
```bash
# For Mac/Linux:
export NVD_API_KEY="F7DD61CE-2325-4DD1-9B30-78C3EF1C4F77"

# For Windows PowerShell:
$env:NVD_API_KEY="F7DD61CE-2325-4DD1-9B30-78C3EF1C4F77"
```

---

## 6. Understanding the 402,946 Records Update Log
**User:** why NVD has `[INFO] NVD API has 402,946 records in this update`

**AI:** The `[INFO] NVD API has 402,946 records in this update` log occurs because **the OWASP Dependency-Check plugin is downloading or updating its local vulnerability database, and it found that over 400,000 records have been modified or added on the NVD servers.** 

### 1. This is Your Initial Sync (Cold Database)
If you are running the plugin for the first time, it starts with an empty database and pulls all historical records.

### 2. A Massive Schema Update at the NVD
Even if you run the scan daily, the NVD occasionally deploys major schema expansions across its entire data catalog. When nearly every vulnerability suddenly receives a fresh `lastModified` timestamp, the plugin flags all of them as "updated" and forces a full redownload.

---

## 7. Configuring Caching for Dependency-Check Data
**User:** How to optimize it: Make sure you set up persistent volume caching for the target/dependency-check-data/ folder in your build environment. How to do that?

**AI:** To prevent downloading all 400,000+ records on every build, you need to instruct your CI/CD platform to remember the contents of the dependency-check data folder between pipeline runs. 

### 🐙 1. GitHub Actions Configuration
```yaml
- name: Cache Dependency-Check Data
  uses: actions/cache@v4
  with:
    path: |
      ~/.m2/repository/org/owasp/dependency-check-data
      target/dependency-check-data
    key: ${{ runner.os }}-dependency-check-${{ github.run_id }}
    restore-keys: |
      ${{ runner.os }}-dependency-check-
```

### 🦊 2. GitLab CI Configuration
```yaml
cache:
  key: dependency-check-cache
  paths:
    - .m2/repository/
    - target/dependency-check-data/
```

### 🛠️ Best Practice: Lock the Data Directory in `pom.xml`
```xml
<configuration>
    <dataDirectory>${user.home}/.m2/dependency-check-data</dataDirectory>
    <nvdApiKeyEnvironmentVariable>NVD_API_KEY</nvdApiKeyEnvironmentVariable>
</configuration>
```

---

## 8. Working with `<nvdApiKeyEnvironmentVariable>`
**User:** `<nvdApiKeyEnvironmentVariable>NVD_API_KEY</nvdApiKeyEnvironmentVariable>`

**AI:** To make this tag work, you need to ensure the environment variable **`NVD_API_KEY`** is explicitly declared and accessible within the environment executing your Maven command. 

### 💻 Local Development Environments
*   **Mac / Linux:** `export NVD_API_KEY="your_key"`
*   **Windows (PowerShell):** `$env:NVD_API_KEY="your_key"`

### 🐙 CI/CD Setup Examples
*   **GitHub Actions:** Pass via `env: NVD_API_KEY: ${{ secrets.NVD_API_KEY }}`
*   **GitLab CI:** Define `NVD_API_KEY` in UI Variables (automatically exposed).
*   **Jenkins:** Use `environment { NVD_API_KEY = credentials('id') }`