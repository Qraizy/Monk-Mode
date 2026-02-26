export const formatMinutes = (minutes: number): string => {
  if (minutes < 60) {
    return `${minutes}m`;
  }
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  return `${hours}h ${mins}m`;
};

export const formatTime = (date: Date): string => {
  return date.toLocaleTimeString('en-US', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: true,
  });
};

export const getTimeUntilMidnight = (): number => {
  const now = new Date();
  const tomorrow = new Date(now);
  tomorrow.setDate(tomorrow.getDate() + 1);
  tomorrow.setHours(0, 0, 0, 0);
  return Math.floor((tomorrow.getTime() - now.getTime()) / 1000);
};

export const generateRandomCode = (length: number = 6): string => {
  const chars = '0123456789';
  let code = '';
  for (let i = 0; i < length; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return code;
};

export const getTodayDate = (): string => {
  const today = new Date();
  return today.toISOString().split('T')[0];
};

export const getWeekStartDate = (): string => {
  const now = new Date();
  const dayOfWeek = now.getDay();
  const diff = now.getDate() - dayOfWeek;
  const weekStart = new Date(now.setDate(diff));
  return weekStart.toISOString().split('T')[0];
};

export const parseJSON = <T>(json: string, fallback: T): T => {
  try {
    return JSON.parse(json);
  } catch {
    return fallback;
  }
};

export const isTimeToRefresh = (lastCheck: number): boolean => {
  const now = Date.now();
  const diff = now - lastCheck;
  return diff > 60000;
};

export const calculateScreenTimeToday = (logs: any[]): number => {
  return logs.reduce((total, log) => total + log.seconds_used, 0) / 60;
};

export const getMostUsedApps = (logs: any[], limit: number = 3): string[] => {
  const appTotals: { [key: string]: number } = {};
  logs.forEach((log) => {
    if (!appTotals[log.app_name]) {
      appTotals[log.app_name] = 0;
    }
    appTotals[log.app_name] += log.seconds_used;
  });

  return Object.entries(appTotals)
    .sort((a, b) => b[1] - a[1])
    .slice(0, limit)
    .map(([app]) => app);
};
