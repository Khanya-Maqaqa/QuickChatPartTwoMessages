
package com.mycompany.parttwopoe;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;


/**
 *
 * @author kvmaq
 */
public class Messages {
    /*
     ----------------------------------------------------------------
     FIELDS
     ----------------------------------------------------------------
    */
    private String  messageID;       // 10-digit randomly generated ID
    private int messageNumber;   // Auto-incremented message count
    private String recipient;       // Recipient cell number (international format)
    private String messageText;     // Message body (max 250 chars)
    private String messageHash;     // Auto-generated hash
    private String  messageStatus;   // "Sent", "Stored", "Disregarded"

    // Shared across all Message instances
    private static int totalMessages = 0;
    private static List<Messages> sentMessages  = new ArrayList<>();
    private static List<Messages> storedMessages = new ArrayList<>();

    // Recipient cell pattern: must begin with an international code (+digits)
    private static String RECIPIENT_PATTERN = "^\\+\\d{1,3}\\d{1,9}$";

    
    //Full constructor (used when all data is already known
    public Messages(String messageID, int messageNumber,String recipient, String messageText){
        this.messageID = messageID;
        this.messageNumber = messageNumber;
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageHash = createMessageHash();
    }

    Messages() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

     // Ensures the message ID is not more than ten characters.
     // Returns true if valid.
    public boolean checkMessageID() {
        return messageID != null && messageID.length() <= 10;
    }

   
    // Ensures the recipient cell number is no more than ten charactersand starts with an international code (+digits).
    // Returns a validation message string.
    public String checkRecipientCell() {
        if (recipient == null) {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
        if (recipient.length() <= 10 && recipient.matches(RECIPIENT_PATTERN)) {
            return "Cell phone number successfully captured.";
        } else {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
    }

    
      //Creates and returns the Message Hash.
    public String createMessageHash() {
        if (messageID == null || messageText == null || messageText.isBlank()) {
            return "";
        }

        // First two digits of the message ID
        String idPrefix = messageID.substring(0, 2);

        // Split message into words (handles multiple spaces)
        String[] words = messageText.trim().split("\\s+");
        String firstWord = words[0];
        String lastWord  = words[words.length - 1];

        // Strip trailing punctuation from the last word for cleanliness
        lastWord = lastWord.replaceAll("[^a-zA-Z0-9]", "");
        firstWord = firstWord.replaceAll("[^a-zA-Z0-9]", "");

        this.messageHash = (idPrefix + ":" + messageNumber + ":"+ firstWord + lastWord).toUpperCase();
        return this.messageHash;
    }

    
     //Validates message length.
     //Returns "Message ready to send." or failure message with excess count.
    public String checkMessageLength() {
        if (messageText == null) {
            return "Message exceeds 250 characters by 0; please reduce the size.";
        }
        int length = messageText.length();
        if (length <= 250) {
            return "Message ready to send.";
        } else {
            int excess = length - 250;
            return "Message exceeds 250 characters by " + excess+ "; please reduce the size.";
        }
    }

    
     //Handles the user's send/store/disregard choice.
     //Returns a status string.
     
    public String sentMessage(int choice) {
        switch (choice) {
            case 1:
                this.messageStatus = "Sent";
                totalMessages++;
                sentMessages.add(this);
                return "Message successfully sent.";
            case 2:
                this.messageStatus = "Disregarded";
                return "Press 0 to delete the message.";
            case 3:
                this.messageStatus = "Stored";
                storedMessages.add(this);
                return "Message successfully stored.";
            default:
                return "Invalid option selected.";
        }
    }

    
    // Returns a formatted string of all messages sent during the session.
    public String printMessages() {
        if (sentMessages.isEmpty()) {
            return "No messages have been sent.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("\n======= SENT MESSAGES =======\n");
        for (Messages m : sentMessages) {
            sb.append("Message ID   : ").append(m.messageID).append("\n");
            sb.append("Message Hash : ").append(m.messageHash).append("\n");
            sb.append("Recipient    : ").append(m.recipient).append("\n");
            sb.append("Message      : ").append(m.messageText).append("\n");
            sb.append("-----------------------------\n");
        }
        return sb.toString();
    }

    /**
     * Returns the total number of messages sent.
     */
    public int returnTotalMessages() {
        return totalMessages;
    }

    /**
     * Stores messages to a JSON file using json-simple.
     */
    @SuppressWarnings("unchecked")
    public void storeMessage() {
        JSONArray jsonArray = new JSONArray();
        for (Messages m : storedMessages) {
            JSONObject obj = new JSONObject();
            obj.put("messageID", m.messageID);
            obj.put("messageNumber", m.messageNumber);
            obj.put("recipient", m.recipient);
            obj.put("message", m.messageText);
            obj.put("messageHash", m.messageHash);
            obj.put("status",m.messageStatus);
            jsonArray.add(obj);
        }

        try (java.io.FileWriter file = new java.io.FileWriter("storedMessages.json")) {
            file.write(jsonArray.toJSONString());
            file.flush();
            System.out.println("Messages stored to storedMessages.json");
        } catch (java.io.IOException e) {
            System.out.println("Error storing messages: " + e.getMessage());
        }
    }
     /*
     ----------------------------------------------------------------
      STATIC HELPERS
     ----------------------------------------------------------------
    */
    
    //Generates a random 10-digit message ID (no leading zero).
    public static String generateMessageID() {
        Random random = new Random();
        // Ensure 10 digits: first digit 1-9, rest 0-9
        StringBuilder sb = new StringBuilder();
        sb.append(random.nextInt(9) + 1);
        for (int i = 0; i < 9; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    //Resets static state — used between test runs.
    public static void resetAll() {
        totalMessages = 0;
        sentMessages.clear();
        storedMessages.clear();
    }
     /*
     ----------------------------------------------------------------
     GETTERS & SETTERS
     ----------------------------------------------------------------
    */
    public String getMessageID(){ 
        return messageID; 
    }
    public int    getMessageNumber(){ 
        return messageNumber; 
    }
    public String getRecipient(){ 
        return recipient; 
    }
    public String getMessageText(){ 
        return messageText;
    }
    public String getMessageHash(){ 
        return messageHash; 
    }
    public String getMessageStatus(){ 
        return messageStatus; 
    }

    public void setMessageID(String messageID){ 
        this.messageID = messageID; 
    }
    public void setMessageNumber(int messageNumber){ 
        this.messageNumber = messageNumber; 
    }
    public void setRecipient(String recipient){ 
        this.recipient = recipient; 
    }
    public void setMessageText(String messageText){ 
        this.messageText = messageText; 
    }
    public void setMessageHash(String messageHash){ 
        this.messageHash = messageHash;
    }

    public static List<Messages> getSentMessages(){ 
        return sentMessages; 
    }
    public static List<Messages> getStoredMessages(){ 
        return storedMessages; 
    }
}

    

