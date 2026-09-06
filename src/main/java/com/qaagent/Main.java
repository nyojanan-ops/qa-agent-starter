package com.qaagent;

import com.qaagent.agent.TestGenerationAgent;
import com.qaagent.tools.BuildTools;
import com.qaagent.tools.FileTools;
import com.qaagent.tools.SeleniumTools;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Entry point. Run with:
 *   mvn compile exec:java -Dexec.mainClass="com.qaagent.Main" -Dexec.args="http://localhost:3000/login"
 *
 * Required env var: OPENAI_API_KEY
 */
public class Main {

    public static void main(String[] args) {
        String startUrl = args.length > 0 ? args[0] : "http://localhost:3000/login";

        String projectRoot = System.getProperty("user.dir");
        String testSourceDir = projectRoot + "/src/test/java/com/qaagent/generated";
        String coverageFile = projectRoot + "/agent-memory/covered-scenarios.json";

        String apiKey = System.getenv("OPENAI_API_KEY");
        boolean useOllama = apiKey == null || apiKey.isBlank();

        // Automatically downloads/matches the correct chromedriver for the
        // installed Chrome version - no manual driver management needed.
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        // options.addArguments("--headless=new"); // uncomment to run headless
        WebDriver driver = new ChromeDriver(options);

        try {
            ChatModel model;
            if (useOllama) {
                String ollamaBaseUrl = System.getenv("OLLAMA_BASE_URL");
                if (ollamaBaseUrl == null || ollamaBaseUrl.isBlank()) {
                    ollamaBaseUrl = "http://localhost:11434";
                }
                String ollamaModel = System.getenv("OLLAMA_MODEL");
                if (ollamaModel == null || ollamaModel.isBlank()) {
                    ollamaModel = "llama3.1";
                }
                System.out.println("No OPENAI_API_KEY set - using local Ollama model '" + ollamaModel + "' at " + ollamaBaseUrl);
                model = OllamaChatModel.builder()
                        .baseUrl(ollamaBaseUrl)
                        .modelName(ollamaModel)
                        .temperature(0.2)
                        .timeout(Duration.ofSeconds(90))
                        .maxRetries(3)
                        .build();
            } else {
                String apiBase = System.getenv("OPENAI_API_BASE");
                String modelName = System.getenv("OPENAI_MODEL");
                if (modelName == null || modelName.isBlank()) {
                    modelName = "gpt-4.1-mini";
                }
                OpenAiChatModel.OpenAiChatModelBuilder modelBuilder = OpenAiChatModel.builder()
                        .apiKey(apiKey)
                        .modelName(modelName)
                        .temperature(0.2)
                        .timeout(Duration.ofSeconds(90))
                        .maxRetries(3);
                if (apiBase != null && !apiBase.isBlank()) {
                    modelBuilder.baseUrl(apiBase);
                }
                System.out.println("Using OpenAI-compatible model '" + modelName + "' at " + (apiBase != null && !apiBase.isBlank() ? apiBase : "api.openai.com"));
                model = modelBuilder.build();
            }

            TestGenerationAgent agent = AiServices.builder(TestGenerationAgent.class)
                    .chatModel(model)
                    .tools(
                            new SeleniumTools(driver),
                            new FileTools(testSourceDir, coverageFile),
                            new BuildTools(projectRoot)
                    )
                    .build();

            System.out.println("Agent starting on: " + startUrl);
            String summary = agent.generateTests(startUrl);

            System.out.println("\n=== AGENT RUN SUMMARY ===");
            System.out.println(summary);

        } finally {
            driver.quit();
        }
    }
}
