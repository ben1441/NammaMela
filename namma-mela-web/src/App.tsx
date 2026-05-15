/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { BottomTabBar } from './components/BottomTabBar';
import { HomeScreen } from './screens/HomeScreen';
import { CastScreen } from './screens/CastScreen';
import { SeatMapScreen } from './screens/SeatMapScreen';
import { ManagerScreen } from './screens/ManagerScreen';

export default function App() {
  return (
    <BrowserRouter>
      <div className="bg-background min-h-screen">
        <Routes>
          <Route path="/" element={<HomeScreen />} />
          <Route path="/cast" element={<CastScreen />} />
          <Route path="/seats" element={<SeatMapScreen />} />
          <Route path="/manager" element={<ManagerScreen />} />
        </Routes>
        <BottomTabBar />
      </div>
    </BrowserRouter>
  );
}

