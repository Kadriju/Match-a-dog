// What GET /users/{id} returns (see docs/api.md).
export type UserSummary = {
  id: number;
  name: string;
  pictureUrl: string | null;
};