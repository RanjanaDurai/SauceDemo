package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import com.saucedemo.utils.DDTFileHandling;


public class LoginTests extends BaseTest 
{        
    //Basic Hardcoded DataProvider
    @DataProvider(name = "loginData", parallel = true)
    public Object[][] getData() {
        return new Object[][] {
            {"standard_user", "secret_sauce"},      // Correct Data
            {"WrongUser", "admin123"},  // Incorrect User
            {"standard_user", "wrongPass"},     // Incorrect Pass
            {"", ""},
            {"problem_user",""},
            {"performance_glitch_user",""},
            {"error_user",""},
            {"visual_user",""},
            {"locked_out_user","secret_sauce"}                    // Empty Fields
        };
    
    }

    //DDT Parallel DataProvider
    @DataProvider(name = "excelData", parallel = true)
    public Object[][] getDataFromExcel() 
    {
        return DDTFileHandling.getTestData("LoginCredentials");
    }

    
    @Test(dataProvider = "excelData", groups={"Smoke"})
    public void multiLoginTest(String user, String pass, String expected, String Type) 
    {
        LoginPage lp = new LoginPage(getDriver());
        lp.loginToApplication(user, pass);

        switch (Type.toUpperCase()) {
        case "URLCHECK":
            Assert.assertTrue(getDriver().getCurrentUrl().contains(expected));
            break;

        case "ERRORCHECK":
            Assert.assertTrue(lp.getErrorMessage().contains(expected));
            break;

        case "IMAGECHECK":
            String actualSrc = lp.getFirstProductImageSrc();
            Assert.assertTrue(actualSrc.contains(expected), 
                "Image was expected to be broken for problem_user, but it loaded correctly!");
            break;
    
        }

    }

    
}

