package com.saucedemo.tests.UI.Components;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import com.saucedemo.utils.DDTFileHandling;


public class LoginTests extends BaseTest 
{        
    LoginPage loginPage;
    //Basic Hardcoded DataProvider
    // @DataProvider(name = "loginData", parallel = true)
    // public Object[][] getData() {
    //     return new Object[][] {
    //         {"standard_user", "secret_sauce"},      
    //         {"WrongUser", "admin123"},  
    //         {"standard_user", "wrongPass"},     
    //         {"", ""},
    //         {"problem_user",""},
    //         {"performance_glitch_user",""},
    //         {"error_user",""},
    //         {"visual_user",""},
    //         {"locked_out_user","secret_sauce"}                   
    //     };
    
    // }

    @BeforeMethod(alwaysRun=true)
    public void loginPageSetup()
    {
        this.loginPage= new LoginPage(getDriver());
    }
    

    @DataProvider(name = "excelDataforLogin", parallel = true)
    public Object[][] getDataFromExcel() 
    {
        return DDTFileHandling.getTestData("LoginCredentials");
    }

    
    @Test(dataProvider = "excelDataforLogin", groups={"Smoke"})
    public void multiLoginTest(String user, String pass, String expected, String Type) 
    {
        loginPage.loginToApplication(user, pass);

        switch (Type.toUpperCase()) {
        case "URLCHECK":
            Assert.assertTrue(getDriver().getCurrentUrl().contains(expected));
            break;

        case "ERRORCHECK":
            Assert.assertTrue(loginPage.getErrorMessage().contains(expected));
            break;

        case "IMAGECHECK":
            String actualSrc = loginPage.getFirstProductImageSrc();
            Assert.assertTrue(actualSrc.contains(expected), 
                "Image was expected to be broken for problem_user, but it loaded correctly!");
            break;
    
        }

    }

    
}

