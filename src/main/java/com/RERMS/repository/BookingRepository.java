package com.RERMS.repository;

import com.RERMS.model.Booking;
import com.RERMS.model.BookingStatus;
import com.RERMS.model.Property;
import com.RERMS.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser(User user);
    List<Booking> findByStatus(BookingStatus status);
    List<Booking> findByUserAndStatus(User user, BookingStatus status);
    List<Booking> findByStatusAndFinishDateBetween(BookingStatus status, Date start, Date end);
    List<Booking> findByPropertyAndStatus(Property property, BookingStatus status);
    Optional<Booking> findByPropertyAndStatusIn(Property property, List<BookingStatus> statuses);
    List<Booking> findByPropertyAndStatusInOrderByFinishDateDesc(Property property, List<BookingStatus> statuses);
    @Query("SELECT b FROM Booking b WHERE b.property.id = :propertyId AND b.status IN :statuses ORDER BY b.finishDate DESC")
    List<Booking> findActiveByProperty(@Param("propertyId") Long propertyId, @Param("statuses") List<BookingStatus> statuses);

    @Query("SELECT b FROM Booking b WHERE b.property.user.id = :userId ORDER BY b.createdAt DESC")
    List<Booking> findByPropertyOwner(@Param("userId") Long userId);
}

