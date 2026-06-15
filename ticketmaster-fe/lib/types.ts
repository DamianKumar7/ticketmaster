export type UserRole = "CLIENT" | "ORGANIZER" | "ADMIN";

export type User = {
  id: string;
  fullName: string;
  email: string;
  phoneNumber: string;
  role: UserRole;
};

export type EventSummary = {
  eventId: string;
  venueId: string;
  performerId: string;
  organizerId: string;
  eventName: string;
  eventDescription: string;
  startDate: string;
  endDate: string;
};

export type Venue = {
  id: string;
  name: string;
  address: string;
  seatMapJson: string;
};

export type Performer = {
  id: string;
  name: string;
  description: string;
  imageUrl: string;
};

export type Seat = {
  id: string;
  venueId: string;
  section: string;
  rowName: string;
  seatNumber: string;
  seatType: string;
};

export type TicketStatus = "AVAILABLE" | "RESERVED" | "BOOKED" | "CANCELLED";

export type Ticket = {
  id: string;
  eventId: string;
  seatId: string;
  price: number;
  status: TicketStatus;
};

export type ReservationResponse = {
  reservationId: string | null;
  status: string | null;
  error: string | null;
  message: string;
  checkoutUrl: string;
};
