package com.resumechat.controller;

import com.resumechat.agent.ChatAgent;
import com.resumechat.model.dto.ChatRequest;
import com.resumechat.model.dto.ChatResponse;
import com.resumechat.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chat API", description = "简历对话搜索API")
public class ChatController {

    private final ChatService chatService;
    private final ChatAgent chatAgent;

    @PostMapping("/message")
    @Operation(summary = "发送聊天消息", description = "处理用户的自然语言查询并返回智能响应")
    public ResponseEntity<ChatResponse> sendMessage(
            @RequestHeader(value = "X-Session-Id", required = false)
            @Parameter(description = "会话ID，如果不提供将自动生成") String sessionId,
            @Valid @RequestBody ChatRequest request) {

        try {
            // 生成或验证会话ID
            if (sessionId == null || sessionId.isBlank()) {
                sessionId = chatAgent.generateSessionId();
                log.info("Generated new session ID: {}", sessionId);
            }

            // 处理消息
            ChatResponse response = chatService.processMessage(sessionId, request.getMessage());

            // 设置会话ID
            response.setSessionId(sessionId);

            log.debug("Processed message for session {}: {}", sessionId, request.getMessage());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing chat message", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ChatResponse.builder()
                            .sessionId(sessionId)
                            .message("处理消息时出现错误: " + e.getMessage())
                            .build());
        }
    }

    @PostMapping("/search")
    @Operation(summary = "高级简历搜索", description = "基于自然语言的高级简历搜索")
    public ResponseEntity<ChatResponse> searchResumes(
            @RequestHeader("X-Session-Id")
            @Parameter(description = "会话ID", required = true) String sessionId,
            @Valid @RequestBody ChatRequest request) {

        try {
            ChatResponse response = chatService.searchResumes(sessionId, request.getMessage());
            response.setSessionId(sessionId);

            log.debug("Processed search for session {}: {}", sessionId, request.getMessage());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing resume search", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ChatResponse.builder()
                            .sessionId(sessionId)
                            .message("处理搜索时出现错误: " + e.getMessage())
                            .build());
        }
    }

    @PostMapping("/session")
    @Operation(summary = "创建新会话", description = "创建一个新的聊天会话并返回会话ID")
    public ResponseEntity<ChatResponse> createSession() {
        try {
            String sessionId = chatAgent.generateSessionId();

            ChatResponse response = ChatResponse.builder()
                    .sessionId(sessionId)
                    .message("会话已创建。我是您的简历搜索助手，请问您需要找什么样的候选人？")
                    .build();

            log.info("Created new session: {}", sessionId);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error creating session", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ChatResponse.builder()
                            .message("创建会话时出现错误: " + e.getMessage())
                            .build());
        }
    }

    @DeleteMapping("/session/{sessionId}")
    @Operation(summary = "结束会话", description = "结束指定的聊天会话")
    public ResponseEntity<Void> endSession(
            @PathVariable
            @Parameter(description = "要结束的会话ID", required = true) String sessionId) {

        try {
            // 这里可以添加会话清理逻辑
            log.info("Ending session: {}", sessionId);
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            log.error("Error ending session {}", sessionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Resume Chat Agent is running");
    }
}