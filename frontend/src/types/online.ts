// What GET /users/{id}/online and /user/queue/online send (see docs/api.md).
export type UserOnline = {
  id: number;
  online: boolean;
};