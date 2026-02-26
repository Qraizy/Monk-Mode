import React, { useState } from 'react';
import {
  Modal,
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
} from 'react-native';
import { supabase } from '@/lib/supabase';
import { getTodayDate, calculateScreenTimeToday } from '@/lib/utils';
import { CheckCircle, X } from 'lucide-react-native';

interface ReflectionModalProps {
  visible: boolean;
  screenTimeMinutes: number;
  topApps: string[];
  overrideCount: number;
  onClose: () => void;
}

export default function ReflectionModal({
  visible,
  screenTimeMinutes,
  topApps,
  overrideCount,
  onClose,
}: ReflectionModalProps) {
  const [answered, setAnswered] = useState(false);
  const [answer, setAnswer] = useState<boolean | null>(null);

  const handleAnswer = async (isAligned: boolean) => {
    try {
      const today = getTodayDate();

      const { data: existing } = await supabase
        .from('daily_reflections')
        .select('*')
        .eq('reflection_date', today)
        .maybeSingle();

      if (existing) {
        await supabase
          .from('daily_reflections')
          .update({
            reflection_answer: isAligned,
          })
          .eq('id', existing.id);
      } else {
        await supabase.from('daily_reflections').insert([
          {
            reflection_date: today,
            total_screen_time_minutes: screenTimeMinutes,
            reflection_answer: isAligned,
            top_apps: topApps,
            override_count: overrideCount,
          },
        ]);
      }

      setAnswer(isAligned);
      setAnswered(true);
    } catch (error) {
      console.error('Error saving reflection:', error);
    }
  };

  return (
    <Modal visible={visible} transparent animationType="fade">
      <View style={styles.overlay}>
        <View style={styles.container}>
          {!answered ? (
            <>
              <Text style={styles.title}>DAILY REFLECTION</Text>

              <View style={styles.statsBox}>
                <View style={styles.stat}>
                  <Text style={styles.statLabel}>Screen Time</Text>
                  <Text style={styles.statValue}>
                    {Math.round(screenTimeMinutes)}m
                  </Text>
                </View>
                <View style={styles.stat}>
                  <Text style={styles.statLabel}>Overrides</Text>
                  <Text style={styles.statValue}>{overrideCount}</Text>
                </View>
              </View>

              <Text style={styles.question}>
                Did your usage align with your goals?
              </Text>

              <View style={styles.buttonsContainer}>
                <TouchableOpacity
                  style={[styles.button, styles.yesButton]}
                  onPress={() => handleAnswer(true)}
                >
                  <Text style={styles.yesButtonText}>YES</Text>
                </TouchableOpacity>
                <TouchableOpacity
                  style={[styles.button, styles.noButton]}
                  onPress={() => handleAnswer(false)}
                >
                  <Text style={styles.noButtonText}>NO</Text>
                </TouchableOpacity>
              </View>
            </>
          ) : (
            <>
              <CheckCircle size={48} color="#ffffff" strokeWidth={1.5} />
              <Text style={styles.thankYouTitle}>REFLECTION SAVED</Text>
              <Text style={styles.thankYouText}>
                {answer
                  ? 'Great work staying on track!'
                  : 'Tomorrow is a new day. Keep improving.'}
              </Text>
              <TouchableOpacity style={styles.doneButton} onPress={onClose}>
                <Text style={styles.doneButtonText}>CLOSE</Text>
              </TouchableOpacity>
            </>
          )}
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(0, 0, 0, 0.95)',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 24,
  },
  container: {
    width: '100%',
    alignItems: 'center',
    gap: 20,
  },
  title: {
    fontSize: 18,
    fontWeight: '700',
    color: '#ffffff',
    letterSpacing: 2,
  },
  statsBox: {
    width: '100%',
    flexDirection: 'row',
    gap: 16,
  },
  stat: {
    flex: 1,
    backgroundColor: '#1a1a1a',
    padding: 12,
    borderRadius: 6,
    alignItems: 'center',
  },
  statLabel: {
    fontSize: 11,
    color: '#888888',
    fontWeight: '600',
    marginBottom: 6,
    letterSpacing: 1,
  },
  statValue: {
    fontSize: 16,
    fontWeight: '700',
    color: '#ffffff',
  },
  question: {
    fontSize: 14,
    fontWeight: '600',
    color: '#ffffff',
    textAlign: 'center',
    marginVertical: 8,
  },
  buttonsContainer: {
    width: '100%',
    flexDirection: 'row',
    gap: 12,
  },
  button: {
    flex: 1,
    paddingVertical: 12,
    borderRadius: 4,
    alignItems: 'center',
  },
  yesButton: {
    backgroundColor: '#ffffff',
  },
  noButton: {
    backgroundColor: '#333333',
    borderWidth: 1,
    borderColor: '#555555',
  },
  yesButtonText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#000000',
    letterSpacing: 1,
  },
  noButtonText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#ffffff',
    letterSpacing: 1,
  },
  thankYouTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: '#ffffff',
    letterSpacing: 1,
  },
  thankYouText: {
    fontSize: 13,
    color: '#888888',
    textAlign: 'center',
    lineHeight: 20,
  },
  doneButton: {
    backgroundColor: '#ffffff',
    paddingVertical: 12,
    paddingHorizontal: 32,
    borderRadius: 4,
    marginTop: 8,
  },
  doneButtonText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#000000',
    letterSpacing: 1,
  },
});
