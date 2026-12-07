# Question 3C — Justification

A change in the classroom rate has one owner, FacilityRate. A change in the faculty discount belongs to RequesterRate. Reservation composes the two calculations in the original order. For example, a faculty member reserving a conference room for two hours pays $150: Facility calculates a $200 base charge and Requester applies the 0.75 multiplier. ReservationService receives that total once and passes it to both output operations that need it. The service never inspects a facility or requester type.

Putting the hours, facility, and requester in one Reservation also gives the workflow a stable set of details. A second request gets a separate Reservation. The first request's hours and contact information stay together while its summary and record are produced.

The CRC cards give the service two explicit dependencies, ReservationStore and ConfirmationOutput. Changing the file layout affects FileReservationStore. Changing the displayed labels affects ConsoleConfirmationOutput. A service test can use a recording store and output object to check the order of summary, storage attempt, and notification without touching a file. Separately, a console-output test can supply a fixed Clock and verify the timestamp. The production implementations still append the record and print the same messages in the same order.
