package com.chatapp.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a message in a chat room.
 * Each message contains the participant who sent it, the message text, and an ISO-8601 timestamp.
 */
public class Message {
    
    private String participant;
    private String message;
    private String timestamp;
    
    /**
     * Default constructor for serialization frameworks.
     */
    public Message() {
    }
    
    /**
     * Constructor with all fields.
     *
     * @param participant the name of the participant who sent the message
     * @param message the message text
     * @param timestamp the timestamp in ISO-8601 format
     */
    public Message(String participant, String message, String timestamp) {
        this.participant = participant;
        this.message = message;
        this.timestamp = timestamp;
    }
    
    /**
     * Constructor that generates the current timestamp automatically.
     *
     * @param participant the name of the participant who sent the message
     * @param message the message text
     */
    public Message(String participant, String message) {
        this.participant = participant;
        this.message = message;
        this.timestamp = generateTimestamp();
    }
    
    /**
     * Generates an ISO-8601 formatted timestamp for the current instant.
     *
     * @return the current timestamp in ISO-8601 format
     */
    public static String generateTimestamp() {
        return Instant.now().toString();
    }
    
    public String getParticipant() {
        return participant;
    }
    
    public void setParticipant(String participant) {
        this.participant = participant;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Message message1 = (Message) o;
        return Objects.equals(participant, message1.participant) &&
               Objects.equals(message, message1.message) &&
               Objects.equals(timestamp, message1.timestamp);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(participant, message, timestamp);
    }
    
    @Override
    public String toString() {
        return "Message{" +
               "participant='" + participant + '\'' +
               ", message='" + message + '\'' +
               ", timestamp='" + timestamp + '\'' +
               '}';
    }
}
