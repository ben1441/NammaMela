import React from 'react';
import { NavLink } from 'react-router-dom';
import { Presentation, Users, Ticket, Settings } from 'lucide-react';
import { cn } from '../lib/utils';

export function BottomTabBar() {
  const tabs = [
    { to: '/', label: 'Play', icon: Presentation },
    { to: '/cast', label: 'Cast', icon: Users },
    { to: '/seats', label: 'Tickets', icon: Ticket },
    { to: '/manager', label: 'Manager', icon: Settings },
  ];

  return (
    <div className="fixed bottom-0 left-0 right-0 z-50 px-4 pb-8 pt-2 bg-surface/80 backdrop-blur-xl border-t border-border">
      <div className="max-w-md mx-auto flex items-center justify-between pb-2">
        {tabs.map((tab) => (
          <NavLink key={tab.to} to={tab.to} className={({ isActive }) => cn(
            "flex flex-col items-center justify-center w-16 h-12 relative transition-colors duration-200",
            isActive ? "text-primary" : "text-text-secondary hover:text-on-surface"
          )}>
            {({ isActive }) => (
              <>
                <tab.icon className="w-6 h-6 mb-1" strokeWidth={isActive ? 2.5 : 2} fill={isActive ? "currentColor" : "none"} fillOpacity={isActive ? 0.2 : 0} />
                <span className="text-[10px] font-medium">{tab.label}</span>
              </>
            )}
          </NavLink>
        ))}
      </div>
    </div>
  );
}
