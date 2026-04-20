package com.saucedemo.base;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.saucedemo.config.ConfigManager;

public class BaseTest
{
    protected static ThreadLocal<WebDriver> driver = new ThreadLocal<>();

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
        } else if (browserName.equalsIgnoreCase("firefox")) {
            driver.set(new FirefoxDriver());
        }

        driver.get().manage().window().maximize();
        driver.get().get(appUrl); // Dynamically loads the URL from the properties file
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
        }
    }

}