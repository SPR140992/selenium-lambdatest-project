import org.openqa.selenium.*;
import org.openqa.selenium.remote.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.net.URL;
import java.time.Duration;
import java.util.HashMap;

public class InputFormTest {

    WebDriver driver;
    WebDriverWait wait;
    JavascriptExecutor js;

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

        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        js = (JavascriptExecutor) driver;

        driver.get("https://www.lambdatest.com/selenium-playground/");
    }

    @Test
    public void formTest() {

        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Input Form Submit"))).click();

        WebElement name = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Name']")
        ));

        js.executeScript("arguments[0].scrollIntoView(true);", name);

        driver.findElement(By.xpath("//button[text()='Submit']")).click();

        String msg = name.getAttribute("validationMessage");
        Assert.assertTrue(msg.toLowerCase().contains("fill"));

        type(By.xpath("//input[@placeholder='Name']"), "Test User");
        type(By.xpath("//input[@placeholder='Email']"), "test@test.com");

        new Select(driver.findElement(By.name("country")))
                .selectByVisibleText("United States");

        driver.findElement(By.xpath("//button[text()='Submit']")).click();

        WebElement success = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.className("success-msg")
        ));

        Assert.assertTrue(success.getText().contains("Thanks for contacting us"));
    }

    private void type(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        try {
            js.executeScript("arguments[0].scrollIntoView(true);", el);
            el.sendKeys(value);
        } catch (Exception e) {
            js.executeScript("arguments[0].value='" + value + "';", el);
        }
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }
}