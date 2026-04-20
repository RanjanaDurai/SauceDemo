package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.ProductPage;

import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import com.saucedemo.utils.DDTFileHandling;
import java.util.*;

public class ProductPageTests extends BaseTest
{
    ProductPage productPage = new ProductPage(getDriver());
    WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(10));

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
        Assert.assertFalse(productPage.isMenuOpen());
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
        List<String> actualList = productPage.getAllProductNames();
        productPage.selectSortOption("Price (low to high)");
        List<String> expectedList = new ArrayList<>(actualList); 
        Collections.sort(expectedList, Collections.reverseOrder()); 
        Assert.assertEquals(expectedList, productPage.getAllProductNames(), "Not sorted as expected");
        
    }

    @Test(groups={"Regression"})
    public void verifySortingDescendingPrices() 
    {
        wait.until(ExpectedConditions.visibilityOf(productPage.Image));
        List<String> actualList = productPage.getAllProductNames();
        productPage.selectSortOption("Price (high to low)");
        List<String> expectedList = new ArrayList<>(actualList); 
        Collections.sort(expectedList, Collections.reverseOrder()); 
        Assert.assertEquals(expectedList, productPage.getAllProductNames(), "Not sorted as expected");
        
    }


}
