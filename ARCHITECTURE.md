# RERMS Architecture & Development Guide

## System Architecture

### Three-Layer Architecture

```
┌─────────────────────────────────────────┐
│  Presentation Layer (Vaadin UI)         │
│  - Views (homeView, PropertiesListView) │
│  - UI Components                        │
│  - User Interactions                    │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  Business Logic Layer (Service)         │
│  - UserService                          │
│  - PropertyService                      │
│  - BookingService                       │
│  - PaymentService                       │
│  - NotificationService                  │
│  - ReviewService                        │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  Data Access Layer (Repository)         │
│  - UserRepository                       │
│  - PropertyRepository                   │
│  - BookingRepository                    │
│  - PaymentRepository                    │
│  - NotificationRepository               │
│  - ReviewRepository                     │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  Database Layer (MySQL)                 │
│  - Persistent Data Storage              │
│  - Entity Relationships                 │
└─────────────────────────────────────────┘
```

## Entity Relationship Diagram (ERD)

```
                    ┌──────────────┐
                    │    User      │
                    │──────────────│
                    │ id (PK)      │
                    │ firstName    │
                    │ lastName     │
                    │ email        │
                    │ phoneNumber  │
                    │ password     │
                    │ role         │
                    │ createdAt    │
                    │ updatedAt    │
                    └──────┬───────┘
          ┌─────────────┬──┼──┬──────────────┐
          │             │  │  │              │
          ▼             ▼  ▼  ▼              ▼
      ┌────────┐   ┌──��─────┐  ┌──────────┐  ┌────────┐
      │Property│   │Booking │  │ Payment  │  │Notif.  │
      │        │   │        │  │          │  │        │
      │user_id ├──►│property│  │booking_id├─►│user_id │
      │        │   │user_id │  │user_id   │  │        │
      └────────┘   │status  ���  │status    │  └────────┘
          │        └────────┘  │dueDate   │
          │            │       │amount    │
          │            ▼       │currency  │
          │      ┌──────────┐  │method    │
          │      │ Review   │  └──────────┘
          │      │property_id
          │      │ user_id  │
          │      │ rating   │
          │      │ comment  │
          │      └──────────┘
          │
          ▼
       ┌─────────┐
       │ Location│
       │property_│
       │ id      │
       │ address │
       │ city    │
       └─────────┘
```

## Service Layer Details

### UserService
```java
public User registerUser(User user)
public Optional<User> findByEmail(String email)
public List<User> findByRole(Role role)
public User updateUser(User user)
public boolean authenticateUser(String email, String password)
```

### PropertyService
```java
public Property createProperty(Property property)
public List<Property> findAvailableProperties()
public List<Property> findPropertiesByPriceRange(Double min, Double max)
public void markAsAvailable(Long propertyId)
public void markAsUnavailable(Long propertyId)
```

### BookingService
```java
public Booking createBooking(Booking booking)
public List<Booking> findByUser(User user)
public void approveBooking(Long bookingId)
public void rejectBooking(Long bookingId)
public void cancelBooking(Long bookingId)
```

### PaymentService
```java
public Payment createPayment(Payment payment)
public List<Payment> findByUser(User user)
public void markAsCompleted(Long paymentId)
public void markAsFailed(Long paymentId)
```

### NotificationService
```java
public Notification createNotification(Notification notification)
public List<Notification> findUnreadNotifications(User user)
public void markAsRead(Long notificationId)
public void markAllAsRead(User user)
```

## View Components

### Authentication Views
- **homeView** - Registration page with Google Sign-In button
- **LoginView** - Login page with email/password

### Tenant Views
- **PropertiesListView** - Browse available properties with filters
- **BookingListView** - View rental applications and status

### Landlord Views
- **LandlordPropertyListView** - Manage properties (CRUD operations)

### Common Views
- **PaymentListView** - View payment history
- **NotificationListView** - View system notifications
- **ProfileView** - Edit user profile
- **AdminDashboardView** - Admin statistics and management

### Layout
- **MainLayout** - AppLayout with navigation drawer and header

## Data Flow Examples

### Booking Flow

```
Tenant User Interface
       │
       ▼
PropertiesListView (Browse)
       │
       ▼
Apply Button Click
       │
       ├─► BookingService.createBooking()
       │   └─► BookingRepository.save()
       │       └─► MySQL (INSERT booking)
       │
       ▼
Notification Created
       │
       ├─► NotificationService.createNotification()
       │   └─► NotificationRepository.save()
       │       └─► MySQL (INSERT notification)
       │
       ▼
Landlord Receives Alert
```

### Payment Flow

```
User Interface
   │
   ▼
PaymentListView (View)
   │
   ▼
PaymentService.getAllPayments()
   │
   ├─► PaymentRepository.findAll()
   │   └─► MySQL Query
   │
   ▼
Display Payment History
   │
   ├─► List with amounts
   ├─► Due dates
   ├─► Status (PENDING/COMPLETED/FAILED)
```

## Adding New Features

### Add a New Service

1. Create the repository interface in `src/main/java/com/RERMS/repository/`:
```java
@Repository
public interface MyRepository extends JpaRepository<MyEntity, Long> {
    // Custom queries
}
```

2. Create the service class in `src/main/java/com/RERMS/service/`:
```java
@Service
public class MyService {
    @Autowired
    private MyRepository myRepository;
    
    public MyEntity create(MyEntity entity) {
        return myRepository.save(entity);
    }
}
```

3. Inject into views as needed:
```java
@Autowired
private MyService myService;
```

### Add a New View

1. Create view class in `src/main/java/com/RERMS/view/`:
```java
@Route("my-view")
public class MyView extends VerticalLayout {
    @Autowired
    private MyService myService;
    
    public MyView() {
        // Initialize UI
    }
}
```

2. Add navigation link in `MainLayout.java`:
```java
nav.addItem(new SideNavItem("My View", MyView.class));
```

## Database Normalization

### Current Schema Status: 3NF

All tables follow Third Normal Form:
- No duplicated data
- All non-key attributes depend only on the primary key
- No transitive dependencies

### Key Relationships

- **One-to-Many**: User → Properties (one landlord, many properties)
- **Many-to-Many**: Users → Properties (through Bookings)
- **One-to-One**: Booking → Payment
- **Foreign Keys**: All relationships properly enforced

## Security Considerations

### Current Implementation
- Basic authentication with email/password
- Role-based access control (ADMIN, TENANT, LANDLORD)

### Recommended Improvements
1. **Password Security**
   - Use BCrypt for hashing
   - Implement password complexity requirements
   - Add password reset functionality

2. **Authentication**
   - Implement Spring Security
   - Add JWT tokens for API
   - Enable session management

3. **Authorization**
   - Implement @PreAuthorize annotations
   - Add method-level security
   - Role-based view access

4. **Data Protection**
   - SSL/HTTPS
   - Input validation and sanitization
   - SQL injection prevention (using JPA)
   - XSS protection

## Performance Optimization

### Implemented
- Proper indexing (defined in DATABASE_SETUP.md)
- Connection pooling (HikariCP)
- Lazy loading of relationships

### Recommended
- Implement caching (Redis)
- Pagination for large result sets
- Query optimization
- Database query analysis

## Testing Strategy

### Unit Testing (Recommended)
```java
@SpringBootTest
public class UserServiceTest {
    @Autowired
    private UserService userService;
    
    @Test
    public void testRegisterUser() {
        // Test registration logic
    }
}
```

### Integration Testing
- Test service-repository integration
- Test database transactions

### UI Testing
- Vaadin test kit for component testing
- Selenium for end-to-end testing

## Deployment Considerations

### Development
- `spring.jpa.hibernate.ddl-auto=update`
- Show SQL queries in logs

### Production
- `spring.jpa.hibernate.ddl-auto=validate`
- Disable SQL logging
- Use environment variables for credentials
- Implement proper error handling
- Enable HTTPS
- Use production-grade database

## Monitoring & Logging

### Current Logging
```properties
logging.level.root=INFO
logging.level.com.RERMS=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

### Recommended Tools
- **Application Logs**: ELK Stack (Elasticsearch, Logstash, Kibana)
- **Metrics**: Micrometer + Prometheus
- **Tracing**: Spring Cloud Sleuth + Zipkin
- **Monitoring**: Datadog or New Relic

## Maintenance Tasks

### Regular
- Review logs for errors
- Monitor database size
- Check for security updates

### Monthly
- Backup database
- Review user access logs
- Analyze system performance

### Quarterly
- Performance optimization review
- Security audit
- Update dependencies

---

**Last Updated**: June 2026  
**Version**: 0.0.1  
**Status**: Active Development

