# Channel Manager Backend

A Spring Boot backend application that acts as a channel manager, connecting your Property Management System (PMS) to multiple Online Travel Agencies (OTAs): Booking.com, Agoda, and Goibibo.

## Features

- **Multi-OTA Integration**: Seamlessly connect to Booking.com, Agoda, and Goibibo
- **Inventory Management**: Synchronize room availability across all channels
- **Rate Management**: Manage and sync pricing across multiple OTAs
- **Booking Management**: Fetch and manage bookings from all connected channels
- **Automated Synchronization**: Scheduled tasks for automatic data sync
- **Room Mapping**: Map PMS rooms to OTA-specific room types
- **Sync Logging**: Track all synchronization activities

## Technology Stack

- **Java 17**
- **Spring Boot 3.5.7**
- **Spring Data JPA**
- **H2 Database** (can be switched to PostgreSQL for production)
- **Lombok**
- **REST API**

## Project Structure

```
src/main/java/com/klm/channel/manger/
├── config/          # Configuration classes
├── controller/      # REST controllers
├── dto/            # Data Transfer Objects
├── entity/         # JPA entities
├── exception/      # Exception handlers
├── model/          # Enums and models
├── repository/     # Data repositories
├── scheduler/      # Scheduled tasks
└── service/        # Business logic services
    └── impl/       # Service implementations
```

## API Endpoints

### Properties
- `POST /api/v1/pms/properties` - Create a property
- `GET /api/v1/pms/properties/{pmsPropertyId}` - Get property by PMS ID
- `GET /api/v1/pms/properties` - Get all properties

### Rooms
- `POST /api/v1/pms/rooms` - Create a room
- `GET /api/v1/pms/properties/{pmsPropertyId}/rooms` - Get rooms by property

### Availability
- `POST /api/v1/pms/availability` - Update availability
- `POST /api/v1/pms/availability/bulk` - Bulk update availability

### Rates
- `POST /api/v1/pms/rates` - Update rate
- `POST /api/v1/pms/rates/bulk` - Bulk update rates

### Synchronization
- `POST /api/v1/pms/sync?propertyId={id}&roomId={id}&startDate={date}&endDate={date}&syncType={AVAILABILITY|RATE|FULL}` - Sync to all channels
- `POST /api/v1/pms/bookings/fetch?propertyId={id}&startDate={date}&endDate={date}` - Fetch bookings from all channels

### OTA Configuration
- `POST /api/v1/pms/ota-credentials` - Save OTA credentials
- `POST /api/v1/pms/room-mappings` - Create room mapping

### Bookings
- `GET /api/v1/pms/bookings?propertyId={id}&roomId={id}` - Get bookings

## Configuration

Update `application.properties` with actual OTA API endpoints and credentials:

```properties
booking.com.api.url=https://api.booking.com/v2
agoda.api.url=https://api.agoda.com/v1
goibibo.api.url=https://api.goibibo.com/hotel
```

## OTA Integration Setup

### Booking.com
1. Register as a Booking.com partner
2. Obtain API credentials (API Key, Access Token)
3. Configure property in Booking.com system
4. Create room mappings between PMS and Booking.com room types

### Agoda
1. Register as an Agoda partner
2. Obtain API credentials (API Key, API Secret)
3. Configure property in Agoda system
4. Create room mappings between PMS and Agoda room types

### Goibibo
1. Register as a Goibibo partner
2. Obtain API credentials (App ID, App Key)
3. Configure property in Goibibo system
4. Create room mappings between PMS and Goibibo room types

## Scheduled Tasks

The application includes automatic synchronization:
- **Availability & Rates Sync**: Every hour (full sync for next 365 days)
- **Availability Updates**: Every 15 minutes (90-day window)
- **Booking Fetch**: Every 15 minutes

## Database

By default, the application uses H2 in-memory database. For production, update `application.properties` to use PostgreSQL:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/channelmanager
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

## Running the Application

1. Ensure Java 17 is installed
2. Run: `mvn spring-boot:run`
3. Access H2 Console: http://localhost:8080/h2-console
4. API Base URL: http://localhost:8080/api/v1/pms

## Important Notes

- **API Endpoints**: The OTA service implementations use placeholder API endpoints. You need to update these with actual API endpoints from each OTA's documentation.
- **Authentication**: Implement proper OAuth/token refresh mechanisms as per each OTA's requirements.
- **Error Handling**: Enhance error handling based on actual API response structures.
- **Booking Parsing**: Implement proper parsing logic for booking responses from each OTA.

## Next Steps

1. Obtain actual API credentials from each OTA
2. Update API endpoints in service implementations
3. Implement proper authentication/token refresh
4. Add comprehensive error handling
5. Implement booking response parsing
6. Add unit and integration tests
7. Configure production database

