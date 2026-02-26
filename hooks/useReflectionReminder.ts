import { useEffect, useCallback } from 'react';
import { supabase } from '@/lib/supabase';
import { getTodayDate } from '@/lib/utils';

export const useReflectionReminder = () => {
  const checkReflectionStatus = useCallback(async (): Promise<boolean> => {
    try {
      const today = getTodayDate();
      const { data } = await supabase
        .from('daily_reflections')
        .select('*')
        .eq('reflection_date', today)
        .maybeSingle();

      return !data || data.reflection_answer === null;
    } catch (error) {
      console.error('Error checking reflection status:', error);
      return false;
    }
  }, []);

  return { checkReflectionStatus };
};
