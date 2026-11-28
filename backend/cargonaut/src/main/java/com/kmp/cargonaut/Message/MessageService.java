package com.kmp.cargonaut.Message;

import com.kmp.cargonaut.Offer.Offer;
import com.kmp.cargonaut.Offer.OfferService;
import com.kmp.cargonaut.Request.Request;
import com.kmp.cargonaut.Request.RequestService;
import com.kmp.cargonaut.User.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final OfferService offerService;
    private final RequestService requestService;
    private final UserService userService;

    @Autowired
    public MessageService(MessageRepository messageRepository, UserRepository userRepository, RequestService requestService, OfferService offerService, UserService userService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.offerService = offerService;
        this.requestService = requestService;
        this.userService = userService;
    }

    public MessageDTO sendMessage(String senderEmail, String recipientEmail, String content) {
        if (senderEmail.equalsIgnoreCase(recipientEmail)) {
            throw new IllegalArgumentException("You cannot send a message to yourself.");
        }

        User recipient = validateRecipientExists(recipientEmail);

        Message message = new Message(userRepository.findUserByEmail(senderEmail), recipient, content, MessageType.TEXT);
        messageRepository.save(message);

        return convertMessageToDTO(message);
    }

    public MessageDTO sendOfferRequest(String senderEmail, String recipientEmail, Long offerId) {
        if (senderEmail.equalsIgnoreCase(recipientEmail)) {
            throw new IllegalArgumentException("Du kannst nicht dein eigenes Angebot auswählen.");
        }

        User sender = userRepository.findUserByEmail(senderEmail);
        User recipient = validateRecipientExists(recipientEmail);
        Offer offer = offerService.findOfferById(offerId);

        if (offer == null) {
            throw new IllegalArgumentException("Angebot nicht gefunden.");
        }

        if (offer.getTakerList().contains(sender)) {
            throw new IllegalArgumentException("Du bist bereits Teil dieses Angebots.");
        }

        String content = "Ich interessiere mich für dein Angebot #" + offerId;
        Message message = new Message(sender, recipient, content, MessageType.OFFER_REQUEST);
        messageRepository.save(message);

        return convertMessageToDTO(message);
    }


    public MessageDTO sendRequestOffer(String senderEmail, String recipientEmail, Long requestId, BigDecimal bill) {
        if (senderEmail.equalsIgnoreCase(recipientEmail)) {
            throw new IllegalArgumentException("Du kannst nicht deine eigene Anfrage auswählen.");
        }

        User sender = userRepository.findUserByEmail(senderEmail);
        User recipient = validateRecipientExists(recipientEmail);
        Request request = requestService.findRequestById(requestId);

        if (request == null) {
            throw new IllegalArgumentException("Anfrage nicht gefunden.");
        }

        if (request.getAccepted() != null) {
            throw new IllegalArgumentException("Diese Anfrage wurde bereits von einem anderen Nutzer akzeptiert.");
        }

        if (bill == null || bill.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Der angegebene Betrag muss größer als 0 sein.");
        }

        String content = "Ich interessiere mich für deine Anfrage #" + requestId + "\nPreisangebot: " + bill + " €";
        Message message = new Message(sender, recipient, content, MessageType.REQUEST_OFFER);
        messageRepository.save(message);

        return convertMessageToDTO(message);
    }


    @Transactional
    public MessageDTO acceptRequest(String receiver, Long messageId, BigDecimal bill) throws InsufficientBalanceException {
        Message requestMessage = messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));

        Long requestId = MessageUtil.extractRequestIdFromMessage(requestMessage.getContent());

        if (requestId == null) {
            throw new IllegalArgumentException("Kein gültiger Anfrage- oder Angebots-ID in der Nachricht gefunden.");
        }

        String purchaser = requestMessage.getSender().getEmail();
        User user = userRepository.findUserByEmail(purchaser);

        // Fall 1: OFFER_REQUEST → Betrag kommt aus dem Parameter `bill`
        if (requestMessage.getType() == MessageType.OFFER_REQUEST) {
            if (bill == null || bill.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Kein gültiger Betrag angegeben.");
            }

            Offer offer = offerService.findOfferById(requestId);
            if (offer.getTakerList().contains(user)) {
                throw new IllegalArgumentException("User is already part of this offer.");
            }

            offer.addTakerList(user);
            userService.offset(purchaser, receiver, bill);

            // Fall 2: REQUEST_OFFER → Betrag wird aus `content` extrahiert
        } else if (requestMessage.getType() == MessageType.REQUEST_OFFER) {
            BigDecimal extractedBill = MessageUtil.extractBillFromMessage(requestMessage.getContent());

            if (extractedBill == null || extractedBill.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Kein gültiger Betrag in der Anfrage gefunden.");
            }

            Request request = requestService.findRequestById(requestId);
            if (request.getAccepted() != null) {
                throw new IllegalArgumentException("This request is already accepted by another user.");
            }

            request.setAccepted(user, 0);
            userService.offset(receiver, purchaser, extractedBill);
        } else {
            throw new IllegalArgumentException("Diese Nachricht ist keine Anfrage und kann nicht bearbeitet werden.");
        }

        // Nachricht als akzeptiert markieren und aktualisieren
        requestMessage.setContent(requestMessage.getContent() + "\n\nDeine Anfrage wurde akzeptiert!");
        requestMessage.setType(MessageType.ACCEPTED);
        messageRepository.save(requestMessage);

        return convertMessageToDTO(requestMessage);
    }


    public MessageDTO declineRequest(String senderEmail, Long messageId) {
        Message requestMessage = messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));

        if (requestMessage.getType() != MessageType.OFFER_REQUEST && requestMessage.getType() != MessageType.REQUEST_OFFER) {
            throw new IllegalArgumentException("Diese Nachricht ist keine Anfrage und kann nicht bearbeitet werden.");
        }

        if (!requestMessage.getRecipient().getEmail().equalsIgnoreCase(senderEmail)) {
            throw new IllegalArgumentException("You are not authorized to decline this request.");
        }

        String content = requestMessage.getContent();
        requestMessage.setContent(content + "\n\nDeine Anfrage wurde leider abgelehnt.");
        requestMessage.setType(MessageType.DECLINED);
        messageRepository.save(requestMessage);

        return convertMessageToDTO(requestMessage);
    }


    public List<MessageDTO> getMessagesBetweenUsers(String caller, String user) {
        // Lade den Sender und Empfänger aus der Datenbank
        User callerUser = userRepository.findUserByEmail(caller);
        User userUser = validateRecipientExists(user);

        // Ungelesene Nachrichten direkt in der Datenbank als gelesen markieren
        messageRepository.markMessagesAsRead(callerUser);

        // Nachrichten zwischen Sender und Empfänger abrufen
        List<Message> messages = messageRepository.findConversationBetweenUsers(callerUser, userUser);

        // Nachrichten in DTOs konvertieren
        return messages.stream()
                .map(this::convertMessageToDTO)
                .toList();
    }




    public List<MessageDTO> getLatestMessages(String recipientEmail) {
        // Benutzer laden
        User user = validateRecipientExists(recipientEmail);

        // Neueste Nachrichten pro Chat-Partner abrufen
        List<Message> messages = messageRepository.findLatestMessagesForEachChatPartner(user.getId());

        // Nachrichten in DTOs konvertieren
        List<MessageDTO> messageDTOS = new ArrayList<>();
        for (Message message : messages) {
            messageDTOS.add(convertMessageToDTO(message));
        }
        return messageDTOS;
    }





    private User validateRecipientExists(String email) {
        User user = userRepository.findUserByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("Recipient does not exist: " + email);
        }
        return user;
    }

    private MessageDTO convertMessageToDTO(Message message) {
        User sender = message.getSender();
        User recipient = message.getRecipient();

        UserMessageDTO senderDTO = new UserMessageDTO(
                sender.getEmail(),
                sender.getFirstName(),
                sender.getLastName()
        );

        UserMessageDTO recipientDTO = new UserMessageDTO(
                recipient.getEmail(),
                recipient.getFirstName(),
                recipient.getLastName()
        );

        return new MessageDTO(
                message.getId(),
                senderDTO,
                recipientDTO,
                message.getContent(),
                message.getTimestamp(),
                message.isRead(),
                message.getType()
        );
    }
}