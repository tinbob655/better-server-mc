import { createContext, useContext } from 'react';
import type {Permission} from "../../types/permission.ts";
import type {AccountRequest, ChangePasswordRequest, ChangePermissionRequest, NewAccountRequest} from "../../types/auth";
import type {CredentialResponse} from "@react-oauth/google";

export interface AuthUser {
    username: string;
    maxPermission: Permission;
    googleUser: boolean;
}

export interface AuthContextValue {
    user: AuthUser | null;
    isAuthenticated: boolean;
    isLoading: boolean;

    googleLogin: (googleInfo: CredentialResponse, discordTicket: string | null) => Promise<void>;
    register: (request: NewAccountRequest) => Promise<{success: boolean, error?: string}>;
    login: (request: AccountRequest) => Promise<boolean>;
    logout: () => Promise<void>;
    hasPermission: (permission: Permission) => boolean;
    changePassword: (request: ChangePasswordRequest) => Promise<void>;
    changePermission: (username: string, request: ChangePermissionRequest) => Promise<void>;
    updateProfilePicture: (file: File) => Promise<void>;
    deleteUser: (username: string) => Promise<void>;
}

export const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function useAuth(): AuthContextValue {
    const context = useContext(AuthContext);
    if (!context) throw new Error('useAuth must be used within an AuthProvider');
    return context;
}