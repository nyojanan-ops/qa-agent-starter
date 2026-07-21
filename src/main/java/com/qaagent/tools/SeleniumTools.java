package com.qaagent.tools;

import dev.langchain4j.agent.tool.Tool;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Gives the agent eyes and hands on the browser: it can navigate, read the
 * page, enumerate interactive elements with locator hints, and click things.
 * All methods are annotated with @Tool so LangChain4j exposes them to the LLM
 * as callable functions - the model decides when to call these, you don't
 * call them yourself.
 */
public class SeleniumTools {

    private final WebDriver driver;

    public SeleniumTools(WebDriver driver) {
        this.driver = driver;
    }

    @Tool("Navigate the browser to the given URL and return the resulting page title")
    public String navigateTo(String url) {
        driver.get(url);
        return "Navigated to " + url + ". Page title: " + driver.getTitle();
    }

    @Tool("Get the current page's URL")
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    @Tool("Get the current page's HTML source (truncated to 8000 chars to control token usage)")
    public String getPageSource() {
        String source = driver.getPageSource();
        return source.length() > 8000 ? source.substring(0, 8000) + "\n...[truncated]" : source;
    }

    @Tool("List visible interactive elements (buttons, inputs, links, selects, textareas) on the " +
          "current page, each with its tag, text, and the most stable locator available " +
          "(id, data-testid, or name). Use this before deciding what test scenarios to write.")
    public String listInteractiveElements() {
        List<WebElement> elements = new ArrayList<>();
        elements.addAll(driver.findElements(By.tagName("button")));
        elements.addAll(driver.findElements(By.tagName("input")));
        elements.addAll(driver.findElements(By.tagName("a")));
        elements.addAll(driver.findElements(By.tagName("select")));
        elements.addAll(driver.findElements(By.tagName("textarea")));

        StringBuilder sb = new StringBuilder();
        for (WebElement el : elements) {
            try {
                if (!el.isDisplayed()) continue;

                String tag = el.getTagName();
                String id = el.getAttribute("id");
                String testId = el.getAttribute("data-testid");
                String name = el.getAttribute("name");
                String type = el.getAttribute("type");
                String text = el.getText();

                String locator = (id != null && !id.isEmpty()) ? "id=\"" + id + "\""
                        : (testId != null && !testId.isEmpty()) ? "data-testid=\"" + testId + "\""
                        : (name != null && !name.isEmpty()) ? "name=\"" + name + "\""
                        : "NO_STABLE_LOCATOR (avoid this element or use index cautiously)";

                sb.append("<").append(tag).append(">")
                  .append(type != null && !type.isEmpty() ? " type=" + type : "")
                  .append(" text=\"").append(text).append("\"")
                  .append(" locator=").append(locator)
                  .append("\n");
            } catch (StaleElementReferenceException ignored) {
                // element left the DOM between listing and reading; skip it
            }
        }
        return sb.length() == 0 ? "No visible interactive elements found." : sb.toString();
    }

    @Tool("Click an element identified by its id attribute")
    public String clickById(String id) {
        driver.findElement(By.id(id)).click();
        return "Clicked element with id=" + id;
    }

    @Tool("Type text into an input field identified by its id attribute")
    public String typeIntoField(String id, String text) {
        WebElement el = driver.findElement(By.id(id));
        el.clear();
        el.sendKeys(text);
        return "Typed into id=" + id;
    }
}
