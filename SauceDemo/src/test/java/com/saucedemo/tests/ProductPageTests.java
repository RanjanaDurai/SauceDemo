package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.ProductPage;
import com.saucedemo.pages.LoginPage;
import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import com.saucedemo.utils.DDTFileHandling;
import org.testng.annotations.BeforeMethod;
import java.util.*;
import java.util.stream.Collectors;

public class ProductPageTests extends BaseTest
{
    ProductPage productPage;
    WebDriverWait wait;
    LoginPage loginPage;


    @BeforeMethod(alwaysRun = true)
    public void productPageSetup() 
    {
        productPage = new ProductPage(getDriver());
        wait = new WebDriverWait(getDriver(), Duration.ofSeconds(10));
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.loginToApplication("standard_user", "secret_sauce");
    }

    @Test(groups={"Smoke"})
    public void verifyProductPageTitle() 
    {
        String actualTitle = productPage.getPageTitle();
        Assert.assertEquals(actualTitle, "Products", "Product page title does not match expected value.");
    }   
    
    @Test(groups={"Regression"})
    public void verifyValidProductImage() 
    {
        wait.until(ExpectedConditions.visibilityOf(productPage.Image));
        Assert.assertFalse(productPage.getProductImageSrc().contains("404"));
    }

    @Test(groups={"Regression"})
    public void verifyAccurateProductImage() 
    {
        wait.until(ExpectedConditions.visibilityOf(productPage.Image));
        Assert.assertTrue( productPage.isAccurateProductImageDisplayed());
    }

    @Test(groups={"Regression"})
    public void verifyToggleMenuOperation() 
    {
        wait.until(ExpectedConditions.visibilityOf(productPage.Image));
        productPage.toggleMenu();
        Assert.assertFalse(productPage.isMenuVisible());
    }
    
    
    @Test(groups={"Regression"})
    public void verifySortingLexicographicalOrder() 
    {
        wait.until(ExpectedConditions.visibilityOf(productPage.Image));
        List<String> actualList = productPage.getAllProductNames();
        productPage.selectSortOption("Name (A to Z)");
        List<String> expectedList = new ArrayList<>(actualList); 
        Collections.sort(expectedList); 
        Assert.assertEquals(expectedList, productPage.getAllProductNames(), "Not sorted as expected");
        
    }
    
    @Test(groups={"Regression"})
    public void verifySortingReverseLexicographicalOrder() 
    {
        wait.until(ExpectedConditions.visibilityOf(productPage.Image));
        List<String> actualList = productPage.getAllProductNames();
        productPage.selectSortOption("Name (Z to A)");
        List<String> expectedList = new ArrayList<>(actualList); 
        Collections.sort(expectedList, Collections.reverseOrder()); 
        Assert.assertEquals(expectedList, productPage.getAllProductNames(), "Not sorted as expected");
        
    }

    @Test(groups={"Regression"})
    public void verifySortingAscendingPrices() 
    {
        wait.until(ExpectedConditions.visibilityOf(productPage.Image));
        List<String> actualPrices = productPage.getAllProductPrices();
        List<Double> actualPriceList= actualPrices.stream().map(s-> Double.parseDouble(s.replace("$",""))).collect(Collectors.toList());
        productPage.selectSortOption("Price (low to high)");
        BaseTest.waitForNetworkIdle(getDriver());
        List<Double> expectedList = new ArrayList<>(actualPriceList); 
        Collections.sort(expectedList); 
        List<String> actualPricesAfter = productPage.getAllProductPrices();
        List<Double> actualPriceListAfter= actualPricesAfter.stream().map(s->Double.parseDouble(s.replace("$",""))).collect(Collectors.toList());
        Assert.assertEquals(expectedList, actualPriceListAfter, "Not sorted as expected");
        
    }

    @Test(groups={"Regression"})
    public void verifySortingDescendingPrices() 
    {
        List<String> priceStrings = productPage.getAllProductPrices();
        List<Double> actualPrices = priceStrings.stream()
        .map(s -> Double.parseDouble(s.replace("$", "")))
        .collect(Collectors.toList());
       
        
        productPage.selectSortOption("Price (high to low)");
        BaseTest.waitForNetworkIdle(getDriver());
        List<Double> expectedPrices = new ArrayList<>(actualPrices);
        Collections.sort(expectedPrices, Collections.reverseOrder()); 
        List<String> priceStringsAfter = productPage.getAllProductPrices();
        List<Double> actualPricesAfter = priceStringsAfter.stream()
        .map(s -> Double.parseDouble(s.replace("$", "")))
        .collect(Collectors.toList());
        Assert.assertEquals(expectedPrices, actualPricesAfter, "Not sorted as expected");
        
    }

    @Test(dataProvider = "excelDataforSorting", groups = {"regression"})
    public void verifyPerformanceSorting(String option, String cssSelector, String type, String order) 
    {
        ProductPage productPage = new ProductPage(getDriver());
        productPage.selectSortOption(option);

        List<String> actualData = productPage.getAttributesViaJS(cssSelector);

        if (type.equalsIgnoreCase("numeric")) 
        {
            List<Double> actualPrices = actualData.stream()
                                                  .map(Double::parseDouble)
                                                  .collect(Collectors.toList());
            
            List<Double> expectedPrices = new ArrayList<>(actualPrices);
            Collections.sort(expectedPrices);
            if (order.equalsIgnoreCase("desc")) 
            {
                Collections.reverse(expectedPrices);
            }
            
            Assert.assertEquals(actualPrices, expectedPrices, "Price sorting failed for: " + option);
        } 
        else 
        {
            List<String> expectedNames = new ArrayList<>(actualData);
            Collections.sort(expectedNames);

            if (order.equalsIgnoreCase("desc")) 
            {
                Collections.reverse(expectedNames);
            }
            
            Assert.assertEquals(actualData, expectedNames, "Name sorting failed for: " + option);
        }
    }

    @DataProvider(name = "excelDataforSorting", parallel = true)
    public Object[][] getDataFromExcel() 
    {
        return DDTFileHandling.getTestData("SortingData");
    }
}
