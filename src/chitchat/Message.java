/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package chitchat;

/**
 *
 * @author Student
 */

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import java.io.*;
import java.util.ArrayList;

public class Message {

    // Arrays required by Part 3
    public ArrayList<String> sentMessages = new ArrayList<>();
    public ArrayList<String> disregardedMessages = new ArrayList<>();
    public ArrayList<String> storedMessages = new ArrayList<>();
    public ArrayList<String> messageHashes = new ArrayList<>();
    public ArrayList<String> messageIDs = new ArrayList<>();

    // Full message objects for rich lookups
    public ArrayList<JSONObject> allMessages = new ArrayList<>();

    // Hash format: [First 2 ID chars]:[Num messages]:[FIRSTWORD][LASTWORD]
    public String createMessageHash(String id, int numMessages, String text) {
        String idPart = id.substring(0, 2).toUpperCase(); // Ensure uppercase
        String[] words = text.trim().split("\\s+");
        String first = words[0].toUpperCase();
        String last = words[words.length - 1].toUpperCase();
        // Returns the hash in all caps as requested
        return (idPart + ":" + numMessages + ":" + first + last).toUpperCase();
    }

    public boolean checkMessage(String text) {
        // Requirement: 250 characters max
        if (text.length() <= 250) {
            // Requirement says to print "Message sent" if requirements are met
            // (Note: This is usually handled in the main class, but per your doc:)
            System.out.println("Message sent");
            return true;
        } else {
            System.out.println("Please enter a message of less than 250 characters.");
            return false;
        }
    }

    public String checkCallNumber(String call) {
        // Requirement: No more than 10 characters and NO international code
        // Updated: Removed the check for "+"
        if (call.length() <= 10 && !call.startsWith("+")) {
            return call;
        } else {
            return "Invalid call number";
        }
    }

    // Updated: now also populates the arrays and accepts id parameter
    public String storeMessage(int action, String id, String call, String text, String hash) {
        messageHashes.add(hash);
        messageIDs.add(id);

        // Build a JSONObject so we can save/search later
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("recipient", call);
        obj.put("message", text);
        obj.put("hash", hash);

        if (action == 1) {
            sentMessages.add(text);
            obj.put("flag", "Sent");
            allMessages.add(obj);
            return "Message successfully sent";
        }
        if (action == 2) {
            disregardedMessages.add(text);
            obj.put("flag", "Disregard");
            allMessages.add(obj);
            return "Press 0 to delete the message";
        }
        if (action == 3) {
            storedMessages.add(text);
            obj.put("flag", "Stored");
            allMessages.add(obj);
            saveMessageToJson(obj);          // write to file
            return "Message successfully stored";
        }
        return "Invalid choice.";
    }

    public String storeMessageAsJson(String id, String call, String text, String hash) {
        return "{\"id\": \"" + id + "\", \"call\": \"" + call + "\", \"text\": \"" + text + "\", \"hash\": \"" + hash + "\"}";
    }

    // Save one message to messages.json
    @SuppressWarnings("unchecked")
    private void saveMessageToJson(JSONObject newMsg) {
        JSONArray array = loadJsonFile();
        array.add(newMsg);
        try (FileWriter fw = new FileWriter("messages.json")) {
            fw.write(array.toJSONString());
        } catch (IOException e) {
            System.out.println("Error saving to JSON: " + e.getMessage());
        }
    }

    // Load messages.json into a JSONArray
    public JSONArray loadJsonFile() {
        JSONParser parser = new JSONParser();
        try (FileReader fr = new FileReader("messages.json")) {
            Object obj = parser.parse(fr);
            return (JSONArray) obj;
        } catch (Exception e) {
            return new JSONArray();   // return empty array if file missing
        }
    }

    // Populate storedMessages array FROM the JSON file
    public void loadStoredMessagesFromJson() {
        storedMessages.clear();
        JSONArray array = loadJsonFile();
        for (Object o : array) {
            JSONObject obj = (JSONObject) o;
            String m = (String) obj.get("message");
            if (m != null) storedMessages.add(m);
        }
    }

    // a) Display sender and recipient of all stored messages
    public void displayStoredSenderRecipient() {
        JSONArray array = loadJsonFile();
        if (array.isEmpty()) { System.out.println("No stored messages."); return; }
        System.out.println("\n--- Stored Messages: Sender / Recipient ---");
        for (Object o : array) {
            JSONObject obj = (JSONObject) o;
            System.out.println("ID: " + obj.get("id") + " | Recipient: " + obj.get("recipient"));
        }
    }

    // b) Display the longest stored message
    public String displayLongestMessage() {
        if (allMessages.isEmpty()) return "No messages available.";
        String longest = "";
        for (JSONObject obj : allMessages) {
            String text = (String) obj.get("message");
            if (text != null && text.length() > longest.length()) {
                longest = text;
            }
        }
        return "Longest message: " + longest;
    }

    // c) Search for a message ID and display the corresponding recipient and message
    public String searchByMessageID(String searchID) {
        for (JSONObject obj : allMessages) {
            if (searchID.equals(obj.get("id"))) {
                return "Recipient: " + obj.get("recipient") + "\nMessage: " + obj.get("message");
            }
        }
        return "Message ID not found.";
    }

    // d) Search for all the messages stored for a particular recipient
    public void searchByRecipient(String recipient) {
        boolean found = false;
        System.out.println("\n--- Messages for " + recipient + " ---");
        for (JSONObject obj : allMessages) {
            if (recipient.equals(obj.get("recipient"))) {
                System.out.println(obj.get("message"));
                found = true;
            }
        }
        if (!found) System.out.println("No messages found for that recipient.");
    }

    // e) Delete a message using the message hash
    public String deleteByHash(String hash) {
        for (int i = 0; i < allMessages.size(); i++) {
            JSONObject obj = allMessages.get(i);
            if (hash.equals(obj.get("hash"))) {
                String text = (String) obj.get("message");
                allMessages.remove(i);
                messageHashes.remove(hash);
                rebuildJsonFile();
                return "Message: \"" + text + "\" successfully deleted.";
            }
        }
        return "Hash not found. No message deleted.";
    }

    @SuppressWarnings("unchecked")
    private void rebuildJsonFile() {
        JSONArray array = new JSONArray();
        for (JSONObject obj : allMessages) {
            if ("Stored".equals(obj.get("flag"))) array.add(obj);
        }
        try (FileWriter fw = new FileWriter("messages.json")) {
            fw.write(array.toJSONString());
        } catch (IOException e) {
            System.out.println("Error updating JSON: " + e.getMessage());
        }
    }

    // f) Display a report that lists the full details of all the stored messages
    public void displayReport() {
        System.out.println("\n========== FULL MESSAGE REPORT ==========");
        System.out.printf("%-20s %-15s %s%n", "Hash", "Recipient", "Message");
        System.out.println("-".repeat(70));
        for (JSONObject obj : allMessages) {
            System.out.printf("%-20s %-15s %s%n",
                obj.get("hash"),
                obj.get("recipient"),
                obj.get("message"));
        }
        System.out.println("=========================================");
    }
}