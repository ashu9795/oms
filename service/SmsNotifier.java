package service;

public class SmsNotifier implements Notifier {

    @Override
    public void send(String to, String message) {
        System.out.println("Sending SMS to " + to + ": " + message);
    }
}
