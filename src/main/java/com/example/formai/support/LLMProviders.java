package com.example.formai.support;

import com.vaadin.flow.component.ai.provider.LLMProvider;
import com.vaadin.flow.component.ai.provider.LangChain4JLLMProvider;

import dev.langchain4j.model.openai.OpenAiStreamingChatModel;

/**
 * Builds the {@link LLMProvider} the views use. Kept out of the views so the DX
 * test stays focused on the form AI API, not on LLM setup.
 *
 * <p>
 * Uses OpenAI through LangChain4j and reads the API key from the
 * {@code OPENAI_API_KEY} environment variable. Swap the model here to test with
 * a different provider. Streaming requires server push, which is enabled in
 * {@link AppShell}.
 */
public final class LLMProviders {

    private LLMProviders() {
    }

    public static LLMProvider openAi() {
        var model = OpenAiStreamingChatModel.builder()
                .apiKey(System.getenv("OPENAI_API_KEY")).modelName("gpt-5.4-mini")
                .build();
        return new LangChain4JLLMProvider(model);
    }

    /**
     * System prompt for the expense assistant. Domain context only — the
     * form-fill workflow itself is delivered by the controller's
     * {@code get_form_instructions} tool, so it does not need to be repeated
     * here.
     */
    public static String systemPrompt() {
        return """
                You are an assistant that fills in an employee expense report \
                from what the user types or from receipts they attach. Extract \
                the vendor, amount, currency, date, category, project, tags and \
                a short note. Ask for nothing the user did not provide — leave \
                unknown fields empty.
                """;
    }
}
