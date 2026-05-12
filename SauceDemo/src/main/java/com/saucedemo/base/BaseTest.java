package com.saucedemo.base;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import java.time.*;
import java.util.HashMap;
import java.util.Map;

import com.saucedemo.config.ConfigManager;

public class BaseTest
{
    protected static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static ThreadLocal<Map<String, Object>> pages = ThreadLocal.withInitial(HashMap::new);

    public static WebDriver getDriver() 
    {
        return driver.get();
    }
    
    @BeforeMethod(alwaysRun = true)
    public void setup() 
    {
        String browserName = ConfigManager.get("browser");
        String appUrl = ConfigManager.get("base.url");

        if (browserName == null) 
        {
            throw new RuntimeException("Browser name is null! Check your config.properties keys.");
        }
        if(appUrl == null)
        {
            throw new RuntimeException("App URL is null! Check your config.properties keys.");
        }

        if (browserName.equalsIgnoreCase("chrome")) 
            {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--remote-allow-origins=*");
                options.setCapability("browserVersion", "117");
                driver.set(new ChromeDriver(options));
        } 
        else if (browserName.equalsIgnoreCase("firefox")) 
        {
            driver.set(new FirefoxDriver());
        }

        driver.get().manage().window().maximize();
        driver.get().get(appUrl); 
    }
    
    @SuppressWarnings("unchecked")
    public static <T> T getPage(Class<T> pageClass) {
        String className = pageClass.getName();
        if (!pages.get().containsKey(className)) {
            try 
            {
                T page = pageClass.getDeclaredConstructor(WebDriver.class).newInstance(getDriver());
                pages.get().put(className, page);
            } catch (Exception e) {
                throw new RuntimeException("Failed to instantiate page: " + className);
            }
        }
        return (T) pages.get().get(className);
    }

    public static void waitForNetworkIdle(WebDriver driver) 
    {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        wait.until(d -> {
            long countBefore = (long) js.executeScript("return window.performance.getEntries().length");
            try { Thread.sleep(500); } catch (InterruptedException e) {}
            long countAfter = (long) js.executeScript("return window.performance.getEntries().length");
            return countBefore == countAfter;
        });
        
        System.out.println("LOG: Network is now idle.");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
            pages.remove();
        }
    }

}