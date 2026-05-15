import { format } from 'date-fns';

export function getTodayDateString() {
  // Use a fixed date for prototype assuming the manager has created it recently
  // or use the actual today's date
  return format(new Date(), 'yyyy-MM-dd');
}
