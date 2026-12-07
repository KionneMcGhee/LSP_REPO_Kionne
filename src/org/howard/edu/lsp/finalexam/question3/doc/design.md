# Question 3B — CRC cards

**Class:** Reservation  
**Responsibilities:** Hold one facility, one requester, and the hours for a single request as private, read-only state. Calculate the total by asking the facility for the base charge and the requester for the amount payable. Expose the details needed for the record and confirmation.  
**Collaborators:** Facility, Requester.

**Class:** Facility  
**Responsibilities:** Keep a facility name and its rate category together. Calculate the base charge for a given number of hours using the category's hourly rate.  
**Collaborators:** FacilityRate.

**Class:** FacilityRate (enum)  
**Responsibilities:** Associate CLASSROOM with $50 per hour, CONFERENCE_ROOM with $100, and AUDITORIUM with $250. Resolve a supplied facility type to its rate when constructing the facility. Reject an unsupported type with the original exception and message.  
**Collaborators:** None.

**Class:** Requester  
**Responsibilities:** Keep a requester's name, email address, and discount category together. Supply the contact details for confirmation and apply the category's multiplier to a base charge.  
**Collaborators:** RequesterRate.

**Class:** RequesterRate (enum)  
**Responsibilities:** Supply a multiplier of 0.50 for STUDENT, 0.75 for FACULTY, and 1.0 for other requester types. Resolve the incoming category when constructing the requester.  
**Collaborators:** None.

**Class:** ReservationService  
**Responsibilities:** Coordinate one request. Obtain its total once, display the confirmation summary, append the record, then issue the notification and processing timestamp in the original order. Use the same total for the summary and saved record.  
**Collaborators:** Reservation, ReservationStore, ConfirmationOutput.

**Class:** ReservationStore (interface)  
**Responsibilities:** Define the operation for appending one reservation and its calculated total to a record store.  
**Collaborators:** Reservation.

**Class:** FileReservationStore  
**Responsibilities:** Implement ReservationStore. Append one line to `reservations.txt` containing requester name, facility name, hours, and total, in that order, separated by commas. Report an I/O failure and return control to the service, preserving the supplied program's behavior.  
**Collaborators:** ReservationStore, Reservation.

**Class:** ConfirmationOutput (interface)  
**Responsibilities:** Define two output operations: display the reservation summary with its total, and announce the confirmation after the record attempt.  
**Collaborators:** Reservation.

**Class:** ConsoleConfirmationOutput  
**Responsibilities:** Implement ConfirmationOutput. Print the original confirmation heading and the labeled requester, facility, hours, and total lines. For the second operation, print the sending notice with the requester's email and the processed-at line with the current local date and time. Obtain time from a supplied clock, using the system's local zone in normal operation.  
**Collaborators:** ConfirmationOutput, Reservation, java.time.Clock.
