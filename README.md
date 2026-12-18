<img width="1493" height="640" alt="SETS" src="https://github.com/user-attachments/assets/1fd5ff5a-e121-40f5-b1b7-1e9b5f812a5f" />
# Smart Event Ticketing System (SETS)

A Java console application that books event tickets, written as a course project for Object-Oriented Programming.

## What it does

A customer creates a booking, adds tickets for an event, gets a discount applied, pays with a payment method, and can cancel for a refund. Each step sits behind an interface, so the discount, payment method, refund rule and notification channel can be swapped without touching the booking code. `Main` runs three demos: the normal path, the same flow with a different payment method and refund rule, and a payment that fails. The demo only books a concert; `Conference` and `SportsMatch` are complete event types that work the same way, but `Main` never creates one, so their pricing is not shown.

## Project structure

```text
src/
├── Main.java                          runs the three demo tests
├── SOLID_Checklist.md                 one row per SOLID principle with the classes that show it
├── model/
│   ├── Event.java                     abstract base: eventCode, title, basePrice, calculateTicketPrice()
│   ├── Concert.java                   price = basePrice + stageFee
│   ├── Conference.java                price = basePrice + days * mealFeePerDay
│   ├── SportsMatch.java               price = basePrice + stadiumSurcharge
│   ├── EventCatalog.java              finds events by code, rejects duplicate codes
│   ├── Customer.java                  name, email, phone
│   ├── BookingItem.java               one event plus a quantity, and the subtotal
│   └── Booking.java                   items, discount, paid and cancelled state, amount paid
├── discount/
│   ├── DiscountStrategy.java          interface: apply(originalTotal)
│   ├── NoDiscount.java                default, returns the total unchanged
│   ├── PercentageDiscount.java        0 to 100 percent
│   └── FixedAmountDiscount.java       subtracts a fixed amount, never below zero
├── payment/
│   ├── Payable.java                   interface: pay(amount) returns true or false
│   ├── Refundable.java                interface: refund(amount)
│   ├── CreditCardPayment.java         pay and refund, pay() returns true only for a 16 digit number
│   ├── WalletPayment.java             pay and refund against a balance
│   ├── CashPayment.java               pay only, no refund method
│   ├── RefundPolicy.java              interface: calculateRefund(amountPaid)
│   ├── FullRefundPolicy.java          refunds 100 percent
│   └── HalfRefundPolicy.java          refunds 50 percent
├── notification/
│   ├── NotificationChannel.java       interface: send(Customer, message)
│   ├── EmailNotification.java         prints the message with the customer email address
│   └── SmsNotification.java           prints the message with the customer phone number
├── repository/
│   ├── BookingRepository.java         interface: save, findById, findAll
│   └── InMemoryBookingRepository.java keeps bookings in a list while the program runs
├── service/
│   └── BookingService.java            create, add item, apply discount, checkout, cancel
└── exception/
    ├── PaymentFailedException.java    thrown when pay() returns false
    └── BookingNotFoundException.java  thrown when an id is not in the repository
```

## How to run

You need a JDK. These commands were run from a fresh clone with JDK 17 (`javac 17.0.21.1`); the code uses no language features newer than Java 8. From the repository root, in a terminal (Git Bash on Windows works too):

```bash
javac -d out $(find src -name "*.java")
java -cp out Main
```

`Main` is in the default package (no `package` line) while every other class is in a package. That is why you compile from the repository root with `-d out` and run it as `Main`, not `src.Main`. If you run it from another folder, the class files will not be found. In IntelliJ IDEA, open the project folder and run `Main`; the module file already marks `src` as the source folder.

Expected output, 34 lines and exit code 0:

```text
===== Test 1: Normal booking =====
Created booking B1
Added 2 tickets
Ticket price: 500.0
Original total: 1000.0
Total after discount: 900.0
Email to ahmed@example.com: Booking B1 paid. Total: 900.0
Booking paid? true
Refunded: 900.0
Email to ahmed@example.com: Booking B1 cancelled. Refund: 900.0
Booking cancelled? true
Cancelling again ...
IllegalStateException: Booking cannot be cancelled

===== Test 2: Swap test =====
Created booking B1
Added 2 tickets
Ticket price: 500.0
Original total: 1000.0
Total after discount: 900.0
SMS to 01000000000: Booking B1 paid. Total: 900.0
Booking paid? true
SMS to 01000000000: Booking B1 cancelled. Refund: 450.0
Booking cancelled? true
Cancelling again ...
IllegalStateException: Booking cannot be cancelled

===== Test 3: Failed payment =====
Created booking B1
Added 2 tickets
Total after discount: 900.0
Paying with a wallet that has 100.0 ...
PaymentFailedException: Payment declined for booking B1
Booking paid? false
```

## What the code demonstrates

- Interfaces and polymorphism: `BookingItem.getSubtotal()` calls `event.calculateTicketPrice()` (BookingItem.java line 31) and the real event type decides the price; `Event` declares that method with no body (Event.java line 36).
- Strategy pattern: a `DiscountStrategy` is passed to `Booking.setDiscount` (Booking.java line 42) and used in `calculateTotalAfterDiscount` (line 70), so percentage, fixed amount and no discount are interchangeable.
- Dependency injection: `BookingService` receives `BookingRepository`, `RefundPolicy` and `NotificationChannel` in its constructor (BookingService.java line 19) and takes `Payable` and `Refundable` as method parameters (lines 42 and 56); it never creates a payment or a channel itself.
- Encapsulation: fields are private, constructors and setters reject invalid values, and the three base fields in `Event` are final (Event.java line 4).

Each SOLID principle, and the class that shows it:

- Single responsibility: `BookingService` runs the workflow, `Booking` holds state, `InMemoryBookingRepository` stores, `EmailNotification` sends, `FullRefundPolicy` calculates a refund.
- Open for extension: a new event type extends `Event` (Event.java line 3), a new discount implements `DiscountStrategy`, a new payment implements `Payable`, a new channel implements `NotificationChannel`; the only existing file you edit to use one is `Main`, which creates the object.
- Liskov substitution: any `Event` subclass can go into `EventCatalog` and be used by `BookingItem`, and every `Payable` returns true or false instead of throwing.
- Interface segregation: `Payable` and `Refundable` are separate, so `CashPayment` implements only `Payable` (CashPayment.java line 3).
- Dependency inversion: `BookingService` depends on those interfaces, never on `CreditCardPayment`, `PercentageDiscount` or `InMemoryBookingRepository`.

## Limitations

- There is no seat, capacity, date or inventory data. Quantity only has to be greater than zero (BookingItem.java line 24), so two bookings can take the same tickets.
- Notifications are printed to the console. Nothing is emailed or texted.
- There are no unit tests. The three demos in `Main` print output for a person to read.
- Money is stored as `double` (for example `Booking.amountPaid` and `WalletPayment.balance`), as the assignment brief requires, so rounding is not handled.
- Bookings live in memory only and are lost when the program exits, and booking ids come from a counter inside `BookingService` (line 17), so a new service instance starts again at `B1`; the demo prints `B1` in all three tests.

## Credits

Team project for the Object-Oriented Programming course at Badr University in Assiut (BUA).
