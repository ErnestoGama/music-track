import axios from 'axios';
import type { TrackMetadata } from '../types';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const createAuthHeader = (username: string, password: string) => {
  const credentials = btoa(`${username}:${password}`);
  return { Authorization: `Basic ${credentials}` };
};

export const createTrack = async (
  isrc: string,
  username: string,
  password: string
): Promise<TrackMetadata> => {
  try {
    const response = await axios.post<TrackMetadata>(
      `${API_BASE_URL}/codechallenge/createTrack`,
      null,
      {
        params: { isrc },
        headers: createAuthHeader(username, password),
      }
    );
    return response.data;
  } catch (error) {
    throw handleApiError(error);
  }
};

export const getTrackMetadata = async (
  isrc: string,
  username: string,
  password: string
): Promise<TrackMetadata> => {
  try {
    const response = await axios.get<TrackMetadata>(
      `${API_BASE_URL}/codechallenge/getTrackMetadata`,
      {
        params: { isrc },
        headers: createAuthHeader(username, password),
      }
    );
    return response.data;
  } catch (error) {
    throw handleApiError(error);
  }
};

export const getCoverImageUrl = (isrc: string): string => {
  return `${API_BASE_URL}/codechallenge/getCover?isrc=${isrc}`;
};

const handleApiError = (error: unknown): Error => {
  if (axios.isAxiosError(error)) {
    if (error.response) {
      const message = error.response.data?.message || error.response.statusText;
      const status = error.response.status;
      
      if (status === 401) {
        return new Error('Invalid username or password');
      } else if (status === 404) {
        return new Error('Track not found');
      } else if (status === 409) {
        return new Error('Track already exists');
      } else {
        return new Error(message || 'An error occurred');
      }
    } else if (error.request) {
      return new Error('Unable to connect to server. Please check if the backend is running.');
    }
  }
  return new Error('An unexpected error occurred');
};