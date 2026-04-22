package com.saucedemo.utils;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import com.saucedemo.config.*;

// WebDriverManager → automatically downloads and configures the correct
//                    browser driver binary (chromedriver, geckodriver, etc.)
//                    so you never hardcode driver paths
import io.github.bonigarcia.wdm.WebDriverManager;

// Duration → used to express time values cleanly (Duration.ofSeconds(10))
//            instead of raw integers that force the reader to guess the unit
import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class Drivers 
{
    private static final Logger log = LogManager.getLogger(Drivers.class);

    // -------------------------------------------------------------------------
    // LINE 54: THREADLOCAL — THE CORE OF THIS CLASS
    //
    // JARGON: ThreadLocal<T>
    // A ThreadLocal is a special container that holds one value PER thread.
    // When Thread-1 calls driverThreadLocal.set(chromeDriver1), only Thread-1
    // can ever get that value back via driverThreadLocal.get().
    // Thread-2's call to driverThreadLocal.get() returns its OWN value — null
    // until Thread-2 calls set() with its own driver.
    //
    // Think of it like a coat check: each person (thread) gets a numbered ticket.
    // When you retrieve your coat, you only ever get YOUR coat — never someone
    // else's, even though they're stored in the same cloakroom (ThreadLocal).
    //
    // 'private'       → no class outside can access or corrupt this
    // 'static'        → one ThreadLocal for the entire class (all threads share
    //                   the container, but each gets their own slot inside it)
    // 'final'         → the reference to the ThreadLocal never changes — only
    //                   the value inside each thread's slot changes
    // -------------------------------------------------------------------------
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private Drivers() 
    {
        throw new IllegalStateException(
            "DriverFactory is a utility class and should not be instantiated. "
            + "Use DriverFactory.initDriver() and DriverFactory.getDriver() directly."
        );
    }

    // =========================================================================
    // LINE 85: initDriver() — CREATES AND STORES THE DRIVER FOR THIS THREAD
    //
    // Called in @BeforeMethod in BaseTest.
    // Reads browser + headless config from ConfigManager (no hardcoding).
    // Creates the right driver, configures it, stores it in ThreadLocal.
    //
    // WHY 'synchronized' is NOT needed here:
    // Each thread calls initDriver() for ITSELF. ThreadLocal.set() is inherently
    // thread-safe per slot. No two threads ever write to the same slot.
    // =========================================================================
    public static void initDriver() 
    {
        String browser = ConfigManager.get("browser").toLowerCase();
        boolean headless = ConfigManager.getBoolean("headless");

        log.info("Initialising {} driver | headless={}", browser, headless);

        WebDriver driver = switch (browser) 
        {
            case "chrome" ->
            {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = buildChromeOptions(headless);
                yield new ChromeDriver(options);
            }
            case "firefox" ->
            {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = buildFirefoxOptions(headless);
                yield new FirefoxDriver(options);
            }
            case "edge" ->
            {
                WebDriverManager.edgedriver().setup();
                EdgeOptions options = buildEdgeOptions(headless);
                yield new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException(
                "Unsupported browser: '" + browser + "'. "
                + "Supported values: chrome, firefox, edge. "
                + "Check your config-" + System.getProperty("env", "staging") + ".properties"
            );
        };

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driverThreadLocal.set(driver);

        log.info("Driver initialised successfully for thread: {}",
            Thread.currentThread().getName());
    }

    public static WebDriver getDriver() 
    {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) 
        {
            throw new IllegalStateException(
                "WebDriver is null for thread: " + Thread.currentThread().getName()
                + ". Did you call DriverFactory.initDriver() in @BeforeMethod?"
            );
        }
        return driver;
    }

    // =========================================================================
    // LINE 179: quitDriver() — CLEANS UP THIS THREAD'S DRIVER
    //
    // CRITICAL: This method does TWO things, both mandatory:
    //
    // 1. driver.quit() — closes ALL browser windows opened by this driver AND
    //    ends the ChromeDriver/GeckoDriver process. Without this, your CI server
    //    accumulates zombie browser processes until it runs out of memory.
    //    NOTE: driver.close() only closes the current window — it does NOT
    //    kill the driver process. Always use quit() in teardown.
    //
    // 2. driverThreadLocal.remove() — removes this thread's driver reference
    //    from the ThreadLocal map. Without this, the reference is retained
    //    in memory for the lifetime of the thread. In thread-pool environments
    //    (like TestNG's parallel executor which REUSES threads across tests),
    //    a stale driver reference from a previous test leaks into the next test.
    //    This is called a "ThreadLocal memory leak" — a senior-level concept
    //    that interviewers love to ask about.
    // =========================================================================
    public static void quitDriver() 
    {
        WebDriver driver = driverThreadLocal.get();

        if (driver != null) 
        {
            log.info("Quitting driver for thread: {}", Thread.currentThread().getName());
            try 
            {
                driver.quit();
            } 
            catch (Exception e) 
            {
                log.warn("Exception during driver.quit() — browser may already be closed: {}",e.getMessage());
            } 
            finally 
            {
                driverThreadLocal.remove();
                log.info("Driver removed from ThreadLocal for thread: {}",Thread.currentThread().getName());
            }
        } 
        else 
        {
            log.warn("quitDriver() called but no driver found for thread: {}. "
                + "Was initDriver() called?", Thread.currentThread().getName());
        }
    }

    // =========================================================================
    // PRIVATE HELPER METHODS — BROWSER OPTIONS BUILDERS
    //
    // WHY separate methods instead of inline in the switch?
    // 1. Each browser's option list will grow (extensions, proxy, download path)
    // 2. Keeps initDriver() readable — one screen, one purpose
    // 3. Options builders can be independently unit tested
    // 4. Easier to add conditional logic per browser without tangling with init
    // =========================================================================

    // -------------------------------------------------------------------------
    // LINE 222: buildChromeOptions()
    // ChromeOptions.addArguments() passes command-line flags to Chrome on launch.
    // These specific flags are the industry-standard set for stable CI execution.
    // -------------------------------------------------------------------------
    private static ChromeOptions buildChromeOptions(boolean headless) 
    {
        ChromeOptions options = new ChromeOptions();

        if (headless) {
            // --headless=new → Chrome's modern headless mode (introduced in Chrome 112)
            // The old '--headless' flag had rendering differences vs headed Chrome.
            // '--headless=new' uses the same rendering engine as headed — tests behave
            // identically in CI as on your local machine.
            options.addArguments("--headless=new");
        }

        // --disable-gpu: prevents GPU-related crashes in headless/virtual environments
        // --no-sandbox: required in Docker/Linux CI — Chrome's sandbox needs OS-level
        //               privileges that are not available inside containers by default
        // --disable-dev-shm-usage: prevents Chrome from using /dev/shm (shared memory)
        //   which is often too small in Docker containers, causing random crashes
        // --window-size: ensures consistent viewport in headless mode (no OS window)
        // --remote-allow-origins=*: required for Selenium 4 + Chrome 111+ to allow
        //   the WebSocket connection between WebDriver and the browser
        options.addArguments(
            "--disable-gpu",
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--window-size=1920,1080",
            "--remote-allow-origins=*"
        );

        // Suppress Chrome's "automation controlled" infobar — some apps detect
        // this flag and alter their behaviour (CAPTCHAs, popups, feature flags)
        options.setExperimentalOption("excludeSwitches",
            new String[]{"enable-automation"});

        log.debug("ChromeOptions configured | headless={}", headless);
        return options;
    }
    private static FirefoxOptions buildFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();

        if (headless) {
            options.addArguments("--headless");
        }

        options.addArguments("--width=1920", "--height=1080");

        log.debug("FirefoxOptions configured | headless={}", headless);
        return options;
    }
    private static EdgeOptions buildEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();

        if (headless) {
            options.addArguments("--headless=new");
        }

        options.addArguments(
            "--disable-gpu",
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--window-size=1920,1080",
            "--remote-allow-origins=*"
        );

        log.debug("EdgeOptions configured | headless={}", headless);
        return options;
    }

}
    

