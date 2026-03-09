package com.resumechat.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    @NotBlank(message = "消息内容不能为空")
    private String message;

    private String context; // 可选上下文信息

    private Boolean includeSearchResults = true; // 是否包含搜索结果

    private Integer maxResults = 5; // 最大返回结果数
}