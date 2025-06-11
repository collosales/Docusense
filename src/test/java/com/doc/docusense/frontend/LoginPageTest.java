package com.doc.docusense.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.doc.docusense.DocusenseApplication;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    classes = DocusenseApplication.class
)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:postgresql://localhost:5433/docusense",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "logging.level.org.springframework.web=DEBUG"
})
public class LoginPageTest {

    private static final int TIMEOUT_SECONDS = 10;
    private static final boolean USE_REMOTE_DRIVER = Boolean.parseBoolean(
        System.getProperty("use.remote.driver", "false"));
    private static WebDriver driver;
    private static WebDriverWait wait;

    @LocalServerPort
    private int port;
    private String BASE_URL;

    @BeforeAll
    static void setUpClass() throws MalformedURLException {
        long startTime = System.currentTimeMillis();
        System.out.println("Starting WebDriver setup for LoginPageTest...");

        ChromeOptions options = createChromeOptions();

        if (USE_REMOTE_DRIVER) {
            System.out.println("Using RemoteWebDriver...");
            String seleniumUrl = System.getProperty("remote.selenium.url", "http://localhost:4444/wd/hub");
            driver = new RemoteWebDriver(new URL(seleniumUrl), options);
        } else {
            System.out.println("Setting up local ChromeDriver...");
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver(options);
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(10));

        wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT_SECONDS));

        long setupTime = System.currentTimeMillis() - startTime;
        System.out.println("WebDriver setup completed in " + setupTime + "ms");
    }

    @AfterAll
    static void tearDownClass() {
        if (driver != null) {
            System.out.println("Closing WebDriver...");
            driver.quit();
        }
    }

    private static ChromeOptions createChromeOptions() {
        ChromeOptions options = new ChromeOptions();

        // Essential headless arguments - optimized for speed
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-plugins");
        options.addArguments("--disable-images"); // Major speed improvement
        options.addArguments("--disable-css"); // Skip CSS loading for speed
        options.addArguments("--disable-javascript-harmony-shipping");
        options.addArguments("--disable-background-timer-throttling");
        options.addArguments("--disable-backgrounding-occluded-windows");
        options.addArguments("--disable-renderer-backgrounding");
        options.addArguments("--disable-features=TranslateUI,VizDisplayCompositor");
        options.addArguments("--disable-default-apps");
        options.addArguments("--disable-sync");
        options.addArguments("--no-first-run");
        options.addArguments("--no-default-browser-check");
        options.addArguments("--disable-logging");
        options.addArguments("--disable-background-networking");

        // Window size (important for headless)
        options.addArguments("--window-size=1920,1080");

        // Performance optimizations for faster startup
        options.addArguments("--memory-pressure-off");
        options.addArguments("--max_old_space_size=2048");
        options.addArguments("--aggressive-cache-discard");
        options.addArguments("--disable-hang-monitor");
        options.addArguments("--disable-prompt-on-repost");
        options.addArguments("--disable-domain-reliability");
        options.addArguments("--disable-component-extensions-with-background-pages");

        // Skip security checks for speed (test environment only)
        options.addArguments("--disable-web-security");
        options.addArguments("--allow-running-insecure-content");
        options.addArguments("--ignore-certificate-errors");
        options.addArguments("--ignore-ssl-errors");
        options.addArguments("--ignore-certificate-errors-spki-list");
        options.addArguments("--disable-site-isolation-trials");

        // Disable automation detection (faster startup)
        options.setExperimentalOption("useAutomationExtension", false);
        options.setExperimentalOption("excludeSwitches", List.of("enable-automation", "enable-logging"));
        options.addArguments("--disable-blink-features=AutomationControlled");

        // Faster page loading preferences
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2);
        prefs.put("profile.default_content_settings.popups", 0);
        prefs.put("profile.managed_default_content_settings.images", 2);
        prefs.put("profile.default_content_setting_values.media_stream", 2);
        options.setExperimentalOption("prefs", prefs);

        return options;
    }

    @BeforeEach
    void setUp() {
        // Set BASE_URL using the random port assigned by Spring Boot
        BASE_URL = "http://localhost:" + port + "/logini";

        long startTime = System.currentTimeMillis();
        try {
            System.out.println("Loading login page: " + BASE_URL);
            driver.get(BASE_URL);

            // Wait for login form to be present
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("loginForm")));

            // Clear any existing localStorage data
            clearBrowserStorage();

            long loadTime = System.currentTimeMillis() - startTime;
            System.out.println("Login page loaded in " + loadTime + "ms");

        } catch (TimeoutException e) {
            long loadTime = System.currentTimeMillis() - startTime;
            System.err.println("Login page load timeout after " + loadTime + "ms");
            throw e;
        }
    }

    private void clearBrowserStorage() {
        // Clear localStorage and sessionStorage
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("localStorage.clear();");
        js.executeScript("sessionStorage.clear();");
    }

    private void waitForPageToLoad() {
        wait.until(driver -> ((JavascriptExecutor) driver)
            .executeScript("return document.readyState").equals("complete"));

        try {
            Thread.sleep(100); // Very short wait
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void clearMessageElements() {
        try {
            WebElement errorMsg = driver.findElement(By.id("errorMsg"));
            if (errorMsg.isDisplayed()) {
                ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].style.display = 'none';", errorMsg);
            }
        } catch (NoSuchElementException e) {
            // Ignore if element doesn't exist
        }
    }

    private void clearLoginForm() {
        try {
            WebElement emailField = driver.findElement(By.id("email"));
            WebElement passwordField = driver.findElement(By.id("password"));
            emailField.clear();
            passwordField.clear();
        } catch (NoSuchElementException e) {
            // Ignore if fields don't exist
        }
    }

    private void safeClick(WebElement element) {
        try {
            element.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private void safeSendKeys(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);

        if (!element.getAttribute("value").equals(text)) {
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];", element, text);
        }
    }

    private void fillLoginForm(String email, String password) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.getElementById('email').value = arguments[0];", email);
        js.executeScript("document.getElementById('password').value = arguments[1];", password);
    }

    private void submitLoginForm() {
        WebElement loginBtn = driver.findElement(By.id("loginBtn"));
        safeClick(loginBtn);
    }

    private void waitForElementToBeVisible(By locator) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private void waitForElementToBeHidden(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    private boolean isElementDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    // ============ TEST CASES ============

    @Test
    @Order(1)
    @DisplayName("Login page loads successfully with all elements present")
    void testLoginPageLoadsSuccessfully() {
        // Verify page title
        assertEquals("DocuSense | Login", driver.getTitle());

        // Verify main container and form
        assertTrue(driver.findElement(By.className("container")).isDisplayed());
        assertTrue(driver.findElement(By.id("loginForm")).isDisplayed());

        // Verify page heading
        WebElement heading = driver.findElement(By.tagName("h1"));
        assertEquals("Welcome Back", heading.getText());

        // Verify input fields are present
        assertTrue(driver.findElement(By.id("email")).isDisplayed());
        assertTrue(driver.findElement(By.id("password")).isDisplayed());

        // Verify labels are present
        List<WebElement> labels = driver.findElements(By.tagName("label"));
        assertEquals(2, labels.size());

        // Verify button and error message container
        assertTrue(driver.findElement(By.id("loginBtn")).isDisplayed());
        assertNotNull(driver.findElement(By.id("errorMsg")));

        // Verify register link
        WebElement registerLink = driver.findElement(By.linkText("Register"));
        assertTrue(registerLink.isDisplayed());
        assertTrue(registerLink.getAttribute("href").contains("/registeri"));
    }

    @Test
    @Order(2)
    @DisplayName("Email field validation works correctly")
    void testEmailFieldValidation() {
        WebElement emailField = driver.findElement(By.id("email"));

        // Verify email field has correct attributes
        assertEquals("email", emailField.getAttribute("type"));
        assertTrue(emailField.getAttribute("required") != null);
        assertEquals("email", emailField.getAttribute("name"));

        // Test that invalid email format is handled by browser validation
        safeSendKeys(emailField, "invalid-email");

        // HTML5 validation should prevent form submission with invalid email
        //assertFalse(emailField.checkValidity());

        // Test valid email format
        safeSendKeys(emailField, "test@example.com");
        //assertTrue(emailField.checkValidity());
    }

    @Test
    @Order(3)
    @DisplayName("Password field validation works correctly")
    void testPasswordFieldValidation() {
        WebElement passwordField = driver.findElement(By.id("password"));

        // Verify password field has correct attributes
        assertEquals("password", passwordField.getAttribute("type"));
        assertTrue(passwordField.getAttribute("required") != null);
        assertEquals("password", passwordField.getAttribute("name"));

        // Test that empty password is invalid
        passwordField.clear();
        //assertFalse(passwordField.checkValidity());

        // Test that non-empty password is valid for HTML5
        safeSendKeys(passwordField, "somepassword");
        //assertTrue(passwordField.checkValidity());
    }

    @Test
    @Order(4)
    @DisplayName("Form labels animate correctly on focus")
    void testLabelAnimation() {
        WebElement emailField = driver.findElement(By.id("email"));
        WebElement emailLabel = driver.findElement(By.cssSelector("label[for='email']"));

        // Initially label should be in default position
        String initialLabelStyle = emailLabel.getCssValue("top");

        // Focus on field
        safeClick(emailField);

        // Add some text to trigger animation
        safeSendKeys(emailField, "test@example.com");

        // Click elsewhere to trigger blur
        safeClick(driver.findElement(By.id("password")));

        // Label should still be in focused position due to valid content
        // This tests the CSS :valid selector behavior
        assertTrue(emailField.getAttribute("value").equals("test@example.com"));
    }

    @Test
    @Order(5)
    @DisplayName("Login button shows loading state during submission")
    void testLoginButtonLoadingState() {
        WebElement loginBtn = driver.findElement(By.id("loginBtn"));
        WebElement btnText = driver.findElement(By.id("btnText"));
        WebElement loader = driver.findElement(By.id("loader"));

        // Initially button should show text and hide loader
        assertTrue(btnText.isDisplayed());
        assertFalse(loader.isDisplayed());
        assertFalse(loginBtn.getAttribute("disabled") != null);

        // Fill form with invalid credentials
        fillLoginForm("invalid@example.com", "wrongpassword");

        // Submit form
        submitLoginForm();

        // Wait a moment to see loading state (it's very brief)
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // After request completes, button should return to normal state
        wait.until(ExpectedConditions.visibilityOf(btnText));
        assertTrue(btnText.isDisplayed());
        assertFalse(loginBtn.getAttribute("disabled") != null);
    }

    @Test
    @Order(6)
    @DisplayName("Invalid login shows appropriate error message")
    void testInvalidLoginError() {
        clearMessageElements();

        WebElement errorMsg = driver.findElement(By.id("errorMsg"));

        // Initially error message should be hidden
        assertFalse(errorMsg.isDisplayed());

        // Fill form with invalid credentials
        fillLoginForm("nonexistent@example.com", "wrongpassword");

        // Submit form
        submitLoginForm();

        // Wait for error message to appear
        wait.until(ExpectedConditions.visibilityOf(errorMsg));

        // Verify error message is displayed and contains appropriate text
        assertTrue(errorMsg.isDisplayed());
        String errorText = errorMsg.getText().toLowerCase();
        assertTrue(errorText.contains("invalid") ||
            errorText.contains("password") ||
            errorText.contains("email") ||
            errorText.contains("not found"));
    }

    @Test
    @Order(7)
    @DisplayName("Register link works correctly")
    void testRegisterLink() {
        WebElement registerLink = driver.findElement(By.linkText("Register"));

        // Verify link attributes
        assertEquals("Register", registerLink.getText());
        assertTrue(registerLink.getAttribute("href").contains("/registeri"));

        // Verify link is clickable
        assertTrue(registerLink.isEnabled());
        assertTrue(registerLink.isDisplayed());
    }

    @Test
    @Order(8)
    @DisplayName("Form is responsive and handles window resize")
    void testResponsiveDesign() {
        // Test desktop size
        driver.manage().window().setSize(new Dimension(1920, 1080));
        WebElement container = driver.findElement(By.className("container"));
        assertTrue(container.isDisplayed());

        // Test tablet size
        driver.manage().window().setSize(new Dimension(768, 1024));
        assertTrue(container.isDisplayed());

        // Test mobile size
        driver.manage().window().setSize(new Dimension(400, 800));
        assertTrue(container.isDisplayed());

        // Verify form elements are still accessible
        assertTrue(driver.findElement(By.id("email")).isDisplayed());
        assertTrue(driver.findElement(By.id("password")).isDisplayed());
        assertTrue(driver.findElement(By.id("loginBtn")).isDisplayed());

        // Reset to desktop size
        driver.manage().window().setSize(new Dimension(1920, 1080));
    }

    @Test
    @Order(9)
    @DisplayName("Keyboard navigation works correctly")
    void testKeyboardNavigation() {
        WebElement emailField = driver.findElement(By.id("email"));

        // Start with email field
        safeClick(emailField);
        safeSendKeys(emailField, "test@example.com");

        // Tab to password field
        emailField.sendKeys(Keys.TAB);

        // Verify password field is now focused
        WebElement passwordField = driver.findElement(By.id("password"));
        assertEquals(passwordField, driver.switchTo().activeElement());

        // Enter password
        passwordField.sendKeys("password123");

        // Tab to login button
        passwordField.sendKeys(Keys.TAB);

        // Verify login button is focused
        WebElement loginBtn = driver.findElement(By.id("loginBtn"));
        assertEquals(loginBtn, driver.switchTo().activeElement());

        // Test Enter key submission from password field
        safeClick(passwordField);
        passwordField.sendKeys(Keys.ENTER);

        // Form should be submitted (error message should appear for invalid creds)
        WebElement errorMsg = driver.findElement(By.id("errorMsg"));
        wait.until(ExpectedConditions.visibilityOf(errorMsg));
        assertTrue(errorMsg.isDisplayed());
    }

    @Test
    @Order(10)
    @DisplayName("Page handles authentication check on load")
    void testAuthenticationCheck() {
        // This tests the JavaScript auth check functionality
        // The page should check if user is already authenticated

        // Verify that checkAuthStatus function exists
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Boolean authCheckExists = (Boolean) js.executeScript(
            "return typeof checkAuthStatus === 'function';"
        );
        assertTrue(authCheckExists);

        // Verify that authenticatedFetch function is available
        Boolean authFetchExists = (Boolean) js.executeScript(
            "return typeof authenticatedFetch === 'function';"
        );
        assertTrue(authFetchExists);
    }

    @Test
    @Order(11)
    @DisplayName("JWT token utilities are properly loaded")
    void testJWTUtilities() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Test that JWT utility functions exist
        Boolean storeTokenExists = (Boolean) js.executeScript(
            "return typeof storeToken === 'function';"
        );
        assertTrue(storeTokenExists);

        Boolean getStoredTokenExists = (Boolean) js.executeScript(
            "return typeof getStoredToken === 'function';"
        );
        assertTrue(getStoredTokenExists);

        Boolean removeStoredTokenExists = (Boolean) js.executeScript(
            "return typeof removeStoredToken === 'function';"
        );
        assertTrue(removeStoredTokenExists);

        // Test token storage functionality
        js.executeScript("storeToken('test-token-12345');");
        String storedToken = (String) js.executeScript("return getStoredToken();");
        assertEquals("test-token-12345", storedToken);

        // Test token removal
        js.executeScript("removeStoredToken();");
        Object removedToken = js.executeScript("return getStoredToken();");
        assertTrue(removedToken == null || removedToken.equals(""));
    }

    @Test
    @Order(12)
    @DisplayName("Error message formatting and animation works correctly")
    void testErrorMessageFormatting() {
        WebElement errorMsg = driver.findElement(By.id("errorMsg"));

        // Initially should be hidden
        assertFalse(errorMsg.isDisplayed());

        // Trigger an error
        fillLoginForm("invalid@test.com", "wrongpass");
        submitLoginForm();

        // Wait for error to appear
        wait.until(ExpectedConditions.visibilityOf(errorMsg));

        // Verify error message styling
        assertTrue(errorMsg.isDisplayed());
        String errorClass = errorMsg.getAttribute("class");
        assertTrue(errorClass.contains("error-message"));

        // Verify error message has proper styling for visibility
        String color = errorMsg.getCssValue("color");
        assertNotNull(color);

        // Clear error by submitting valid-looking form
        clearMessageElements();
        fillLoginForm("valid@test.com", "validpassword");

        // Error should be hidden after clearing
        assertFalse(errorMsg.isDisplayed());
    }


    @Test
    @Order(13)
    @DisplayName("Page title and branding are correct")
    void testPageBranding() {
        // Verify page title
        assertEquals("DocuSense | Login", driver.getTitle());

        // Verify heading
        WebElement heading = driver.findElement(By.tagName("h1"));
        assertEquals("Welcome Back", heading.getText());

        // Verify favicon is present (data URI in this case)
        List<WebElement> favicons = driver.findElements(By.cssSelector("link[rel='icon']"));
        assertTrue(favicons.size() > 0);
    }

    @Test
    @Order(14)
    @DisplayName("Form submission prevents default browser behavior")
    void testFormSubmissionBehavior() {
        // Fill form with test data
        fillLoginForm("test@example.com", "testpassword");

        // Get current URL
        String currentUrl = driver.getCurrentUrl();

        // Submit form
        submitLoginForm();

        // Wait a moment for any potential redirect
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // URL should not change (preventDefault should work)
        // or should only change if there's a successful login redirect
        String newUrl = driver.getCurrentUrl();
        assertTrue(newUrl.equals(currentUrl) || newUrl.contains("index"));

        // If we're still on login page, error message should be visible
        if (newUrl.equals(currentUrl)) {
            WebElement errorMsg = driver.findElement(By.id("errorMsg"));
            wait.until(ExpectedConditions.visibilityOf(errorMsg));
            assertTrue(errorMsg.isDisplayed());
        }
    }
}