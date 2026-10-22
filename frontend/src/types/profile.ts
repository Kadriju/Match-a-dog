import type { AdopterBio, AdopterBioUpdate } from "./adopter";
import type { DogBio, DogBioUpdate } from "./dog";
import type { Country } from "./values";

// "About me" part (GET /me/profile).
export type Profile = {
  id: number;
  aboutMe: string | null;
  country: Country | null;
  city: string | null;
};

export type ProfileUpdate = {
  aboutMe: string | null;
  country: Country | null;
  city: string | null;
};

// The bio is either an adopter's or a dog's, depending on the role.
export type Bio = AdopterBio | DogBio;
export type BioUpdate = AdopterBioUpdate | DogBioUpdate;
