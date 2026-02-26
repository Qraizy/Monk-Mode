import React, { useState, useEffect } from 'react';
import {
  Modal,
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
} from 'react-native';
import { supabase } from '@/lib/supabase';
import { ReasonForOpening } from '@/lib/types';
import { Clock } from 'lucide-react-native';

interface DelayModalProps {
  visible: boolean;
  appName: string;
  appId: string;
  onContinue: (reason: ReasonForOpening) => void;
  onCancel: () => void;
}

const REASONS: { value: ReasonForOpening; label: string }[] = [
  { value: 'bored', label: 'Bored' },
  { value: 'habit', label: 'Habit' },
  { value: 'work', label: 'Work' },
  { value: 'escape', label: 'Escape' },
  { value: 'social', label: 'Social' },
  { value: 'other', label: 'Other' },
];

export default function DelayModal({
  visible,
  appName,
  appId,
  onContinue,
  onCancel,
}: DelayModalProps) {
  const [countdown, setCountdown] = useState(10);
  const [selectedReason, setSelectedReason] = useState<ReasonForOpening | null>(null);

  useEffect(() => {
    if (!visible) return;

    setCountdown(10);
    setSelectedReason(null);

    const interval = setInterval(() => {
      setCountdown((prev) => {
        if (prev <= 1) {
          clearInterval(interval);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(interval);
  }, [visible]);

  const handleContinue = async () => {
    if (!selectedReason) return;

    try {
      await supabase.from('delay_logs').insert([
        {
          app_id: appId,
          app_name: appName,
          reason_selected: selectedReason,
          completed_delay: true,
        },
      ]);

      onContinue(selectedReason);
    } catch (error) {
      console.error('Error logging delay:', error);
    }
  };

  return (
    <Modal visible={visible} transparent animationType="fade">
      <View style={styles.overlay}>
        <View style={styles.container}>
          <View style={styles.countdownCircle}>
            <Clock size={40} color="#ffffff" strokeWidth={1.5} />
            <Text style={styles.countdown}>{countdown}</Text>
          </View>

          <Text style={styles.title}>WHY ARE YOU OPENING THIS?</Text>
          <Text style={styles.subtitle}>{appName}</Text>

          <View style={styles.reasonsContainer}>
            {REASONS.map((reason) => (
              <TouchableOpacity
                key={reason.value}
                style={[
                  styles.reasonButton,
                  selectedReason === reason.value && styles.reasonButtonActive,
                ]}
                onPress={() => setSelectedReason(reason.value)}
              >
                <Text
                  style={[
                    styles.reasonText,
                    selectedReason === reason.value && styles.reasonTextActive,
                  ]}
                >
                  {reason.label}
                </Text>
              </TouchableOpacity>
            ))}
          </View>

          <TouchableOpacity
            style={[
              styles.continueButton,
              (!selectedReason || countdown > 0) && styles.continueButtonDisabled,
            ]}
            onPress={handleContinue}
            disabled={!selectedReason || countdown > 0}
          >
            <Text style={styles.continueButtonText}>
              {countdown > 0 ? `CONTINUE (${countdown}s)` : 'CONTINUE'}
            </Text>
          </TouchableOpacity>

          <TouchableOpacity style={styles.cancelButton} onPress={onCancel}>
            <Text style={styles.cancelButtonText}>Close App</Text>
          </TouchableOpacity>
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
    padding: 16,
  },
  container: {
    width: '100%',
    alignItems: 'center',
    gap: 24,
  },
  countdownCircle: {
    width: 120,
    height: 120,
    borderRadius: 60,
    backgroundColor: '#1a1a1a',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 2,
    borderColor: '#ffffff',
  },
  countdown: {
    position: 'absolute',
    fontSize: 32,
    fontWeight: '700',
    color: '#ffffff',
  },
  title: {
    fontSize: 16,
    fontWeight: '700',
    color: '#ffffff',
    textAlign: 'center',
    letterSpacing: 2,
  },
  subtitle: {
    fontSize: 13,
    color: '#888888',
    fontStyle: 'italic',
  },
  reasonsContainer: {
    width: '100%',
    gap: 8,
  },
  reasonButton: {
    paddingVertical: 12,
    paddingHorizontal: 16,
    borderWidth: 1,
    borderColor: '#333333',
    borderRadius: 4,
    alignItems: 'center',
  },
  reasonButtonActive: {
    backgroundColor: '#ffffff',
    borderColor: '#ffffff',
  },
  reasonText: {
    fontSize: 13,
    fontWeight: '600',
    color: '#888888',
  },
  reasonTextActive: {
    color: '#000000',
  },
  continueButton: {
    width: '100%',
    paddingVertical: 12,
    backgroundColor: '#ffffff',
    borderRadius: 4,
    alignItems: 'center',
  },
  continueButtonDisabled: {
    backgroundColor: '#333333',
  },
  continueButtonText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#000000',
    letterSpacing: 1,
  },
  cancelButton: {
    paddingVertical: 10,
  },
  cancelButtonText: {
    fontSize: 12,
    color: '#666666',
    fontWeight: '500',
  },
});
