# Booking Flow: Agoda → Booking.com Availability Update

## Current Flow (Before Fix)

When a booking happens in Agoda, here's what currently happens:

1. **Booking Occurs in Agoda** → Customer books a room through Agoda
2. **Scheduled Task Runs** (every 15 minutes) → `SyncScheduler.fetchBookings()` 
3. **Fetch Booking** → `ChannelManagerService.fetchBookingsFromAllChannels()` calls `AgodaService.fetchBookings()`
4. **Save Booking** → Booking is saved to database
5. **❌ MISSING**: Availability is NOT automatically decremented
6. **❌ MISSING**: Updated availability is NOT synced to Booking.com

**Problem**: Booking.com still shows the room as available even though it's booked on Agoda!

## Fixed Flow (After Enhancement)

When a booking happens in Agoda, here's the complete flow:

### Step-by-Step Flow Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│ 1. Booking Occurs in Agoda                                          │
│    Customer books 2 rooms for Dec 2-4                               │
└────────────────────┬────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 2. Scheduled Task Runs (every 15 min)                               │
│    SyncScheduler.fetchBookings()                                    │
└────────────────────┬────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 3. Fetch New Bookings                                               │
│    ChannelManagerService.fetchBookingsFromAllChannels()             │
│    → Calls AgodaService.fetchBookings()                             │
└────────────────────┬────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 4. Save Booking to Database                                         │
│    bookingRepository.save(booking)                                  │
│    Booking: 2 rooms, Dec 2-4, Status: CONFIRMED                    │
└────────────────────┬────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 5. Update Availability in Database                                  │
│    updateAvailabilityForBooking(booking)                            │
│    • For each date (Dec 2, 3, 4):                                  │
│      - Find availability record                                     │
│      - Decrement availableRooms by 2                                │
│      - Save updated availability                                    │
│    Result: Dec 2-4 now shows 3 available (was 5)                   │
└────────────────────┬────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 6. Sync to Other Channels                                           │
│    syncAvailabilityToOtherChannels(booking, AGODA)                  │
│    • For each OTHER channel (Booking.com, Goibibo):                │
│      - Get OTA credentials                                          │
│      - Call OtaService.syncAvailability()                           │
│      - Push updated availability to OTA API                         │
└────────────────────┬────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 7. All Channels Updated                                             │
│    ✅ Agoda: Already updated (booking source)                       │
│    ✅ Booking.com: Now shows 3 available                            │
│    ✅ Goibibo: Now shows 3 available                                │
│    ✅ Database: Consistent across all channels                      │
└─────────────────────────────────────────────────────────────────────┘
```

## Example Scenario

### Initial State
- **Room**: Deluxe Suite
- **Total Rooms**: 5
- **Availability Dec 1-5**: 5 available
- **Booking.com**: Shows 5 available
- **Agoda**: Shows 5 available
- **Goibibo**: Shows 5 available

### Booking Happens
- Customer books **2 rooms** on **Agoda** for **Dec 2-4**

### After Processing (Automatic)
1. **Database Updated**:
   - Dec 2: 5 → 3 available
   - Dec 3: 5 → 3 available
   - Dec 4: 5 → 3 available

2. **Agoda**: Already updated (booking happened there directly)

3. **Booking.com**: Automatically updated via API sync
   - Dec 2-4 now shows 3 available

4. **Goibibo**: Automatically updated via API sync
   - Dec 2-4 now shows 3 available

### Result
✅ **No double-booking possible** - All channels show consistent availability

## Cancellation Flow

When a booking is cancelled, the reverse happens:

1. **Cancellation Detected** → Booking status changes to CANCELLED
2. **Increment Availability** → `updateAvailabilityForCancellation()` increments available rooms
3. **Sync to All Channels** → Updated availability pushed to all OTAs

## Implementation Details

### Key Methods

1. **`fetchBookingsFromAllChannels()`**
   - Fetches bookings from all active OTAs
   - For each new booking:
     - Saves booking to database
     - Calls `updateAvailabilityForBooking()`
     - Calls `syncAvailabilityToOtherChannels()`

2. **`updateAvailabilityForBooking(Booking booking)`**
   - Iterates through each date from checkIn to checkOut
   - Decrements `availableRooms` by `numberOfRooms`
   - Creates availability records if they don't exist
   - Handles edge cases (negative availability)

3. **`syncAvailabilityToOtherChannels(Booking booking, ChannelType source)`**
   - Gets all active OTA credentials for the property
   - Skips the source channel (don't sync back to origin)
   - For each other channel:
     - Calls `OtaService.syncAvailability()`
     - Pushes updated availability to OTA API

4. **`updateAvailabilityForCancellation(Booking booking)`**
   - Increments availability when booking is cancelled
   - Ensures availability doesn't exceed total rooms

## Timing Considerations

- **Scheduled Sync**: Runs every 15 minutes
- **Real-time**: For immediate updates, call the sync endpoint manually
- **Manual Sync**: `POST /api/v1/pms/bookings/fetch` triggers immediate sync

## Error Handling

- If sync to one channel fails, others still get updated
- Logs errors for retry/debugging
- Availability update happens first (ensures database consistency)
- Channel sync failures don't rollback availability updates

