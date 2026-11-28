package com.kmp.cargonaut.Message;

import com.kmp.cargonaut.User.InsufficientBalanceException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/private/messages")
@Tag(name = "Message API", description = "Handles private messages between users.")
public class MessageController {

    private final MessageService messageService;

    @Autowired
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @Operation(
            summary = "Send a private message",
            description = "Sends a message from the authenticated user to a recipient.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Message sent successfully.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request - recipient does not exist or message is empty.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"Recipient does not exist.\" }"))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User is not authorized to send messages.")
            }
    )
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(
            @AuthenticationPrincipal
            @Parameter(description = "Email of the authenticated sender", example = "sender@example.com") String senderEmail,
            @RequestParam
            @Parameter(description = "Email of the recipient", example = "recipient@example.com") String recipientEmail,
            @RequestParam
            @Parameter(description = "Message content", example = "Hello, how are you?") String content) {
        try {
            MessageDTO messageDTO = messageService.sendMessage(senderEmail, recipientEmail, content);
            return ResponseEntity.ok(messageDTO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("{ \"message\": \"" + e.getMessage() + "\" }");
        }
    }

    @Operation(
            summary = "Send an offer request",
            description = "Sends a request to the owner of an offer to join their ride.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Request sent successfully.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request - cannot request own offer.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"You cannot request your own offer.\" }"))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User is not authorized to send requests.")
            }
    )
    @PostMapping("/request-offer")
    public ResponseEntity<?> sendOfferRequest(
            @AuthenticationPrincipal String senderEmail,
            @RequestParam String recipientEmail,
            @RequestParam Long offerId) {
        try {
            MessageDTO messageDTO = messageService.sendOfferRequest(senderEmail, recipientEmail, offerId);
            return ResponseEntity.ok(messageDTO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("{ \"message\": \"" + e.getMessage() + "\" }");
        }
    }

    @Operation(
            summary = "Send a request to an existing request",
            description = "Sends a request to the owner of a request to transport their goods with a proposed price.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Request sent successfully.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request - cannot request own transport request.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"You cannot request your own transport request.\" }"))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User is not authorized to send requests.")
            }
    )
    @PostMapping("/request-transport")
    public ResponseEntity<?> sendRequestOffer(
            @AuthenticationPrincipal String senderEmail,
            @RequestParam String recipientEmail,
            @RequestParam Long requestId,
            @RequestBody BigDecimal bill) {
        try {
            MessageDTO messageDTO = messageService.sendRequestOffer(senderEmail, recipientEmail, requestId, bill);
            return ResponseEntity.ok(messageDTO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("{ \"message\": \"" + e.getMessage() + "\" }");
        }
    }

    @Operation(
            summary = "Accept a request",
            description = "Accepts an incoming request (either for an offer or a transport request).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Request accepted successfully.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request - message is not a request or invalid parameters.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"This message is not a request.\" }"))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User is not authorized to accept this request."),
                    @ApiResponse(responseCode = "422", description = "Unprocessable Entity - Insufficient funds or transaction failed.")
            }
    )
    @PostMapping("/accept-request")
    public ResponseEntity<?> acceptRequest(
            @AuthenticationPrincipal String receiver,
            @RequestParam Long messageId,
            @RequestParam BigDecimal bill) {
        try {
            if (bill.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body("{ \"message\": \"Bill amount must be greater than zero.\" }");
            }

            MessageDTO messageDTO = messageService.acceptRequest(receiver, messageId, bill);
            return ResponseEntity.ok(messageDTO);
        } catch (InsufficientBalanceException e) {
            return ResponseEntity.status(422).body("{ \"message\": \"Not enough credit to complete the transaction.\" }");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("{ \"message\": \"" + e.getMessage() + "\" }");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("{ \"message\": \"An unexpected error occurred.\" }");
        }
    }


    @Operation(
            summary = "Decline a request",
            description = "Declines an incoming request (either for an offer or a transport request).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Request declined successfully.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageDTO.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request - message is not a request.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"This message is not a request.\" }"))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User is not authorized to decline this request.")
            }
    )
    @PostMapping("/decline-request")
    public ResponseEntity<?> declineRequest(
            @AuthenticationPrincipal String senderEmail,
            @RequestParam Long messageId) {
        try {
            MessageDTO messageDTO = messageService.declineRequest(senderEmail, messageId);
            return ResponseEntity.ok(messageDTO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("{ \"message\": \"" + e.getMessage() + "\" }");
        }
    }

    @Operation(
            summary = "Get conversation history",
            description = "Retrieves all messages exchanged between the authenticated user and another user. Incoming unread messages from the chat partner are marked as read.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Conversation retrieved successfully.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageDTO[].class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request - recipient does not exist.",
                            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"message\": \"Recipient does not exist.\" }"))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User is not authorized to access this conversation.")
            }
    )
    @GetMapping("/conversation")
    public ResponseEntity<?> getConversation(
            @AuthenticationPrincipal
            @Parameter(description = "Email of the authenticated sender", example = "sender@example.com") String senderEmail,
            @RequestParam
            @Parameter(description = "Email of the recipient", example = "recipient@example.com") String recipientEmail) {
        try {
            List<MessageDTO> messagesDTO = messageService.getMessagesBetweenUsers(senderEmail, recipientEmail);
            return ResponseEntity.ok(messagesDTO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("{ \"message\": \"" + e.getMessage() + "\" }");
        }
    }

    @Operation(
            summary = "Get latest messages",
            description = "Retrieves the most recent message from each conversation partner of the authenticated user.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Latest messages retrieved successfully.",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageDTO[].class))),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User is not authorized to access messages.")
            }
    )
    @GetMapping("/lastMessages")
    public ResponseEntity<List<MessageDTO>> getLastMessage(
            @AuthenticationPrincipal
            @Parameter(description = "Email of the authenticated recipient", example = "recipient@example.com") String recipientEmail) {
        return ResponseEntity.ok(messageService.getLatestMessages(recipientEmail));
    }
}