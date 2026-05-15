import React, { useEffect, useState } from 'react';
import { doc, runTransaction, onSnapshot, collection, query, where } from 'firebase/firestore';
import { db, handleFirestoreError, OperationType } from '../firebase';
import { getTodayDateString } from '../lib/date';
import { motion, AnimatePresence } from 'motion/react';
import { cn } from '../lib/utils';
import { X, Check } from 'lucide-react';

export function SeatMapScreen() {
  const [seats, setSeats] = useState<Record<string, any>>({});
  const [loading, setLoading] = useState(true);
  const [selectedSeat, setSelectedSeat] = useState<string | null>(null);
  const [bookingName, setBookingName] = useState('');
  const [bookingLoading, setBookingLoading] = useState(false);
  const [errorToast, setErrorToast] = useState<string | null>(null);
  const [successToast, setSuccessToast] = useState<string | null>(null);

  useEffect(() => {
    const today = getTodayDateString();
    const q = query(collection(db, 'seats'), where('date', '==', today));
    
    const unsubscribe = onSnapshot(q, (snapshot) => {
      const seatsData: Record<string, any> = {};
      snapshot.forEach(doc => {
        seatsData[doc.id] = { id: doc.id, ...doc.data() };
      });
      setSeats(seatsData);
      setLoading(false);
    }, (error) => {
      handleFirestoreError(error, OperationType.LIST, 'seats');
      setLoading(false);
    });

    return () => unsubscribe();
  }, []);

  const handleBookSeat = async () => {
    if (!selectedSeat || !bookingName.trim()) return;
    setBookingLoading(true);
    
    try {
      const seatRef = doc(db, 'seats', selectedSeat);
      await runTransaction(db, async (transaction) => {
        const sfDoc = await transaction.get(seatRef);
        if (!sfDoc.exists()) {
          throw new Error("Seat doesn't exist");
        }
        
        const status = sfDoc.data().status;
        if (status === 'AVAILABLE') {
          transaction.update(seatRef, {
            status: 'BOOKED',
            bookedBy: bookingName.trim()
          });
        } else {
          throw new Error("Seat unavailable");
        }
      });
      
      const seatBooked = selectedSeat;
      setSelectedSeat(null);
      setBookingName('');
      showSuccess(`Seat ${seatBooked} confirmed`);
    } catch (error: any) {
      if (error?.message === "Seat unavailable") {
        showError("This seat was just reserved. Please select another.");
      } else {
        handleFirestoreError(error, OperationType.UPDATE, `seats/${selectedSeat}`);
      }
      setSelectedSeat(null);
    } finally {
      setBookingLoading(false);
    }
  };

  const showError = (message: string) => {
    setErrorToast(message);
    setTimeout(() => setErrorToast(null), 3000);
  };
  
  const showSuccess = (message: string) => {
    setSuccessToast(message);
    setTimeout(() => setSuccessToast(null), 3000);
  };

  if (loading) {
    return (
      <div className="flex-1 flex items-center justify-center min-h-screen bg-background">
        <div className="w-8 h-8 rounded-full border-2 border-primary border-t-transparent animate-spin" />
      </div>
    );
  }

  const rows = ['A', 'B', 'C', 'D', 'E', 'F'];
  const cols = [1, 2, 3, 4, 5, 6, 7, 8];

  return (
    <div className="min-h-screen pb-32 pt-14 bg-background flex flex-col items-center">
      <div className="w-full max-w-md px-4">
        <motion.div 
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          className="mb-8"
        >
          <h1 className="text-3xl font-bold tracking-tight text-on-background mb-1">Tickets</h1>
          <p className="text-text-secondary text-base">Select your seats for tonight</p>
        </motion.div>

        {/* The Stage */}
        <div className="w-full h-8 bg-surface-secondary rounded-t-xl border border-border flex items-center justify-center mb-10 shadow-sm">
          <span className="text-text-secondary font-semibold tracking-widest text-[10px] uppercase">
            STAGE
          </span>
        </div>

        {/* Seat Map */}
        <div className="flex justify-center mb-10">
          <div className="grid grid-cols-8 gap-x-2 gap-y-3">
            {rows.map(row => (
              cols.map(num => {
                const seatId = `${row}${num}`;
                const seatInfo = seats[seatId];
                // Defaults for when seats are not initialized yet
                const status = seatInfo?.status || 'AVAILABLE';
                const isSelected = selectedSeat === seatId;
                const isBooked = status === 'BOOKED';

                return (
                  <button
                    key={seatId}
                    disabled={isBooked}
                    onClick={() => setSelectedSeat(seatId)}
                    className={cn(
                      "w-8 h-9 rounded-[8px] transition-all flex items-center justify-center text-[10px] font-semibold border relative shadow-sm",
                      isBooked 
                        ? "bg-surface-secondary border-border text-border cursor-not-allowed shadow-none" 
                        : isSelected
                          ? "bg-primary border-primary text-white scale-110 z-10"
                          : "bg-surface border-border text-text-secondary hover:border-text-secondary/30"
                    )}
                  >
                    {isBooked ? '' : seatId}
                    {isBooked && (
                      <X size={14} className="text-border" strokeWidth={3} />
                    )}
                  </button>
                );
              })
            ))}
          </div>
        </div>

        {/* Legend */}
        <div className="bg-surface border border-border rounded-2xl p-4 flex justify-between items-center px-6">
          <div className="flex flex-col items-center gap-1.5 text-[10px] font-medium text-text-secondary uppercase tracking-wider">
            <div className="w-6 h-6 rounded border border-border bg-surface flex items-center justify-center"><span className="opacity-40">A1</span></div> 
            Available
          </div>
          <div className="flex flex-col items-center gap-1.5 text-[10px] font-medium text-text-secondary uppercase tracking-wider">
            <div className="w-6 h-6 rounded bg-primary shadow-sm" /> 
            Selected
          </div>
          <div className="flex flex-col items-center gap-1.5 text-[10px] font-medium text-text-secondary uppercase tracking-wider">
            <div className="w-6 h-6 rounded border border-border bg-surface-secondary flex items-center justify-center"><X size={12} className="text-border" strokeWidth={3} /></div> 
            Booked
          </div>
        </div>
      </div>

      {/* Booking Dialog */}
      <AnimatePresence>
        {selectedSeat && (
          <>
            <motion.div 
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={() => setSelectedSeat(null)}
              className="fixed inset-0 bg-on-background/20 backdrop-blur-sm z-50 transition-opacity"
            />
            <motion.div 
              initial={{ y: "100%", opacity: 0 }}
              animate={{ y: 0, opacity: 1 }}
              exit={{ y: "100%", opacity: 0 }}
              transition={{ type: "spring", damping: 30, stiffness: 300 }}
              className="fixed bottom-0 left-0 right-0 z-50 bg-background rounded-t-[32px] px-6 pb-12 pt-6 shadow-2xl"
            >
              <div className="max-w-md mx-auto relative pb-8">
                <button 
                  onClick={() => setSelectedSeat(null)}
                  className="absolute right-0 top-0 p-2 text-text-secondary hover:text-on-background bg-surface-secondary rounded-full transition-colors"
                >
                  <X size={20} />
                </button>
                
                <div className="mb-6 pr-10">
                  <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-primary text-white font-bold text-xl mb-4 shadow-sm">
                    {selectedSeat}
                  </div>
                  <h3 className="text-2xl font-bold tracking-tight text-on-background">Confirm Ticket</h3>
                  <p className="text-text-secondary mt-1">Please enter the name for this reservation.</p>
                </div>

                <input
                  type="text"
                  placeholder="Ticket Holder Name"
                  value={bookingName}
                  onChange={(e) => setBookingName(e.target.value)}
                  className="w-full bg-surface border border-border rounded-xl px-4 py-4 text-on-background placeholder:text-text-secondary focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary mb-6 transition-all font-medium"
                  autoFocus
                />

                <button
                  onClick={handleBookSeat}
                  disabled={bookingLoading || !bookingName.trim()}
                  className="w-full py-4 rounded-xl bg-primary text-white font-semibold disabled:opacity-50 transition-transform active:scale-95 flex justify-center items-center h-[56px] shadow-sm"
                >
                  {bookingLoading ? (
                    <div className="w-5 h-5 rounded-full border-2 border-white/30 border-t-white animate-spin" />
                  ) : (
                    "Reserve Seat"
                  )}
                </button>
              </div>
            </motion.div>
          </>
        )}
      </AnimatePresence>

      {/* Toasts */}
      <div className="fixed bottom-24 left-4 right-4 z-50 flex flex-col gap-2 items-center pointer-events-none">
        <AnimatePresence>
          {errorToast && (
            <motion.div
              initial={{ opacity: 0, y: 20, scale: 0.9 }}
              animate={{ opacity: 1, y: 0, scale: 1 }}
              exit={{ opacity: 0, scale: 0.9 }}
              className="bg-danger px-4 py-3 rounded-full text-white text-sm font-semibold shadow-lg flex items-center gap-2 pointer-events-auto"
            >
              <X size={16} /> {errorToast}
            </motion.div>
          )}
        </AnimatePresence>
        <AnimatePresence>
          {successToast && (
            <motion.div
              initial={{ opacity: 0, y: 20, scale: 0.9 }}
              animate={{ opacity: 1, y: 0, scale: 1 }}
              exit={{ opacity: 0, scale: 0.9 }}
              className="bg-on-background px-4 py-3 rounded-full text-white text-sm font-semibold shadow-lg flex items-center gap-2 pointer-events-auto"
            >
              <Check size={16} /> {successToast}
            </motion.div>
          )}
        </AnimatePresence>
      </div>
    </div>
  );
}
