package com.hero.inventoryagent.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

public record LoggingToolCallback(ToolCallback delegate) implements ToolCallback {

    private static final Logger log = LoggerFactory.getLogger(LoggingToolCallback.class);

    @Override
    public ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }

    @Override
    public ToolMetadata getToolMetadata() {
        return delegate.getToolMetadata();
    }

    @Override
    public String call(String toolInput) {
        return logged(toolInput, () -> delegate.call(toolInput));
    }

    @Override
    public String call(String toolInput, ToolContext toolContext) {
        return logged(toolInput, () -> delegate.call(toolInput, toolContext));
    }

    private String logged(String input, java.util.function.Supplier<String> call) {
        String name = delegate.getToolDefinition().name();
        try {
            String result = call.get();
            log.info("MCP tool {}({}) -> {} chars", name, input, result == null ? 0 : result.length());
            return result;
        } catch (RuntimeException e) {
            log.warn("MCP tool {}({}) -> FAILED: {}", name, input, e.getMessage());
            throw e;
        }
    }
}