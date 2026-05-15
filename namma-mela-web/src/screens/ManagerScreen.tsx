import React, { useState } from 'react';
import { doc, setDoc } from 'firebase/firestore';
import { db, handleFirestoreError, OperationType } from '../firebase';
import { getTodayDateString } from '../lib/date';
import { motion } from 'motion/react';
import { Lock } from 'lucide-react';
import { cn } from '../lib/utils';

// Hardcoded PIN for the prototype assignment
const MANAGER_PIN = '1234';

export function ManagerScreen() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [pin, setPin] = useState('');
  const [error, setError] = useState(false);

  const [loading, setLoading] = useState(false);
  
  // Play form state
  const [playTitle, setPlayTitle] = useState('Sangya Balya');
  const [playVenue, setPlayVenue] = useState('Village Ground, Hubballi');
  const [playDuration, setPlayDuration] = useState('3 hours');
  const [playPosterUrl, setPlayPosterUrl] = useState('https://images.unsplash.com/photo-1542204165-65bf26472b9b?q=80&w=2574&auto=format&fit=crop');

  // Cast form state
  const [leadActor, setLeadActor] = useState({ name: 'Chindodi Leela', photoUrl: 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?q=80&w=2574&auto=format&fit=crop' });
  const [comedian, setComedian] = useState({ name: 'Narasimharaju', photoUrl: 'https://images.unsplash.com/photo-1544256718-3baf237f3fac?q=80&w=2670&auto=format&fit=crop' });
  const [singer, setSinger] = useState({ name: 'B. R. Chaya', photoUrl: 'https://images.unsplash.com/photo-1493225457124-a1a2f295fa07?q=80&w=2670&auto=format&fit=crop' });

  const handleLogin = (e: React.FormEvent) => {
    e.preventDefault();
    if (pin === MANAGER_PIN) {
      setIsAuthenticated(true);
      setError(false);
    } else {
      setError(true);
      setPin('');
    }
  };

  const publishPlay = async () => {
    if (!playTitle || !playVenue || !playDuration || !playPosterUrl) {
      alert("Please fill all play fields");
      return;
    }
    
    if (!leadActor.name || !comedian.name || !singer.name) {
      alert("Please enter names for all three cast roles");
      return;
    }

    setLoading(true);
    const today = getTodayDateString();

    try {
      // 1. Publish Play
      await setDoc(doc(db, 'plays', today), {
        title: playTitle,
        venue: playVenue,
        duration: playDuration,
        posterUrl: playPosterUrl,
        date: today
      });

      // 2. Publish Cast
      const baseCast = { date: today };
      await setDoc(doc(db, 'cast', `${today}_lead`), { ...baseCast, role: 'LEAD_ACTOR', name: leadActor.name, photoUrl: leadActor.photoUrl || 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?q=80&w=2574&auto=format&fit=crop' });
      await setDoc(doc(db, 'cast', `${today}_com`), { ...baseCast, role: 'COMEDIAN', name: comedian.name, photoUrl: comedian.photoUrl || 'https://images.unsplash.com/photo-1544256718-3baf237f3fac?q=80&w=2670&auto=format&fit=crop' });
      await setDoc(doc(db, 'cast', `${today}_sing`), { ...baseCast, role: 'SINGER', name: singer.name, photoUrl: singer.photoUrl || 'https://images.unsplash.com/photo-1493225457124-a1a2f295fa07?q=80&w=2670&auto=format&fit=crop' });

      // 3. Reset all 48 seats for tonight
      const rows = ['A', 'B', 'C', 'D', 'E', 'F'];
      const cols = [1, 2, 3, 4, 5, 6, 7, 8];
      
      const seatPromises = [];
      for (const row of rows) {
        for (const num of cols) {
          seatPromises.push(
            setDoc(doc(db, 'seats', `${row}${num}`), {
              row,
              number: num,
              status: 'AVAILABLE',
              bookedBy: '',
              date: today
            })
          );
        }
      }
      await Promise.all(seatPromises);

      alert("Show published successfully!");
      
      // Clear forms
      setPlayTitle(''); setPlayVenue(''); setPlayDuration(''); setPlayPosterUrl('');
      setLeadActor({name: '', photoUrl: ''}); setComedian({name: '', photoUrl: ''}); setSinger({name: '', photoUrl: ''});
      
    } catch (e) {
      handleFirestoreError(e, OperationType.WRITE, 'publishing show');
      alert("Error publishing show. Make sure all fields fit requirements.");
    } finally {
      setLoading(false);
    }
  };

  if (!isAuthenticated) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-background px-4">
        <motion.div 
          initial={{ opacity: 0, scale: 0.95 }}
          animate={{ opacity: 1, scale: 1 }}
          className="w-full max-w-xs"
        >
          <div className="flex justify-center mb-6 text-primary">
            <div className="w-16 h-16 rounded-full bg-surface shadow-sm border border-border flex items-center justify-center">
              <Lock size={32} strokeWidth={1.5} />
            </div>
          </div>
          <h2 className="text-2xl font-bold tracking-tight text-on-background text-center mb-2">Manager Access</h2>
          <p className="text-text-secondary text-center text-sm mb-8">Enter passcode to manage tonight's show.</p>
          
          <form onSubmit={handleLogin}>
            <input
              type="password"
              maxLength={4}
              value={pin}
              onChange={(e) => setPin(e.target.value.replace(/[^0-9]/g, ''))}
              className={cn(
                "w-full bg-surface border rounded-xl px-4 py-4 text-center text-3xl tracking-[1em] text-on-background focus:outline-none focus:ring-2 focus:ring-primary/20 transition-all font-mono shadow-sm",
                error ? "border-danger text-danger" : "border-border"
              )}
              placeholder="••••"
            />
            {error && <p className="text-danger text-sm text-center mt-2 font-medium">Incorrect Passcode</p>}
            <button
              type="submit"
              disabled={pin.length !== 4}
              className="w-full mt-6 py-4 rounded-xl bg-primary text-white font-semibold disabled:opacity-50 transition-transform active:scale-95 shadow-sm"
            >
              Unlock
            </button>
            <p className="text-center text-xs text-text-secondary mt-6">Hint: Try '1234'</p>
          </form>
        </motion.div>
      </div>
    );
  }

  const inputClass = "w-full bg-background border-none px-4 py-3 text-on-background placeholder:text-text-secondary focus:outline-none focus:ring-0 text-base leading-tight";

  return (
    <div className="min-h-screen pb-32 pt-14 px-4 bg-background">
      <div className="max-w-md mx-auto">
        <motion.div 
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          className="mb-8"
        >
          <h1 className="text-3xl font-bold tracking-tight text-on-background mb-1">Dashboard</h1>
          <p className="text-text-secondary text-base">Publish tonight's show details</p>
        </motion.div>

        <div className="space-y-8">
          {/* Play Details */}
          <section>
            <h3 className="text-text-secondary font-semibold text-xs uppercase tracking-wider mb-2 ml-4">Show Details</h3>
            <div className="bg-surface border border-border rounded-2xl overflow-hidden shadow-sm">
              <div className="border-b border-border">
                <input type="text" placeholder="Title" value={playTitle} onChange={e=>setPlayTitle(e.target.value)} className={inputClass} />
              </div>
              <div className="border-b border-border">
                <input type="text" placeholder="Venue" value={playVenue} onChange={e=>setPlayVenue(e.target.value)} className={inputClass} />
              </div>
              <div className="border-b border-border">
                <input type="text" placeholder="Duration (e.g. 3 hours)" value={playDuration} onChange={e=>setPlayDuration(e.target.value)} className={inputClass} />
              </div>
              <div>
                <input type="url" placeholder="Poster Image URL" value={playPosterUrl} onChange={e=>setPlayPosterUrl(e.target.value)} className={inputClass} />
              </div>
            </div>
          </section>

          {/* Cast Details */}
          <section>
            <h3 className="text-text-secondary font-semibold text-xs uppercase tracking-wider mb-2 ml-4">Cast Members</h3>
            <div className="space-y-4">
              <div className="bg-surface border border-border rounded-2xl overflow-hidden shadow-sm">
                <div className="bg-surface-secondary px-4 py-2 border-b border-border flex items-center justify-between">
                   <span className="text-xs font-semibold text-on-background">Lead Actor</span>
                </div>
                <div className="border-b border-border">
                  <input type="text" placeholder="Name" value={leadActor.name} onChange={e=>setLeadActor(p=>({...p, name: e.target.value}))} className={inputClass} />
                </div>
                <div>
                  <input type="url" placeholder="Photo URL" value={leadActor.photoUrl} onChange={e=>setLeadActor(p=>({...p, photoUrl: e.target.value}))} className={inputClass} />
                </div>
              </div>

              <div className="bg-surface border border-border rounded-2xl overflow-hidden shadow-sm">
                <div className="bg-surface-secondary px-4 py-2 border-b border-border flex items-center justify-between">
                   <span className="text-xs font-semibold text-on-background">Comedian</span>
                </div>
                <div className="border-b border-border">
                  <input type="text" placeholder="Name" value={comedian.name} onChange={e=>setComedian(p=>({...p, name: e.target.value}))} className={inputClass} />
                </div>
                <div>
                  <input type="url" placeholder="Photo URL" value={comedian.photoUrl} onChange={e=>setComedian(p=>({...p, photoUrl: e.target.value}))} className={inputClass} />
                </div>
              </div>

              <div className="bg-surface border border-border rounded-2xl overflow-hidden shadow-sm">
                <div className="bg-surface-secondary px-4 py-2 border-b border-border flex items-center justify-between">
                   <span className="text-xs font-semibold text-on-background">Singer</span>
                </div>
                <div className="border-b border-border">
                  <input type="text" placeholder="Name" value={singer.name} onChange={e=>setSinger(p=>({...p, name: e.target.value}))} className={inputClass} />
                </div>
                <div>
                  <input type="url" placeholder="Photo URL" value={singer.photoUrl} onChange={e=>setSinger(p=>({...p, photoUrl: e.target.value}))} className={inputClass} />
                </div>
              </div>
            </div>
          </section>

          <button
            onClick={publishPlay}
            disabled={loading}
            className="w-full py-4 rounded-xl bg-primary text-white font-semibold disabled:opacity-50 transition-transform active:scale-95 shadow-sm mb-8 flex justify-center items-center h-[56px]"
          >
            {loading ? <div className="w-6 h-6 rounded-full border-2 border-white/30 border-t-white animate-spin" /> : "Publish Show & Reset Seats"}
          </button>
        </div>
      </div>
    </div>
  );
}
