package eu.ibagroup.moderator.telegram;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;

public record DeleteSendPair(DeleteMessage deleteMessage, SendMessage replyMessage) {
}
