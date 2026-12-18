<img width="1493" height="640" alt="Gemini_Generated_Image_07b05422d5d48aac" src="https://github.com/user-attachments/assets/e7c5baa0-2ced-4d89-a2d0-c8a197c53b54" />
# Smart Event Ticketing & Reservation System (SETS)

A clean, modular Java console application built for the **Object-Oriented Programming** course at **Badr University in Assiut (BUA)**.  
The system simulates booking tickets for concerts, conferences, and football matches—applying discounts, processing payments and refunds, and sending notifications—while strictly following **OOP** and **SOLID** principles.

---

## Core Idea

> When you need something new (a new event type, a new discount, a new payment method, a new refund policy, or a new notification channel), **you add a new class without modifying the existing classes.**

Built using **pure Java** only (classes, abstract classes, interfaces, and `ArrayList` — no external libraries).

---

## Project Structure

```text
src/
├── Main.java                       # Creates objects and runs the 3 demo tests
│
├── model/
│   ├── Event.java                  # Abstract base class for all events
│   ├── Concert.java                # basePrice + stageFee
│   ├── Conference.java             # basePrice + (days * mealFeePerDay)
│   ├── SportsMatch.java            # basePrice + stadiumSurcharge
│   ├── EventCatalog.java           # Stores all events in an ArrayList<Event>
│   ├── Customer.java               # Customer info (name, email, phone)
│   ├── BookingItem.java            # Event + ticket quantity
│   └── Booking.java                # Booking items, totals, discount, and state
│
├── discount/
│   ├── DiscountStrategy.java       # Interface: apply(originalTotal)
│   ├── NoDiscount.java
│   ├── PercentageDiscount.java
│   └── FixedAmountDiscount.java
│
├── payment/
│   ├── Payable.java                # Interface: pay(amount)
│   ├── Refundable.java             # Interface: refund(amount)
│   ├── CreditCardPayment.java      # Payable & Refundable (validates 16 digits)
│   ├── WalletPayment.java          # Payable & Refundable (checks balance)
│   ├── CashPayment.java            # Payable only (cannot refund)
│   ├── RefundPolicy.java           # Interface: calculateRefund(amountPaid)
│   ├── FullRefundPolicy.java       # 100% refund
│   └── HalfRefundPolicy.java       # 50% refund
│
├── notification/
│   ├── NotificationChannel.java    # Interface: send(recipient, message)
│   ├── EmailNotification.java
│   └── SmsNotification.java
│
├── repository/
│   ├── BookingRepository.java      # Interface: save, findById, findAll
│   └── InMemoryBookingRepository.java
│
├── service/
│   └── BookingService.java         # Runs the booking workflow using interfaces only
│
└── exception/
    ├── PaymentFailedException.java
    └── BookingNotFoundException.java
