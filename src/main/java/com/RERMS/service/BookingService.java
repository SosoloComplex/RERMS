package com.RERMS.service;

import com.RERMS.model.Booking;
import com.RERMS.model.BookingStatus;
import com.RERMS.model.Notification;
import com.RERMS.model.NotificationStatus;
import com.RERMS.model.Property;
import com.RERMS.model.User;
import com.RERMS.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PropertyService propertyService;

    public Booking createBooking(Booking booking) {
        booking.setStatus(BookingStatus.PENDING);
        Booking saved = bookingRepository.save(booking);

        Property property = saved.getProperty();
        User tenant = saved.getUser();
        if (property != null && property.getUser() != null && tenant != null) {
            User landlord = property.getUser();
            Notification notif = new Notification();
            notif.setTitle("New Booking Request");
            notif.setMessage("Your " + property.getType().name().replace("_", " ")
                    + " has been requested by " + tenant.getFirstName() + " " + tenant.getLastName()
                    + " from " + saved.getStartDate() + " to " + saved.getFinishDate() + ".");
            notif.setUser(landlord);
            notificationService.createNotification(notif);
        }

        return saved;
    }

    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> findByUser(User user) {
        return bookingRepository.findByUser(user);
    }

    public List<Booking> findByStatus(BookingStatus status) {
        return bookingRepository.findByStatus(status);
    }

    public List<Booking> findByUserAndStatus(User user, BookingStatus status) {
        return bookingRepository.findByUserAndStatus(user, status);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking updateBooking(Booking booking) {
        return bookingRepository.save(booking);
    }

    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }

    public void approveBooking(Long bookingId) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isPresent()) {
            booking.get().setStatus(BookingStatus.ACTIVE);
            Property property = booking.get().getProperty();
            if (property != null) {
                property.setAvailable(false);
                propertyService.updateProperty(property);
            }
            bookingRepository.save(booking.get());

            Notification notif = new Notification();
            notif.setTitle("Booking Approved");
            notif.setMessage("Your booking for " + (property != null ? property.getType().name().replace("_", " ") : "") + " has been approved. You are now renting this property.");
            notif.setStatus(NotificationStatus.UNREAD);
            notif.setUser(booking.get().getUser());
            notificationService.createNotification(notif);
        }
    }

    public void rejectBooking(Long bookingId) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isPresent()) {
            Booking b = booking.get();
            b.setStatus(BookingStatus.REJECTED);
            bookingRepository.save(b);

            Notification notif = new Notification();
            notif.setTitle("Booking Rejected");
            Property property = b.getProperty();
            notif.setMessage("Your booking for " + (property != null ? property.getType().name().replace("_", " ") : "") + " has been rejected.");
            notif.setStatus(NotificationStatus.UNREAD);
            notif.setUser(b.getUser());
            notificationService.createNotification(notif);
        }
    }

    public void cancelBooking(Long bookingId) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isPresent()) {
            Booking b = booking.get();
            b.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(b);

            Property property = b.getProperty();
            if (property != null && property.getUser() != null) {
                Notification notif = new Notification();
                notif.setTitle("Booking Cancelled");
                notif.setMessage(b.getUser().getFirstName() + " " + b.getUser().getLastName()
                        + " has cancelled their booking for " + property.getType().name().replace("_", " ") + ".");
                notif.setStatus(NotificationStatus.UNREAD);
                notif.setUser(property.getUser());
                notificationService.createNotification(notif);
            }
        }
    }

    public List<Booking> findBookingsByPropertyOwner(User owner) {
        return bookingRepository.findByPropertyOwner(owner.getId());
    }

    public void extendBooking(Long bookingId, Date newFinishDate) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isPresent()) {
            Booking b = booking.get();
            b.setFinishDate(newFinishDate);
            bookingRepository.save(b);
        }
    }

    public void releaseProperty(Long bookingId) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isPresent()) {
            Booking b = booking.get();
            b.setStatus(BookingStatus.RELEASED);
            bookingRepository.save(b);

            Property property = b.getProperty();
            if (property != null) {
                property.setAvailable(true);
                propertyService.updateProperty(property);

                Notification notif = new Notification();
                notif.setTitle("Property Released");
                notif.setMessage("You have released " + property.getType().name().replace("_", " ") + ". The property is now available for new tenants.");
                notif.setStatus(NotificationStatus.UNREAD);
                notif.setUser(b.getUser());
                notificationService.createNotification(notif);
            }
        }
    }

    public List<Booking> getActiveBookingsFinishingSoon(int days) {
        Date now = new Date();
        Date future = Date.from(LocalDateTime.now().plusDays(days).atZone(ZoneId.systemDefault()).toInstant());
        return bookingRepository.findByStatusAndFinishDateBetween(BookingStatus.ACTIVE, now, future);
    }

    public Optional<Booking> findActiveBookingForProperty(Long propertyId) {
        List<BookingStatus> statuses = Arrays.asList(BookingStatus.ACTIVE, BookingStatus.APPROVED);
        List<Booking> bookings = bookingRepository.findActiveByProperty(propertyId, statuses);
        return bookings.isEmpty() ? Optional.empty() : Optional.of(bookings.get(0));
    }

    @Scheduled(cron = "0 0 8 * * ?")
    public void checkUpcomingFinishDates() {
        List<Booking> finishingSoon = getActiveBookingsFinishingSoon(7);
        for (Booking booking : finishingSoon) {
            Notification notif = new Notification();
            notif.setTitle("Rental Period Ending Soon");
            notif.setMessage("Your rental for " + booking.getProperty().getType().name().replace("_", " ") +
                    " ends on " + booking.getFinishDate() +
                    ". Please extend your rental or prepare to release the property.");
            notif.setStatus(NotificationStatus.UNREAD);
            notif.setUser(booking.getUser());
            notificationService.createNotification(notif);
        }
    }
}

