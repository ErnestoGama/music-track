import React, { createContext, useContext, useState, ReactNode } from 'react';
import type { Credentials } from '../types';

interface AuthContextType {
  credentials: Credentials;
  saveCredentials: (username: string, password: string) => void;
  clearCredentials: () => void;
  hasCredentials: () => boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [credentials, setCredentials] = useState<Credentials>(() => {
    const saved = localStorage.getItem('authCredentials');
    return saved ? JSON.parse(saved) : { username: '', password: '' };
  });

  const saveCredentials = (username: string, password: string) => {
    const creds = { username, password };
    setCredentials(creds);
    localStorage.setItem('authCredentials', JSON.stringify(creds));
  };

  const clearCredentials = () => {
    setCredentials({ username: '', password: '' });
    localStorage.removeItem('authCredentials');
  };

  const hasCredentials = (): boolean => {
    return !!(credentials.username && credentials.password);
  };

  return (
    <AuthContext.Provider value={{ 
      credentials, 
      saveCredentials, 
      clearCredentials,
      hasCredentials 
    }}>
      {children}
    </AuthContext.Provider>
  );
};