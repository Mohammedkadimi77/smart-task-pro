export interface CountdownInfo {
  isPast: boolean;
  urgency: 'past' | 'urgent' | 'soon' | 'normal';
  days: number;
  hours: number;
  minutes: number;
  seconds: number;
  label: string;
}

export function computeCountdown(eventDateIso: string, nowMs: number): CountdownInfo {
  const targetMs = new Date(eventDateIso).getTime();
  const diffSeconds = Math.floor((targetMs - nowMs) / 1000);
  const isPast = diffSeconds < 0;
  const absSeconds = Math.abs(diffSeconds);

  const days = Math.floor(absSeconds / 86400);
  const hours = Math.floor((absSeconds % 86400) / 3600);
  const minutes = Math.floor((absSeconds % 3600) / 60);
  const seconds = absSeconds % 60;

  const pad = (n: number) => n.toString().padStart(2, '0');
  const timePart = `${pad(hours)}h ${pad(minutes)}m ${pad(seconds)}s`;
  const durationText = days > 0 ? `${days}j ${timePart}` : timePart;

  let urgency: CountdownInfo['urgency'] = 'normal';
  if (isPast) {
    urgency = 'past';
  } else if (diffSeconds <= 86400) {
    urgency = 'urgent';
  } else if (diffSeconds <= 7 * 86400) {
    urgency = 'soon';
  }

  const label = isPast ? `Passé depuis ${durationText}` : `Dans ${durationText}`;
  return { isPast, urgency, days, hours, minutes, seconds, label };
}
