package com.kmp.cargonaut.Message;

import com.kmp.cargonaut.User.UserMessageDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Represents a private message between two users.")
public record MessageDTO(

        long id,

        @Schema(description = "Sender of the message", implementation = UserMessageDTO.class)
        UserMessageDTO sender,

        @Schema(description = "Recipient of the message", implementation = UserMessageDTO.class)
        UserMessageDTO recipient,

        @Schema(description = "Content of the message", example = "Hello, how are you?")
        String content,

        @Schema(description = "Timestamp of when the message was sent", example = "2025-02-13T14:30:00")
        LocalDateTime timestamp,

        @Schema(description = "Indicates whether the message has been read", example = "false")
        boolean read,

        @Schema(description = "Type of the Message", implementation = MessageType.class)
        MessageType messageType
) {}