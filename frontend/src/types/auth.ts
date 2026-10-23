export type Role = "adopter" | "dog";

export type RegisterRequest = {
  email: string;
  password: string;
  name: string;
  role: Role;
};

export type LoginRequest = {
  email: string;
  password: string;
};

export type Me = {
  id: number;
  name: string;
  pictureUrl: string | null;
  email: string;
  role: Role;
  profileComplete: boolean;
};