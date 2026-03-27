import axios from 'axios';

export const extractErrorMessage = (error: unknown, fallback: string) => {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data;
    if (typeof data === 'string' && data.trim()) {
      return data;
    }
    if (data && typeof data === 'object') {
      if ('message' in data && typeof data.message === 'string' && data.message.trim()) {
        return data.message;
      }
      const firstEntry = Object.entries(data).find(([, value]) => typeof value === 'string' && value.trim());
      if (firstEntry) {
        return `${firstEntry[0]}: ${firstEntry[1]}`;
      }
    }
  }

  if (error instanceof Error && error.message.trim()) {
    return error.message;
  }

  return fallback;
};
