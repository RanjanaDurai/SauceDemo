package com.saucedemo.tests;
import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.LoginPage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.FindBy;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Test(groups = {"smoke"})
public class LoginTests extends BaseTest 
{
    protected WebDriver driver;

    
    @Test(dataProvider = "loginData")
    public void multiLoginTest(String user, String pass) {
        LoginPage lp = new LoginPage(getDriver()); 
        lp.loginToApplication(user, pass);
        Assert.assertEquals(driver.getTitle(),"Swag Labs", "Expected title should be 'Swag Labs' after successful login");
        //Assert.assertTrue(driver.findElement(By.className("error-message-container error")).isDisplayed(), "Error message should be displayed for invalid credentials");
        
    }

    @DataProvider(name = "loginData", parallel = true)
    public Object[][] getData() {
        return new Object[][] {
            {"standard_user", "secret_sauce"},      // Correct Data
            {"WrongUser", "admin123"},  // Incorrect User
            {"standard_user", "wrongPass"},     // Incorrect Pass
            {"", ""},
            {"locked_out_user","secret_sauce"}                    // Empty Fields
        };
    }
}
    

