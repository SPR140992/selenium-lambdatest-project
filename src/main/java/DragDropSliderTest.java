import org.openqa.selenium.*;
import org.openqa.selenium.remote.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.net.URL;
import java.time.Duration;
import java.util.HashMap;

public class DragDropSliderTest {

    WebDriver driver;
    WebDriverWait wait;

    @Parameters({"browser", "version", "platform"})
    @BeforeClass
    public void setUp(String browser, String version, String platform) throws Exception {

        String username = "YOUR_USERNAME";
        String accessKey = "YOUR_ACCESS_KEY";

        DesiredCapabilities caps = new DesiredCapabilities();
        caps.setCapability("browserName", browser);
        caps.setCapability("browserVersion", version);

        HashMap<String, Object> ltOptions = new HashMap<>();
        ltOptions.put("platformName", platform);

        caps.setCapability("LT:Options", ltOptions);

        driver = new RemoteWebDriver(
                new URL("https://" + username + ":" + accessKey + "@hub.lambdatest.com/wd/hub"),
                caps
        );

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get("https://www.lambdatest.com/selenium-playground/");
    }

    @Test
    public void sliderTest() {

        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Drag & Drop Sliders"))).click();

        WebElement slider = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#slider3 input")
        ));

        JavascriptExecutor js = (JavascriptExecutor) driver;

        js.executeScript("arguments[0].value=95;", slider);
        js.executeScript("arguments[0].dispatchEvent(new Event('input'));", slider);

        String value = driver.findElement(By.id("rangeSuccess")).getText();

        Assert.assertEquals(value, "95");
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }
}