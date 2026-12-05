package com.hero.inventoryagent.config;

import com.hero.inventoryagent.tools.InventoryActionTools;
import com.hero.inventoryagent.tools.InventoryQueryTools;
import com.hero.inventoryagent.tools.LoggingToolCallback;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.mcp.McpToolFilter;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Configuration
public class AgentConfig {

    // 1. Memoria de conversación (1.4)
    @Bean
    ChatMemory chatMemory(ChatMemoryRepository repository, AgentProperties props) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(props.memoryMaxMessages())
                .build();
    }

    // 2. Filtro MCP: solo herramientas de lectura (2.5)
    @Bean
    McpToolFilter readOnlyFilesystemTools() {
        Set<String> allowed = Set.of("list_allowed_directories", "list_directory", "read_text_file");
        return (connectionInfo, tool) -> allowed.contains(tool.name());
    }

    // 3. Cliente del chat: prompt + memoria + herramientas propias y MCP
    @Bean
    ChatClient agentChatClient(ChatClient.Builder builder,
                               ChatMemory chatMemory,
                               AgentProperties props,
                               InventoryQueryTools inventoryQueryTools,
                               InventoryActionTools inventoryActionTools,
                               ToolCallbackProvider mcpTools,
                               @Value("classpath:prompts/system-inventory-agent.st") Resource systemPrompt) {

        // Envuelve cada herramienta MCP con el decorador que escribe en el log
        List<ToolCallback> loggedMcpTools = Arrays.stream(mcpTools.getToolCallbacks())
                .map(LoggingToolCallback::new)
                .map(ToolCallback.class::cast)
                .toList();

        return builder
                .defaultSystem(s -> s.text(systemPrompt).param("company_name", props.companyName()))
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(inventoryQueryTools, inventoryActionTools, loggedMcpTools)
                .build();
    }

    // 4. Cliente de extracción: sin memoria ni herramientas (1.6)
    @Bean
    ChatClient extractionChatClient(ChatClient.Builder builder,
                                    AgentProperties props,
                                    @Value("classpath:prompts/system-movement-extractor.st") Resource systemPrompt) {
        return builder
                .defaultSystem(s -> s.text(systemPrompt).param("company_name", props.companyName()))
                .build();
    }
}