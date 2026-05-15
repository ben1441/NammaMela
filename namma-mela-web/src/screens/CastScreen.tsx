import React, { useEffect, useState } from 'react';
import { collection, query, where, onSnapshot } from 'firebase/firestore';
import { db, handleFirestoreError, OperationType } from '../firebase';
import { getTodayDateString } from '../lib/date';
import { motion } from 'motion/react';

export function CastScreen() {
  const [cast, setCast] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const today = getTodayDateString();
    const q = query(collection(db, 'cast'), where('date', '==', today));
    
    const unsubscribe = onSnapshot(q, (snapshot) => {
      const data = snapshot.docs.map(doc => ({ id: doc.id, ...doc.data() }));
      setCast(data);
      setLoading(false);
    }, (error) => {
      handleFirestoreError(error, OperationType.LIST, 'cast');
      setLoading(false);
    });

    return () => unsubscribe();
  }, []);

  if (loading) {
    return (
      <div className="flex-1 flex items-center justify-center min-h-screen bg-background">
        <div className="w-8 h-8 rounded-full border-2 border-primary border-t-transparent animate-spin" />
      </div>
    );
  }

  return (
    <div className="min-h-screen pb-32 pt-16 px-6 bg-background">
      <div className="max-w-md mx-auto">
        <motion.div 
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          className="mb-8"
        >
          <h1 className="text-3xl font-bold tracking-tight text-on-background mb-1">Cast</h1>
          <p className="text-text-secondary text-base">Tonight's performers</p>
        </motion.div>

        {cast.length === 0 ? (
          <div className="py-12 flex flex-col items-center justify-center text-text-secondary bg-surface rounded-3xl border border-border shadow-sm">
            <p>No cast announced yet.</p>
          </div>
        ) : (
          <div className="bg-surface rounded-3xl border border-border overflow-hidden shadow-sm">
            {cast.map((member, i) => (
              <motion.div
                key={member.id}
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: i * 0.05 }}
                className={`flex items-center p-4 bg-surface ${i !== cast.length - 1 ? 'border-b border-border/50' : ''}`}
              >
                <div className="w-14 h-14 rounded-full overflow-hidden bg-surface-secondary shrink-0 shadow-sm">
                  <img 
                    src={member.photoUrl} 
                    alt={member.name}
                    className="w-full h-full object-cover"
                    onError={(e) => { e.currentTarget.src = 'https://ui-avatars.com/api/?name=' + encodeURIComponent(member.name) + '&background=F2F2F7&color=86868B'; }}
                  />
                </div>
                <div className="ml-4 flex-1">
                  <h3 className="text-on-background font-semibold text-lg">{member.name}</h3>
                  <p className="text-text-secondary text-sm font-medium">{member.role.replace('_', ' ')}</p>
                </div>
              </motion.div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
