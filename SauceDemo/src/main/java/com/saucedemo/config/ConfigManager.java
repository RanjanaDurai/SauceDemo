package com.saucedemo.config;

import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;
import java.util.Objects;

public class ConfigManager 
{
    private static volatile ConfigManager instance;
    private final Properties properties; //key values pairs as extracted from .properties file.

    // -------------------------------------------------------------------------
    // LINE 17: PRIVATE CONSTRUCTOR
    // JARGON: private constructor
    // This is the core enforcement mechanism of the Singleton pattern.
    // -------------------------------------------------------------------------
    private ConfigManager() 
    {
        String fileName;
        String env = System.getProperty("env");
        if (env == null || env.isEmpty()) 
        {
            env = "staging";
        }
        
        fileName = "config-" + env + ".properties";
        properties = new Properties();
        String fullResourcePath = "com/saucedemo/resources/" + fileName;
        
        System.out.println("DEBUG: Looking for: " + fullResourcePath);
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fullResourcePath)) 
        {
            Objects.requireNonNull
            (
                inputStream,
                "Config file not found on classpath: " + fileName
                + " — did you create src/main/resources/" + fileName + "?"
            );
            properties.load(inputStream);

        } 
        catch (IOException e) 
        {
            throw new RuntimeException(
                "Failed to load config file: " + fileName, e
            );
        }
    }

    // =========================================================================
    // LINE 116: getInstance() — THE GATEKEEPER
    // This is the ONLY way to get a ConfigManager. All other classes call this.
    //
    // JARGON: Double-Checked Locking
    // This is a thread-safe Singleton initialisation pattern.
    //
    // NAIVE APPROACH (broken under parallel execution):
    //   if (instance == null) { instance = new ConfigManager(); }
    //   Problem: Thread-1 and Thread-2 both check "is it null?" simultaneously.
    //   Both see null. Both create a new instance. Now you have TWO instances.
    //   With 4 parallel threads in TestNG, this happens regularly.
    public static ConfigManager getInstance() 
    {
        if (instance == null) 
        {
            synchronized (ConfigManager.class) 
            {
                if (instance == null) 
                {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    // =========================================================================
    // LINE 152: get() — THE MAIN RETRIEVAL METHOD
    // Reads a String value by key. Throws a clear error if key doesn't exist.
    //
    // WHY throw instead of returning null?
    // If a key is missing and we return null, the caller gets a NullPointerException
    // somewhere deep in DriverFactory or a PageObject — with no clue why.
    // Throwing here with the key name makes the bug immediately obvious:
    //   "Missing config key: 'base.url' — check config-staging.properties"
    // This is called "fail fast" — surface errors early, loudly, and clearly.
    // =========================================================================
    public static String get(String key) 
    {
        String value = getInstance().properties.getProperty(key);
        if (value == null || value.isBlank()) 
        {
            throw new RuntimeException(
                "Missing or empty config key: '" + key + "'"
                + " — check your config-" + System.getProperty("env", "staging") + ".properties"
            );
        }
        return value.trim();
    }

    // =========================================================================
    // LINE 175: getInt() — CONVENIENCE METHOD FOR NUMERIC KEYS
    // WHY a separate method?
    // Properties files store everything as Strings. "10" is a String, not an int.
    // Callers should not repeat Integer.parseInt(ConfigManager.get("explicit.wait"))
    // everywhere — that's duplication and a parse-error risk in every caller.
    // Centralise the conversion here. One place to fix if the key name changes.
    // =========================================================================
    public static int getInt(String key) 
    {
        try 
        {
            return Integer.parseInt(get(key));
        } 
        catch (NumberFormatException e) 
        {
            throw new RuntimeException("Config key '" + key + "' must be a valid integer. Found: '" + get(key) + "'", e);
        }
    }

    // =========================================================================
    // LINE 189: getBoolean() — CONVENIENCE METHOD FOR TRUE/FALSE KEYS
    // Boolean.parseBoolean() is lenient — "true", "TRUE", "True" all return true.
    // Anything else (including typos like "treu") returns false silently.
    // We wrap it here so future validation logic can be added in one place.
    // =========================================================================
    public static boolean getBoolean(String key) 
    {
        return Boolean.parseBoolean(get(key));
    }

    // =========================================================================
    // LINE 198: getOrDefault() — OPTIONAL KEYS
    // Some config keys are genuinely optional — if missing, use a sensible default.
    // Example: "screenshot.on.failure" might not exist in all environments.
    // Rather than adding it to every .properties file, callers pass a default value.
    // =========================================================================
    public static String getOrDefault(String key, String defaultValue) 
    {
        String value = getInstance().properties.getProperty(key);
        return (value != null && !value.isBlank()) ? value.trim() : defaultValue;
    }

    // =========================================================================
    // LINE 208: resetForTesting() — TEST UTILITY METHOD
    // JARGON: why would you test your test framework?
    // This framework itself should be testable — that's a senior-level concept.
    // This method resets the singleton so unit tests can load different configs
    // without one test's config leaking into another test's run.
    //
    // 'synchronized' keyword here: acquires the lock before resetting —
    // prevents a race condition where getInstance() runs simultaneously.
    //
    // Package-private (no access modifier) — only visible within com.saucedemo.config
    // package. Not public API. Not callable from test classes in other packages.
    // =========================================================================
    static synchronized void resetForTesting() 
    {
        instance = null;
    }
   
}
