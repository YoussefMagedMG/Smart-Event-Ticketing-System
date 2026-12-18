package notification;

import model.Customer;

public interface NotificationChannel {
    void send(Customer recipient, String message);
}
