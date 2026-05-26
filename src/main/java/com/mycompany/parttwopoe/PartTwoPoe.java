

package com.mycompany.parttwopoe;

import java.util.Scanner;

/**
 *
 * @author kvmaq
 */
public class PartTwoPoe {

    public static void main(String[] args) {
       Scanner scanner = new Scanner(System.in);

        /*
         ============================================================
           USER REGISTRATION
         ============================================================
        */             
        System.out.println("===============================");
        System.out.println("  CREATE ACCOUNT - USER DETAILS");
        System.out.println("===============================");

        System.out.println("Enter Your Name:");
        String name = scanner.nextLine();

        System.out.println("Enter Your Surname:");
        String surname = scanner.nextLine();

        System.out.println("Enter a Username (max 5 chars, must contain '_'):");
        String username = scanner.nextLine();

        System.out.println("Enter a Password (min 8 chars, 1 uppercase, 1 digit, 1 special char):");
        String password = scanner.nextLine();

        System.out.println("Enter Your Phone Number (USE +27XXXXXXXXX format):");
        String phonenumber = scanner.nextLine();

        System.out.println("*******************************************");
        System.out.println("  QUICK CHAT - CONNECTING WITH THE WORLD  ");
        System.out.println("*******************************************");

        Login loginObj = new Login(username, password, phonenumber, name, surname);
        String registrationResult = loginObj.registerUser(username, password, phonenumber);
        System.out.println(registrationResult);

        if (!registrationResult.equals("User successfully registered.")) {
            System.out.println("Please restart the application and enter valid details.");
            scanner.close();
            return;
        }

        /* 
        ============================================================
         LOGIN
        ============================================================
        */        
        System.out.println("\n======= LOGIN =======");

        System.out.println("Enter Your Username:");
        username = scanner.nextLine();

        System.out.println("Enter Your Password:");
        password = scanner.nextLine();

        boolean loggedIn = loginObj.loginUser(username, password);
        System.out.println(loginObj.returnLoginStatus(username, password));

        if (!loggedIn) {
            System.out.println("Login failed. Exiting application.");
            scanner.close();
            return;
        }
        
        /*
         ============================================================
         MESSAGING
         ============================================================
        */
        
        System.out.println("-----\nWelcome to QuickChat.----");

        // Ask how many messages the user wants to send
        int numMessages = 0;
        while (numMessages <= 0) {
            System.out.println("How many messages would you like to send?");
            try {
                numMessages = Integer.parseInt(scanner.nextLine().trim());
                if (numMessages <= 0) {
                    System.out.println("Please enter a number greater than 0.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }

        int messagesSentSoFar = 0;  // tracks how many have been composed
        
        /*
        ============================================================
         MAIN MENU LOOP
        ============================================================
        */
        boolean running = true;
        while (running) {

            System.out.println("\n--- QuickChat Menu ---");
            System.out.println("1) Send Messages");
            System.out.println("2) Show recently sent messages");
            System.out.println("3) Quit");
            System.out.print("Choose an option: ");

            String menuInput = scanner.nextLine().trim();

            switch (menuInput) {

                /*
                --------------------------------------------------------
                 OPTION 1 – SEND MESSAGES
                --------------------------------------------------------
                */
                case "1":
                    if (messagesSentSoFar >= numMessages) {
                        System.out.println("You have already composed all "
                                + numMessages + " message(s).");
                        break;
                    }

                    // Allow the user to compose up to their limit
                    while (messagesSentSoFar < numMessages) {

                        System.out.println("\n--- Message " + (messagesSentSoFar + 1)+ " of " + numMessages + " ---");

                        // --- Generate Message ID ---
                        String msgID = Messages.generateMessageID();
                        System.out.println("Message ID generated: " + msgID);

                        // --- Recipient ---
                        String recipient = "";
                        String recipientStatus = "";
                        while (!recipientStatus.equals("Cell phone number successfully captured.")) {
                            System.out.println("Enter recipient cell number "+ "(international format, e.g. +27718693002, max 10 chars):");
                            recipient = scanner.nextLine().trim();

                            
                            Messages tempMsg = new Messages();
                            tempMsg.setRecipient(recipient);
                            recipientStatus = tempMsg.checkRecipientCell();
                            System.out.println(recipientStatus);
                        }

                        // --- Message Body ---
                        String messageText = "";
                        String lengthStatus = "";
                        while (!lengthStatus.equals("Message ready to send.")) {
                            System.out.println("Enter your message (max 250 characters):");
                            messageText = scanner.nextLine();

                            Messages tempMsg = new Messages();
                            tempMsg.setMessageText(messageText);
                            lengthStatus = tempMsg.checkMessageLength();
                            System.out.println(lengthStatus);
                        }

                        // --- Build the full Message object ---
                        int msgNumber = messagesSentSoFar + 1;
                        Messages msg = new Messages(msgID, msgNumber, recipient, messageText);
                        System.out.println("Message Hash: " + msg.getMessageHash());

                        // --- Message Options ---
                        System.out.println("\nWhat would you like to do with this message?");
                        System.out.println("1) Send Message");
                        System.out.println("2) Disregard Message");
                        System.out.println("3) Store Message to send later");
                        System.out.print("Choose an option: ");

                        int actionChoice = 0;
                        try {
                            actionChoice = Integer.parseInt(scanner.nextLine().trim());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid choice. Defaulting to Disregard.");
                            actionChoice = 2;
                        }

                        String actionResult = msg.sentMessage(actionChoice);
                        System.out.println(actionResult);

                        // Display full message details after sending
                        if (actionChoice == 1) {
                            System.out.println("\n--- Message Details ---");
                            System.out.println("Message ID: " + msg.getMessageID());
                            System.out.println("Message Hash: " + msg.getMessageHash());
                            System.out.println("Recipient: " + msg.getRecipient());
                            System.out.println("Message: " + msg.getMessageText());
                        }

                        // Store to JSON if the user chose "store"
                        if (actionChoice == 3) {
                            msg.storeMessage();
                        }

                        messagesSentSoFar++;
                    }

                    // Display total messages after composing all
                    Messages summary = new Messages();
                    System.out.println("\nTotal messages sent: "+ summary.returnTotalMessages());
                    break;

                /*
                 --------------------------------------------------------
                  OPTION 2 – SHOW RECENTLY SENT MESSAGES
                 --------------------------------------------------------
                */
                case "2":
                    System.out.println("Coming Soon.");
                    break;
 
                /*
                 --------------------------------------------------------
                 OPTION 3 – QUIT
                 --------------------------------------------------------
                */
                case "3":
                    System.out.println("Thank you for using QuickChat. Goodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Please enter 1, 2, or 3.");
            }
        }

        scanner.close();
    
    }
}
