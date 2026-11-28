package service;

public class EmailNotifier implements Notifier {
    @Override
    public void send(String to, String message) {
        System.out.println("Sending email to " + to + ": " + message);
    }

}
