# Real Estate Rental Management System (RERMS)

## Project Overview

RERMS is a web-based Real Estate Rental Management System designed specifically for the Tanzanian market. It digitalizes and automates property rental operations by providing a centralized platform for landlords, tenants, and administrators.

## Key Features

### For Tenants
- Browse available rental properties with filters (price range, location, type)
- Submit rental applications for properties
- Track application status in real-time
- View payment history and due dates
- Receive notifications about lease expiration and payment reminders
- Manage user profile and preferences

### For Landlords
- List and manage rental properties
- View and manage rental applications from tenants
- Track payments received
- Send notifications to tenants
- Monitor property availability

### For Administrators
- Manage all system users (create, view, delete)
- Monitor all properties and bookings
- Generate system reports
- View system statistics and analytics
- Handle dispute resolution

## Technology Stack

- **Backend**: Java 21 with Spring Boot 3.5.14
- **Frontend**: Vaadin 24.10.4 (Web Components)
- **Database**: MySQL 8.4.1
- **Build Tool**: Maven
- **ORM**: Spring Data JPA with Hibernate
- **Authentication**: Custom (Email/Password)

## Project Structure

```
src/main/
├── java/com/RERMS/
│   ├── model/           # Data models (User, Property, Booking, etc.)
│   ├── repository/      # Spring Data JPA interfaces
│   ├── service/         # Business logic layer
│   ├── view/            # Vaadin UI components
│   ├── controller/      # REST endpoints (if needed)
│   └── RermsApplication.java  # Main Spring Boot app
└── resources/
    └── application.properties  # Configuration
```

## Database Models

### Core Entities

1. **User** - Represents system users (Tenant, Landlord, Admin)
2. **Property** - Represents rental properties
3. **Booking** - Rental applications/reservations
4. **Payment** - Payment transactions
5. **Notification** - System notifications
6. **Review** - Property reviews and ratings
7. **Location** - Geographic location of properties
8. **PropertyImage** - Images associated with properties

## Installation & Setup

### Prerequisites
- Java 21 or higher
- MySQL 8.x
- Maven 3.6+

### Step 1: Clone the Project
```bash
git clone <repository-url>
cd RERMs
```

### Step 2: Database Setup
Create a MySQL database:
```sql
CREATE DATABASE Rerms;
CREATE USER 'Rerms'@'localhost' IDENTIFIED BY 'Rerms123';
GRANT ALL PRIVILEGES ON Rerms.* TO 'Rerms'@'localhost';
FLUSH PRIVILEGES;
```

### Step 3: Configure Database Connection
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/Rerms
spring.datasource.username=Rerms
spring.datasource.password=Rerms123
```

### Step 4: Run the Application
```bash
./mvnw spring-boot:run
```

Or build and run:
```bash
./mvnw clean package
java -jar target/RERMS-0.0.1-SNAPSHOT.jar
```

The application will be available at: `http://localhost:8080`

## Views & Routes

### User Routes
- `/` - Home/Registration page
- `/login` - Login page
- `/profile` - User profile management
- `/notifications` - View notifications

### Tenant Routes
- `/properties` - Browse available properties
- `/bookings` - View rental applications

### Landlord Routes
- `/landlord-properties` - Manage properties
- `/payments` - View payment history

### Admin Routes
- `/admin` - Admin dashboard

## API Endpoints (Future REST API)

The project is structured to support REST endpoints through the controller package. Future versions can extend:

- `POST /api/users/register` - Register new user
- `POST /api/users/login` - User login
- `GET /api/properties` - List available properties
- `POST /api/bookings` - Create booking
- `GET /api/payments` - Get user payments
- `GET /api/notifications` - Get notifications

## Validation Rules

### Form Validation
1. **Required Fields**: All input fields must be filled before submission
2. **Email Validation**: Valid email format required
3. **Phone Number**: Valid phone number required
4. **Password Requirements**:
   - Minimum 8 characters (recommended)
   - Passwords must match when confirming

### Booking Validation
- User cannot book same property twice
- Start date must be before finish date
- Property must be marked as available

### Payment Validation
- Amount must be greater than 0
- Due date must be in the future

## Enum Types

### Role
- ADMIN - Administrator access
- TENANT - Tenant (renter) access
- LANDLORD - Property owner access

### BookingStatus
- PENDING - Application submitted, awaiting response
- APPROVED - Application approved by landlord
- REJECTED - Application rejected by landlord
- CANCELLED - Booking cancelled

### TransactionStatus
- PENDING - Payment pending
- COMPLETED - Payment received
- FAILED - Payment failed

### NotificationStatus
- UNREAD - Notification not viewed
- READ - Notification viewed

## Service Layer

The project follows a clean service layer architecture:

- **UserService** - User management and authentication
- **PropertyService** - Property CRUD operations
- **BookingService** - Booking/application management
- **PaymentService** - Payment tracking
- **NotificationService** - Notification management
- **ReviewService** - Property reviews

All services implement business logic including:
- Validation
- Authorization
- Status tracking
- Data filtering

## Frontend Styling

The application uses a pale blue color scheme:
- Primary Background: `#e6f8ff` to `#cfeffd` (pale blue gradient)
- Primary Buttons: Green gradient for positive actions
- Secondary Buttons: Gray for neutral actions
- Warning/Delete: Red for destructive actions

## Error Handling

### Validation Errors
- Form fields highlight when empty on submit
- Specific error messages guide users to fill required fields
- Focus automatically moves to first empty field

### Application Errors
- 404 Not Found - Resource not available
- 400 Bad Request - Invalid input
- 401 Unauthorized - Authentication required
- 403 Forbidden - Insufficient permissions
- 500 Server Error - System error

## Security Considerations

**Current Implementation:**
- Basic email/password authentication
- Password stored in database (should be hashed in production)

**Recommended for Production:**
- Implement password hashing (BCrypt)
- Add Spring Security configuration
- Implement JWT token-based authentication
- Add role-based access control (RBAC)
- Enable HTTPS
- Implement CSRF protection
- Add input sanitization

## Testing

### Manual Testing Checklist

#### Registration/Login
- [ ] Register as TENANT with valid data
- [ ] Register as LANDLORD with valid data
- [ ] Register as ADMIN with valid data
- [ ] Login with correct credentials
- [ ] Login with incorrect password fails
- [ ] Login with non-existent email fails
- [ ] All form fields show validation errors when empty

#### Property Management (Landlord)
- [ ] Add new property with valid data
- [ ] Edit property details
- [ ] Delete property
- [ ] Property appears on tenant browse page
- [ ] Unavailable properties don't show to tenants

#### Property Browsing (Tenant)
- [ ] View all available properties
- [ ] Filter by price range
- [ ] Submit rental application
- [ ] Track application status

#### Payments
- [ ] View payment history
- [ ] Payment status shows correctly
- [ ] Due date displays correctly

#### Notifications
- [ ] Receive notifications about bookings
- [ ] Mark notifications as read
- [ ] Notifications disappear after action

## Future Enhancements

1. **Payment Integration**
   - M-Pesa integration for mobile money
   - Online payment gateway integration
   - Payment receipts

2. **Advanced Search**
   - Geographic map view
   - Advanced filtering options
   - Saved searches

3. **Communication**
   - In-app messaging between tenants and landlords
   - Email notifications
   - SMS alerts

4. **Analytics**
   - Property occupancy rates
   - Revenue reports
   - User demographics

5. **Security**
   - Two-factor authentication
   - Google/Facebook OAuth integration
   - Document verification

6. **Mobile App**
   - Native mobile application
   - Push notifications
   - Offline access

## Support & Contact

For issues, questions, or feature requests, please contact the development team.

## License

This project is developed for educational and commercial use.

---

**Version**: 0.0.1-SNAPSHOT  
**Last Updated**: June 2026  
**Development Status**: Active Development

