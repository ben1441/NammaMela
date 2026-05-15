import React, { useEffect, useState } from 'react';
import { doc, onSnapshot } from 'firebase/firestore';
import { db, handleFirestoreError, OperationType } from '../firebase';
import { getTodayDateString } from '../lib/date';
import { motion, AnimatePresence } from 'motion/react';
import { Clock, MapPin, Presentation, Users, Ticket } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

export function HomeScreen() {
  const [play, setPlay] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    const today = getTodayDateString();
    const docRef = doc(db, 'plays', today);
    const unsubscribe = onSnapshot(docRef, (docSnap) => {
      if (docSnap.exists()) {
        setPlay({ id: docSnap.id, ...docSnap.data() });
      } else {
        setPlay(null);
      }
      setLoading(false);
    }, (error) => {
      handleFirestoreError(error, OperationType.GET, `plays/${today}`);
      setLoading(false);
    });

    return () => unsubscribe();
  }, []);

  if (loading) {
    return (
      <div className="flex-1 flex items-center justify-center min-h-screen pb-24 px-4 bg-background">
        <div className="w-8 h-8 rounded-full border-2 border-primary border-t-transparent animate-spin" />
      </div>
    );
  }

  return (
    <div className="min-h-screen pb-32 bg-background">
      <AnimatePresence mode="wait">
        {!play ? (
          <motion.div 
            key="empty"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -10 }}
            className="flex flex-col items-center justify-center min-h-[80vh] px-8 text-center"
          >
            <div className="w-20 h-20 mb-6 rounded-full bg-surface shadow-sm border border-border flex items-center justify-center text-text-secondary">
              <Presentation size={32} strokeWidth={1.5} />
            </div>
            <h2 className="text-2xl font-bold tracking-tight text-on-background mb-2">No Show Today</h2>
            <p className="text-text-secondary text-base">There are no drama performances scheduled for today. Please check back later.</p>
          </motion.div>
        ) : (
          <motion.div 
            key="content"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            className="flex flex-col relative pt-14 px-4 max-w-md mx-auto w-full"
          >
            {/* Header */}
            <div className="flex items-center justify-between mb-8">
              <div>
                <h1 className="text-3xl font-bold tracking-tight text-on-background mb-1">Tonight</h1>
                <p className="text-text-secondary font-medium">Namma-Mela Box Office</p>
              </div>
            </div>

            {/* Poster Card */}
            <motion.div 
               initial={{ opacity: 0, y: 20 }}
               animate={{ opacity: 1, y: 0 }}
               transition={{ delay: 0.1 }}
               className="relative w-full aspect-[4/5] rounded-[32px] overflow-hidden shadow-sm border border-border bg-surface mb-8"
            >
              <img 
                src={play.posterUrl} 
                alt={play.title} 
                className="w-full h-full object-cover"
                onError={(e) => { e.currentTarget.src = 'https://images.unsplash.com/photo-1507676184212-d0330a15233c?q=80&w=2669&auto=format&fit=crop'; }}
              />
              
              {/* Overlay content at bottom of poster */}
              <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/20 to-transparent flex flex-col justify-end p-6">
                 <h2 className="text-white text-3xl font-bold tracking-tight mb-2 leading-tight">{play.title}</h2>
                 
                 <div className="space-y-1">
                   <div className="flex items-center text-white/90 text-sm font-medium">
                     <MapPin size={16} className="text-white/60 mr-2" />
                     <span className="truncate">{play.venue}</span>
                   </div>
                   <div className="flex items-center text-white/90 text-sm font-medium">
                     <Clock size={16} className="text-white/60 mr-2" />
                     <span>{play.duration}</span>
                   </div>
                 </div>
              </div>
            </motion.div>

            {/* Actions Grid */}
            <motion.div 
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.2 }}
              className="grid grid-cols-2 gap-3"
            >
              <button 
                onClick={() => navigate('/cast')}
                className="py-4 px-4 rounded-2xl bg-surface border border-border text-on-background font-semibold text-sm shadow-sm transition-transform active:scale-95 flex items-center justify-center"
              >
                <Users size={18} className="mr-2 text-primary" />
                View Cast
              </button>
              <button 
                onClick={() => navigate('/seats')}
                className="py-4 px-4 rounded-2xl bg-primary text-white font-semibold text-sm shadow-sm transition-transform active:scale-95 flex items-center justify-center"
              >
                <Ticket size={18} className="mr-2 opacity-80" />
                Book Tickets
              </button>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}
