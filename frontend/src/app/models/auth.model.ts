export interface LoginRequest {
  username?: string;
  password?: string;
}

export interface RegisterRequest {
  username?: string;
  email?: string;
  password?: string;
}

export interface AuthResponse {
  token?: string;
  username?: string;
  email?: string;
}

export interface AppResponseAuthResponse {
  status?: string;
  message?: string;
  data?: AuthResponse;
}
