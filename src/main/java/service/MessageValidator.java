package service;

public class MessageValidator {


    private static MessageValidator instance;

    private MessageValidator() {
    }

    public static MessageValidator getInstance() {
        if (instance == null) {
            instance = new MessageValidator();
        }
        return instance;
    }

    public boolean isValid(String message) {
        return message != null && !message.contains("\n") &&
                !message.contains("\r");
    }

}
