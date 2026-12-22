export interface User {
  id: number;
  name: string;
  email: string;
  bio: string | null;
  city: string | null;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export type Status =
  | "PENDING"
  | "ACCEPTED"
  | "REJECTED"
  | "ACTIVE"
  | "COMPLETED"
  | "SCHEDULED"
  | "DONE"
  | "CANCELLED";
