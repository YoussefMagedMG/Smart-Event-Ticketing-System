# SOLID Checklist

| Concept | Answer | Classes that prove it |
|---|---|---|
| Inheritance | `Concert`, `Conference` and `SportsMatch` extend `Event`, so they reuse its code, title, base price, getters and base checks instead of copying them. | `Event`, `Concert`, `Conference`, `SportsMatch` |
| Encapsulation | All fields are private; the event's extra data changes only through setters that reject wrong values, and `eventCode`, `title` and `basePrice` are final with no setters. | `Event`, `Concert`, `Conference`, `SportsMatch`, `Booking` |
| Abstract class | `Event` is abstract, so `new Event(...)` does not compile; you must create a real event type, and each one must write `calculateTicketPrice()`. | `Event` |
| Polymorphism | `BookingItem` calls `event.calculateTicketPrice()` and Java runs the version of the real event type, with no if/else. | `BookingItem`, `Booking`, `Event` and its three subclasses |
| SRP | Each class has one job: `Booking` keeps booking data and state, `BookingService` runs the workflow, the repository stores, the channels send messages and the policies calculate refunds. | `Booking`, `BookingService`, `InMemoryBookingRepository`, `EmailNotification`, `FullRefundPolicy` |
| OCP | A new event, discount, payment method, refund policy, channel or storage is a new class; the old classes stay unchanged and only `Main` creates the new object. | `DiscountStrategy`, `Payable`, `RefundPolicy`, `NotificationChannel`, `BookingRepository`, `Event` |
| LSP | Any event subclass works wherever an `Event` is expected and never returns a negative price; every `Payable` returns true or false the same way. | `Concert`, `Conference`, `SportsMatch`, `EventCatalog`, `BookingItem` |
| ISP | Paying and refunding are two small interfaces, so `CashPayment` is not forced to write a `refund` method it cannot do. | `Payable`, `Refundable`, `CashPayment` |
| DIP | `BookingService` receives interfaces (in the constructor or as method parameters) and never creates or names a concrete payment, discount, policy, channel or storage class. | `BookingService`, `BookingRepository`, `RefundPolicy`, `NotificationChannel` |
